package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class ElecteurDto {

    public record ElecteurCreatePB(
            @NotNull(message = "La référence du bureau est obligatoire")
            Integer bureauId,

            @NotNull(message = "La référence de l'utilisateur est obligatoire")
            Integer utilisateurId,

            @NotBlank(message = "Le numéro d'électeur est obligatoire")
            String numeroElecteur) {
    }

    public record ElecteurUpdatePB(
            @NotBlank(message = "Le numéro d'électeur est obligatoire")
            String numeroElecteur) {
    }

    public record ElecteurRB(
            Integer id,
            Integer bureauId,
            Integer utilisateurId,
            String numeroElecteur,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}