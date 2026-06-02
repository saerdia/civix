/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.text.SimpleDateFormat;
import java.time.LocalDate;

/**
 *
 * @author A1047782
 */
public class UtilisateurDto {

    public record UtilisateurCreateMePB(
            @NotBlank
            @Email String email,
            @NotBlank String password,
            @NotBlank String nom,
            @NotBlank String prenom,
            String telephone,
            @Past Date dateNaissance,
            String adresse) {

    }

    public record UtilisateurCreateUserPB(
            @NotBlank
            @Email String email,
            @NotBlank String nom,
            @NotBlank String prenom,
            String telephone,
            @Past Date dateNaissance,
            String adresse) {

    }

    public record UtilisateurReadRB(
            Integer id,
            String nom,
            String prenom,
            String email,
            String statut,
            String telephone,
            String role,
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
            Date dateNaissance,
            String adresse,
            Integer organisationId) {

        @Override
        public String toString() {
            String dateStr = null;
            if (dateNaissance != null) {
                // Formater la date en yyyy-MM-dd
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                dateStr = sdf.format(dateNaissance);
            }

            return "UtilisateurReadRB["
                    + "id=" + id
                    + ", nom=" + nom
                    + ", prenom=" + prenom
                    + ", email=" + email
                    + ", statut=" + statut
                    + ", telephone=" + telephone
                    + ", role=" + role
                    + ", dateNaissance=" + dateStr
                    + ", adresse=" + adresse
                    + ", organisationId=" + organisationId
                    + ']';
        }
    }

    public record UtilisateurRB(
            Integer id,
            String nom,
            String prenom,
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
            Date dateNaissance) {

        @Override
        public String toString() {
            String dateStr = null;
            if (dateNaissance != null) {
                // Formater la date en yyyy-MM-dd
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                dateStr = sdf.format(dateNaissance);
            }

            return "UtilisateurReadRB["
                    + "id=" + id
                    + ", nom=" + nom
                    + ", prenom=" + prenom
                    + ", dateNaissance=" + dateStr
                    + ']';
        }
    }

    public record UtilisateurLoginPB(
            @NotBlank
            @Email String email,
            @NotBlank String password) {

    }

    public record UtilisateurEmailPB(
            @NotBlank
            @Email String email) {

    }

    public record ResetPasswordPB(
            @NotBlank
            String password) {

    }
}
