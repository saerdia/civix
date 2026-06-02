package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class ScrutinDto {

    public record ScrutinCreatePB(
            @NotNull(message = "La référence du collège est obligatoire")
            Integer collegeId,

            @NotBlank(message = "Le nom du scrutin est obligatoire")
            String nom,

            String description) {
    }

    public record ScrutinUpdatePB(
            @NotBlank(message = "Le nom du scrutin est obligatoire")
            String nom,

            String description) {
    }

    public record ScrutinRB(
            Integer id,
            String nom,
            String description,
            Integer collegeId,
            Date createdAt,
            Date updatedAt) {
    }
}