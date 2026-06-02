/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.dto;

/**
 *
 * @author A1047782
 */
public class SessionDto {

    public record SessionReadRB(String sessionToken, Integer sessionId, UtilisateurDto.UtilisateurReadRB utilisateur) {

    }
}
