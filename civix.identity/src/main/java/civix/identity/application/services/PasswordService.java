/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Parameters;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Password;
import civix.core.model.entities.Token;
import civix.core.model.entities.Utilisateur;
import civix.identity.application.constantes.TokenSingleUse;
import civix.identity.application.constantes.TokenTargetTypes;
import civix.identity.application.constantes.TokenTypes;
import civix.identity.application.security.PasswordHasher;
import civix.identity.infrastructure.repository.PasswordRepository;
import civix.identity.infrastructure.repository.UtilisateurRepository;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author A1047782
 */
@Service
public class PasswordService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordRepository passwordRepository;

    private final TokenService tokenService;
    private final ParameterService parameterService;
    private final EmailService emailService;

    private final PasswordHasher passwordHasher;

    public PasswordService(UtilisateurRepository utilisateurRepository, PasswordRepository passwordRepository, TokenService tokenService, ParameterService parameterService, EmailService emailService, PasswordHasher passwordHasher) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordRepository = passwordRepository;
        this.tokenService = tokenService;
        this.parameterService = parameterService;
        this.emailService = emailService;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public void passwordForgot(String email) throws NoSuchAlgorithmException {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElse(null);
        if (utilisateur != null) {
            String rawToken = tokenService.createTokenAndSave(TokenTypes.PASSWORD_RESET, TokenTargetTypes.UTILISATEUR, utilisateur.getId(), TokenSingleUse.YES, parameterService.getExpiresAt(Parameters.PASSWORD_RESET_EXPIRATION_DELAY));
            emailService.sendForgotPasswordMail(utilisateur.getEmail(), rawToken);
        }
    }

    @Transactional
    public void passwordResset(UtilisateurDto.ResetPasswordPB resetPasswordPB, String rawToken) throws NoSuchAlgorithmException {
        Token token = tokenService.validateToken(rawToken, TokenTypes.PASSWORD_RESET, TokenTargetTypes.UTILISATEUR, null, "Ce lien n’est plus valide ou a expiré.");
        Utilisateur utilisateur = utilisateurRepository.findById(token.getTargetId())
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.INVALID_CREDENTIALS, "Identifiants invalides"));

        passwordRepository.revokePasswordByUserId(utilisateur);
        tokenService.revokeTokens(token.getType(), token.getTargetType(), token.getTargetId());

        Password password = new Password();
        password.setUtilisateurId(utilisateur);
        password.setPasswordHash(passwordHasher.hash(resetPasswordPB.password()));
        passwordRepository.save(password);

        utilisateur.setStatut(Status.ACTIVE);
        utilisateurRepository.save(utilisateur);
    }
}
