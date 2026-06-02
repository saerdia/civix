/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.utils;

import civix.core.exception.BusinessException;

/**
 *
 * @author A1047782
 */
public class HttpUtils {

    public static String extractBearerToken(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "INVALID_TOKEN", "Token manquant ou invalide");
        }
        return header.substring(7);
    }
}
