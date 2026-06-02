/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/RestController.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.UtilisateurDto;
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
@RequestMapping("/api/passwords")
public class PasswordRestController {

    private final PasswordService passwordService;

    public PasswordRestController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }
    
    @PostMapping("/forgot/request")
    public ResponseEntity<ApiResponse<?>> passwordForgot(@Valid @RequestBody UtilisateurDto.UtilisateurEmailPB utilisateurEmailPB) throws NoSuchAlgorithmException {
        passwordService.passwordForgot(utilisateurEmailPB.email());
        return ResponseEntity.ok(ApiResponse.ok(null, "Si un compte est associé à cette adresse email, un lien de réinitialisation vous a été envoyé."));
    }

    @PostMapping("/forgot/confirm")
    public ResponseEntity<ApiResponse<?>> passwordResset(@RequestParam("token") String token, @Valid @RequestBody UtilisateurDto.ResetPasswordPB resetPasswordPB) throws NoSuchAlgorithmException {
        passwordService.passwordResset(resetPasswordPB, token);
        return ResponseEntity.ok(ApiResponse.ok(null, "Votre mot de passe a été réinitialisé avec succès."));
    }
}
