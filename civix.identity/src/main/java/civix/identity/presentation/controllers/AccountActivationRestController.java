/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/RestController.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.UtilisateurDto;
import civix.identity.application.services.AccountActivationService;
import civix.identity.application.services.PasswordService;
import jakarta.validation.Valid;
import java.security.NoSuchAlgorithmException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author A1047782
 */
@RestController
@RequestMapping("/api/accounts/activation")
public class AccountActivationRestController {

    private final AccountActivationService accountActivationService;
    private final PasswordService passwordService;

    public AccountActivationRestController(AccountActivationService accountActivationService, PasswordService passwordService) {
        this.accountActivationService = accountActivationService;
        this.passwordService = passwordService;
    }

    @PostMapping("/user/confirm")
    public ResponseEntity<ApiResponse<UtilisateurDto.UtilisateurReadRB>> registerUserConfirme(@RequestParam("token") String token, @Valid @RequestBody UtilisateurDto.ResetPasswordPB resetPasswordPB) throws NoSuchAlgorithmException {
        passwordService.passwordResset(resetPasswordPB, token);
        return ResponseEntity.ok(ApiResponse.ok(null, "Votre compte a été validée avec succès. Vous pouvez désormais accéder à votre espace."));
    }

    @PostMapping("email/confirm")
    public ResponseEntity<ApiResponse<UtilisateurDto.UtilisateurReadRB>> emailVerificationConfirm(@RequestParam("token") String token) throws NoSuchAlgorithmException {
        var account = accountActivationService.validateEmail(token);
        return ResponseEntity.ok(ApiResponse.ok(account, "Votre compte a été validée avec succès. Vous pouvez désormais accéder à votre espace."));
    }

    @PostMapping("/email/resend")
    public ResponseEntity<ApiResponse<UtilisateurDto.UtilisateurReadRB>> emailVerificationResend(@RequestBody UtilisateurDto.UtilisateurEmailPB loginPB) throws NoSuchAlgorithmException {
        accountActivationService.regenerate_validation_link(loginPB.email());
        return ResponseEntity.ok(ApiResponse.ok(null, "Si une adresse email correspond à votre demande, un lien de validation vient d’être envoyé. Merci de vérifier votre boîte de réception (et vos courriers indésirables)."));
    }
}
