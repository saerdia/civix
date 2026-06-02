/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import civix.core.constantes.Parameters;
import civix.core.constantes.Status;
import civix.core.mappers.UtilisateurMapper;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Token;
import civix.core.model.entities.Utilisateur;
import civix.identity.application.constantes.TokenSingleUse;
import civix.identity.application.constantes.TokenTargetTypes;
import civix.identity.application.constantes.TokenTypes;
import civix.identity.infrastructure.repository.UtilisateurRepository;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author A1047782
 */
@Service
public class AccountActivationService {

    private final UtilisateurRepository utilisateurRepository;
    private final TokenService tokenService;
    private final ParameterService parameterService;
    private final EmailService emailService;

    private final UtilisateurMapper utilisateurMapper = UtilisateurMapper.INSTANCE;

    public AccountActivationService(UtilisateurRepository utilisateurRepository, TokenService tokenService, ParameterService parameterService, EmailService emailService) {
        this.utilisateurRepository = utilisateurRepository;
        this.tokenService = tokenService;
        this.parameterService = parameterService;
        this.emailService = emailService;
    }

    @Transactional
    public UtilisateurDto.UtilisateurReadRB validateEmail(String tokenValue) throws NoSuchAlgorithmException {
        Token token = tokenService.validateToken(tokenValue, TokenTypes.EMAIL_VALIDATION, TokenTargetTypes.UTILISATEUR, null, "Ce lien n’est plus valide ou a expiré.");
        Utilisateur utilisateur = utilisateurRepository.findById(token.getTargetId()).get();
        utilisateur.setStatut(Status.ACTIVE);
        utilisateur = utilisateurRepository.save(utilisateur);

        tokenService.revokeTokens(TokenTypes.EMAIL_VALIDATION, TokenTargetTypes.UTILISATEUR, utilisateur.getId());
        return utilisateurMapper.toDto(utilisateur);
    }

    public void regenerate_validation_link(String email) throws NoSuchAlgorithmException {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElse(null);
        if (utilisateur != null && utilisateur.getStatut().equals(Status.DRAFT)) {
            String rawToken = tokenService.createTokenAndSave(TokenTypes.EMAIL_VALIDATION, TokenTargetTypes.UTILISATEUR, utilisateur.getId(), TokenSingleUse.YES, parameterService.getExpiresAt(Parameters.EMAIL_VALIDATION_EXPIRATION_DELAY));
            emailService.sendEmailValidation(utilisateur.getEmail(), rawToken);
        }
    }
}
