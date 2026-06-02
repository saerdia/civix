package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class MembreBvDto {

    public record MembreBvCreatePB(
            @NotNull(message = "La référence du bureau est obligatoire")
            Integer bureauId,

            @NotNull(message = "La référence de l'utilisateur est obligatoire")
            Integer utilisateurId,

            @NotBlank(message = "Le rôle du membre est obligatoire")
            String role) {
    }

    public record MembreBvUpdatePB(
            @NotBlank(message = "Le rôle du membre est obligatoire")
            String role) {
    }

    public record MembreBvRB(
            Integer id,
            Integer bureauId,
            Integer utilisateurId,
            String role,
            Date createdAt,
            Date updatedAt) {
    }
}