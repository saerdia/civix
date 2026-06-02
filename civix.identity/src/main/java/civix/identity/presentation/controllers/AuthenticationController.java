/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.core.model.dto.UtilisateurDto;
import civix.core.utils.HttpUtils;
import civix.identity.application.services.AuthenticationService;
import civix.identity.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.NoSuchAlgorithmException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author A1047782
 */
@RestController
@RequestMapping("/api/authentication")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<SessionDto.SessionReadRB>> login(@Valid @RequestBody UtilisateurDto.UtilisateurLoginPB loginPB) throws NoSuchAlgorithmException {
        var session = authenticationService.login(loginPB);
        return ResponseEntity.ok(ApiResponse.ok(session));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(@CurrentSession SessionDto.SessionReadRB session) throws NoSuchAlgorithmException {
        authenticationService.logout(session.sessionToken());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
