package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class UrneDto {

    public record UrneCreatePB(
            @NotNull(message = "La référence du tour est obligatoire")
            Integer tourId,

            @NotNull(message = "La référence du bureau est obligatoire")
            Integer bureauId,

            @NotBlank(message = "Le code de l'urne est obligatoire")
            String code) {
    }

    public record UrneUpdatePB(
            @NotBlank(message = "Le code de l'urne est obligatoire")
            String code) {
    }

    public record UrneRB(
            Integer id,
            Integer tourId,
            Integer bureauId,
            String code,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}