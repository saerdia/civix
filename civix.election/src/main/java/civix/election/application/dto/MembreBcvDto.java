package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class MembreBcvDto {

    public record MembreBcvCreatePB(
            @NotNull(message = "La référence du bureau central est obligatoire")
            Integer bureauCentralId,

            @NotNull(message = "La référence de l'utilisateur est obligatoire")
            Integer utilisateurId,

            @NotBlank(message = "Le rôle du membre est obligatoire")
            String role) {
    }

    public record MembreBcvUpdatePB(
            @NotBlank(message = "Le rôle du membre est obligatoire")
            String role) {
    }

    public record MembreBcvRB(
            Integer id,
            Integer bureauCentralId,
            Integer utilisateurId,
            String role,
            Date createdAt,
            Date updatedAt) {
    }
}