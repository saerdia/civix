package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Date;

public class PosteDto {

    public record PosteCreatePB(
            @NotNull(message = "La référence du scrutin est obligatoire")
            Integer scrutinId,

            @NotBlank(message = "Le nom du poste est obligatoire")
            String nom,

            @NotBlank(message = "Le type du poste est obligatoire")
            String type,

            String description,

            @NotNull(message = "Le nombre de places est obligatoire")
            @Positive(message = "Le nombre de places doit être strictement positif")
            Integer nombrePlaces) {
    }

    public record PosteUpdatePB(
            @NotBlank(message = "Le nom du poste est obligatoire")
            String nom,

            @NotBlank(message = "Le type du poste est obligatoire")
            String type,

            String description,

            @NotNull(message = "Le nombre de places est obligatoire")
            @Positive(message = "Le nombre de places doit être strictement positif")
            Integer nombrePlaces) {
    }

    public record PosteRB(
            Integer id,
            String nom,
            String type,
            String description,
            Integer nombrePlaces,
            Integer scrutinId,
            Date createdAt,
            Date updatedAt) {
    }
}