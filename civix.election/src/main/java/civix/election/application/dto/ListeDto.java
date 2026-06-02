package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class ListeDto {

    public record ListeCreatePB(
            @NotNull(message = "La référence du scrutin est obligatoire")
            Integer scrutinId,

            @NotBlank(message = "Le nom de la liste est obligatoire")
            String nom,

            @NotBlank(message = "Le type de la liste est obligatoire")
            String type,

            String description,

            String couleur) {
    }

    public record ListeUpdatePB(
            @NotBlank(message = "Le nom de la liste est obligatoire")
            String nom,

            @NotBlank(message = "Le type de la liste est obligatoire")
            String type,

            String description,

            String couleur) {
    }

    public record ListeRB(
            Integer id,
            String nom,
            String type,
            String description,
            String couleur,
            Integer scrutinId,
            Date createdAt,
            Date updatedAt) {
    }
}