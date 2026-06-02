package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Parameters;
import civix.core.exception.BusinessException;
import civix.core.mappers.UtilisateurMapper;
import civix.core.model.dto.SessionDto;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Session;
import civix.core.model.entities.Token;
import civix.core.model.entities.Utilisateur;
import civix.identity.application.constantes.TokenSingleUse;
import civix.identity.application.constantes.TokenTargetTypes;
import civix.identity.application.constantes.TokenTypes;
import civix.identity.infrastructure.repository.SessionRepository;
import civix.identity.infrastructure.repository.UtilisateurRepository;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Date;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {

    private static final String SESSION_ERROR_MESSAGE = "Votre session a expiré. Veuillez vous reconnecter.";

    private final SessionRepository sessionRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final ParameterService parameterService;
    private final TokenService tokenService;
    private final UtilisateurMapper utilisateurMapper = UtilisateurMapper.INSTANCE;

    public SessionService(SessionRepository sessionRepository, ParameterService parameterService, TokenService tokenService, UtilisateurRepository utilisateurRepository) {
        this.sessionRepository = sessionRepository;
        this.parameterService = parameterService;
        this.tokenService = tokenService;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Session createSession(Utilisateur utilisateur) {
        Session session = new Session();
        session.setUtilisateurId(utilisateur);
        session.setExpiresAt(parameterService.getExpiresAt(Parameters.USER_SESSION_EXPIRATION_DELAY));
        return sessionRepository.save(session);
    }

    @Transactional
    public SessionDto.SessionReadRB createSessionAndSave(Utilisateur utilisateur) {

        //Revoquer les anciennes sessions encore valide
        sessionRepository.findByUtilisateurIdAndRevokedAtIsNull(utilisateur)
                .orElse(Collections.emptyList()).forEach(s -> revokeSession(s.getId()));
        Session session = createSession(utilisateur);

        String rawToken = tokenService.createTokenAndSave(TokenTypes.LOGIN_SESSION, TokenTargetTypes.SESSION, session.getId(), TokenSingleUse.NO, parameterService.getExpiresAt(Parameters.USER_SESSION_EXPIRATION_DELAY));

        UtilisateurDto.UtilisateurReadRB dtoUser = utilisateurMapper.toDto(utilisateur);
        return new SessionDto.SessionReadRB(rawToken, session.getId(), dtoUser);
    }

    public SessionDto.SessionReadRB validateSession(String rawToken) throws NoSuchAlgorithmException {
        return validateSession(rawToken, null);
    }

    public SessionDto.SessionReadRB validateSession(String rawToken, Integer expectedSessionId) throws NoSuchAlgorithmException {
        Token token = tokenService.validateToken(
                rawToken,
                TokenTypes.LOGIN_SESSION,
                TokenTargetTypes.SESSION,
                expectedSessionId,
                SESSION_ERROR_MESSAGE);
        Integer sessionId = expectedSessionId != null ? expectedSessionId : token.getTargetId();
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.SESSION_NOT_FOUND, SESSION_ERROR_MESSAGE));

        Utilisateur utilisateur = utilisateurRepository.findById(session.getUtilisateurId().getId())
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.SESSION_NOT_FOUND, SESSION_ERROR_MESSAGE));

        Date now = new Date();

        if (session.getRevokedAt() != null) {
            throw new BusinessException(401, ErrorCodes.EXPIRED_SESSION, SESSION_ERROR_MESSAGE);
        }

        if (session.getExpiresAt() != null && session.getExpiresAt().before(now)) {
            revokeSession(session);
            throw new BusinessException(401, ErrorCodes.EXPIRED_SESSION, SESSION_ERROR_MESSAGE);
        }

        if (session.getLastUse() != null) {
            long inactivityDelay = Long.parseLong(
                    parameterService.getDelayParam(Parameters.USER_SESSION_INACTIVITY_DELAY).getOutput1()
            );

            Date inactivityLimit = Date.from(now.toInstant().minusSeconds(inactivityDelay));

            if (session.getLastUse().before(inactivityLimit)) {
                revokeSession(session);
                throw new BusinessException(401, ErrorCodes.EXPIRED_SESSION, SESSION_ERROR_MESSAGE);
            }
        }

        session.setLastUse(now);
        session = sessionRepository.save(session);
        return new SessionDto.SessionReadRB(rawToken, session.getId(), utilisateurMapper.toDto(utilisateur));
    }

    @Transactional
    public void revokeSession(Integer sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.SESSION_NOT_FOUND, "Session introuvable"));
        revokeSession(session);
    }

    @Transactional
    public void revokeSession(Session session) {
        if (session.getRevokedAt() != null) {
            return;
        }

        session.setRevokedAt(new Date());
        session = sessionRepository.save(session);
        tokenService.revokeTokens(TokenTypes.LOGIN_SESSION, TokenTargetTypes.SESSION, session.getId());
    }
}
