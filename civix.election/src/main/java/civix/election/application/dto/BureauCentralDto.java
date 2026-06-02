package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class BureauCentralDto {

    public record BureauCentralCreatePB(
            @NotNull(message = "La référence du collège est obligatoire")
            Integer collegeId,

            @NotBlank(message = "Le nom du bureau central est obligatoire")
            String nom) {
    }

    public record BureauCentralUpdatePB(
            @NotBlank(message = "Le nom du bureau central est obligatoire")
            String nom) {
    }

    public record BureauCentralRB(
            Integer id,
            String nom,
            Integer collegeId,
            Date createdAt,
            Date updatedAt) {
    }
}