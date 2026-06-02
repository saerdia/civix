/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class EmailService {

    public void sendEmailValidation(String email, String token) {

        // Intégration SMTP / Sendgrid plus tard
        System.out.println(
                "Validation email: https://identity-ms/accounts/validate?token=" + token
        );
    }

    public void sendOrganisationMemberAccountValidation(String email, String token) {

        // Intégration SMTP / Sendgrid plus tard
        System.out.println(
                "Validation email: https://identity-ms/accounts/validate?token=" + token
        );
    }

    public void sendForgotPasswordMail(String email, String token) {
        System.out.println(
                "Forgot password reset: http://localhost:9001/accounts/email/verification/confirm?token=" + token
        );
    }

    public void sendNotif(String email, String message) {
        System.out.println(message);
    }
}
