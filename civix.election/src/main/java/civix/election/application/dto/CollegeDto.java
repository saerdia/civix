package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class CollegeDto {

    public record CollegeCreatePB(
            @NotNull(message = "La référence de l'élection est obligatoire")
            Integer electionId,

            @NotBlank(message = "Le nom du collège est obligatoire")
            String nom,

            String description) {
    }

    public record CollegeUpdatePB(
            @NotBlank(message = "Le nom du collège est obligatoire")
            String nom,

            String description) {
    }

    public record CollegeRB(
            Integer id,
            String nom,
            String description,
            Integer electionId,
            Date createdAt,
            Date updatedAt) {
    }
}