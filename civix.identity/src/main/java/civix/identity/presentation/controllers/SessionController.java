/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.identity.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author A1047782
 */
@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/sessions")
public class SessionController {

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<SessionDto.SessionReadRB>> validate(@CurrentSession SessionDto.SessionReadRB session) {
        return ResponseEntity.ok(ApiResponse.ok(session));
    }
}
