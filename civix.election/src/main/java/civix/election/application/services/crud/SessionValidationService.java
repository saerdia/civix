/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.services.crud;

import civix.core.model.dto.SessionDto;
import civix.election.application.feign_clients.IdentityFeingClient;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class SessionValidationService {

    private final IdentityFeingClient identityFeingClient;

    public SessionValidationService(IdentityFeingClient identityFeingClient) {
        this.identityFeingClient = identityFeingClient;
    }

    public SessionDto.SessionReadRB validate(String authorizationHeader) throws NoSuchAlgorithmException {
        var response = identityFeingClient.validSession(authorizationHeader);
        return response.getBody().getData();
    }
}
