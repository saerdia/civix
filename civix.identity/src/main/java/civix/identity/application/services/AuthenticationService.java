/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.SessionDto;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Password;
import civix.core.model.entities.Utilisateur;
import civix.identity.application.security.PasswordHasher;
import civix.identity.infrastructure.repository.PasswordRepository;
import civix.identity.infrastructure.repository.UtilisateurRepository;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class AuthenticationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordRepository passwordRepository;

    private final SessionService sessionService;
    private final PasswordHasher passwordHasher;

    public AuthenticationService(UtilisateurRepository utilisateurRepository, PasswordRepository passwordRepository, SessionService sessionService, PasswordHasher passwordHasher) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordRepository = passwordRepository;
        this.sessionService = sessionService;
        this.passwordHasher = passwordHasher;
    }

    public SessionDto.SessionReadRB login(UtilisateurDto.UtilisateurLoginPB request) throws NoSuchAlgorithmException {

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.INVALID_CREDENTIALS, "Identifiants invalides"));

        Password password = passwordRepository.findTopByUtilisateurIdAndRevokedAtIsNullOrderByCreatedAtDesc(utilisateur)
                .orElseThrow(() -> new BusinessException(401, ErrorCodes.INVALID_CREDENTIALS, "Identifiants invalides"));

        if (!passwordHasher.matches(request.password(), password.getPasswordHash())) {
            throw new BusinessException(401, ErrorCodes.INVALID_CREDENTIALS, "Identifiants invalides");
        }

        if (!Status.ACTIVE.equals(utilisateur.getStatut())) {
            throw new BusinessException(403, ErrorCodes.ACCOUNT_NOT_VALIDATED, "Compte non validé");
        }

        return sessionService.createSessionAndSave(utilisateur);
    }

    public void logout(String rawToken) throws NoSuchAlgorithmException {
        var session = sessionService.validateSession(rawToken);
        sessionService.revokeSession(session.sessionId());
    }
}
