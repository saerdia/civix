package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Date;

public class FormationDto {

    public record FormationCreatePB(
            @NotBlank(message = "Le nom de la formation est obligatoire")
            String nom,

            @NotBlank(message = "Le pays de la formation est obligatoire")
            String pays,

            String sigle,

            @NotBlank(message = "Le type de la formation est obligatoire")
            String type,

            String description) {
    }

    public record FormationUpdatePB(
            @NotBlank(message = "Le nom de la formation est obligatoire")
            String nom,

            @NotBlank(message = "Le pays de la formation est obligatoire")
            String pays,

            String sigle,

            @NotBlank(message = "Le type de la formation est obligatoire")
            String type,

            String description) {
    }

    public record FormationRB(
            Integer id,
            String nom,
            String pays,
            String sigle,
            String type,
            String description,
            Date createdAt,
            Date updatedAt) {
    }
}