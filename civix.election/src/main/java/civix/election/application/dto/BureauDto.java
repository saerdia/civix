package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class BureauDto {

    public record BureauCreatePB(
            @NotNull(message = "La référence du collège est obligatoire")
            Integer collegeId,

            Integer bureauCentralId,

            @NotBlank(message = "Le nom du bureau est obligatoire")
            String nom) {
    }

    public record BureauUpdatePB(
            Integer bureauCentralId,

            @NotBlank(message = "Le nom du bureau est obligatoire")
            String nom) {
    }

    public record BureauRB(
            Integer id,
            String nom,
            Integer collegeId,
            Integer bureauCentralId,
            Date createdAt,
            Date updatedAt) {
    }
}