/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.dto;

import civix.core.model.entities.Token;

/**
 *
 * @author A1047782
 */
public class TokenDto {

    public record CreateRB(String rawToken, Token session) {

    }
}
