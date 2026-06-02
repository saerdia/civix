/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.Date;

/**
 *
 * @author A1047782
 */
public class OrganisationDto {

    public record OrganisationCreatePB(
            @NotBlank(message = "Le nom de l'organisation est obligatoire.")
            String nom,
            String adresse,
            @Email(message = "L'adresse email de l'organisation n'est pas valide.")
            String email,
            @NotBlank(message = "Le numéro de téléphone est obligatoire.")
            String telephone) {

    }

    public record OrganisationUpdatePB(
            @Pattern(regexp = ".*\\S.*", message = "Le nom de l'organisation ne peut pas être vide.")
            String nom,
            String adresse,
            @Pattern(regexp = ".*\\S.*", message = "Le numéro de téléphone ne peut pas être vide..")
            String telephone) {

    }

    public record OrganisationRB(
            Integer id,
            String nom,
            String adresse,
            String email,
            String telephone,
            String statut,
            Date createdAt,
            Date updatedAt) {

    }
}
