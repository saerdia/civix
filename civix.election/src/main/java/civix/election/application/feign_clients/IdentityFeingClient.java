/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.feign_clients;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import java.security.NoSuchAlgorithmException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 *
 * @author Serigne Saer DIA A1047782
 */
@FeignClient(name = "IDENTITY-SERVICE")
public interface IdentityFeingClient {

    @PostMapping("/api/sessions/validate")
    public ResponseEntity<ApiResponse<SessionDto.SessionReadRB>> validSession(@RequestHeader("Authorization") String authorizationHeader) throws NoSuchAlgorithmException;
}
