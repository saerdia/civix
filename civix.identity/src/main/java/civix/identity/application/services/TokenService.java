package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.model.entities.Token;
import civix.identity.application.constantes.TokenSingleUse;
import civix.identity.application.security.TokenGenerator;
import civix.identity.infrastructure.repository.TokenRepository;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final TokenRepository tokenRepository;
    private final TokenGenerator tokenGenerator;

    public TokenService(TokenRepository tokenRepository, TokenGenerator tokenGenerator) {
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
    }

    public Token createToken(String rawToken, String type, String targetType, int targetId, short singleUse, Date expiresAt) {

        Token token = new Token();
        token.setTokenHash(tokenGenerator.hash(rawToken));
        token.setType(type);
        token.setTargetType(targetType);
        token.setTargetId(targetId);
        token.setSingleUse(singleUse);
        token.setExpiresAt(expiresAt);

        return token;
    }

    public String createTokenAndSave(String type, String targetType, int targetId, short singleUse, Date expiresAt) {
        String rawToken = tokenGenerator.generate();
        Token token = createToken(rawToken, type, targetType, targetId, singleUse, expiresAt);
        tokenRepository.save(token);
        return rawToken;
    }

    public Token validateToken(String rawToken, String expectedType, String expectedTargetType, Integer expectedTargetId, String errorMessage) throws NoSuchAlgorithmException {

        byte[] hash = tokenGenerator.hash(rawToken);

        Token token = tokenRepository.findByTokenHashAndTypeAndTargetType(
                hash,
                expectedType,
                expectedTargetType
        ).orElseThrow(() -> new BusinessException(401, ErrorCodes.INVALID_TOKEN, errorMessage));

        if (expectedTargetId != null && !Objects.equals(token.getTargetId(), expectedTargetId)) {
            throw new BusinessException(401, ErrorCodes.INVALID_TOKEN, errorMessage);
        }

        Date now = new Date();

        if (token.getRevokedAt() != null) {
            throw new BusinessException(401, ErrorCodes.EXPIRED_TOKEN, errorMessage);
        }

        if (token.getSingleUse() == TokenSingleUse.YES && token.getUsedAt() != null) {
            throw new BusinessException(401, ErrorCodes.EXPIRED_TOKEN, errorMessage);
        }

        if (token.getExpiresAt() != null && token.getExpiresAt().before(now)) {
            throw new BusinessException(401, ErrorCodes.EXPIRED_TOKEN, errorMessage);
        }

        return token;
    }

    public void revokeTokens(String tokenType, String tokenTargetType, Integer targetId) {
        tokenRepository.revokeTokens(tokenType, tokenTargetType, targetId);
    }
}
