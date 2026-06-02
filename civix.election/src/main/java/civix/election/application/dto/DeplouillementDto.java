package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Date;

public class DeplouillementDto {

    public record DeplouillementCreatePB(
            @NotNull(message = "La référence de l'urne est obligatoire")
            Integer urneId,

            @NotNull(message = "La date de début est obligatoire")
            Date startedAt,

            Date finishedAt,

            @NotNull(message = "Le hash du résultat est obligatoire")
            byte[] hashResultat,

            @NotNull(message = "La version est obligatoire")
            @Positive(message = "La version doit être strictement positive")
            Integer version) {
    }

    public record DeplouillementUpdatePB(
            @NotNull(message = "La date de début est obligatoire")
            Date startedAt,

            Date finishedAt,

            @NotNull(message = "Le hash du résultat est obligatoire")
            byte[] hashResultat,

            @NotNull(message = "La version est obligatoire")
            @Positive(message = "La version doit être strictement positive")
            Integer version,

            @NotNull(message = "Le statut du dépouillement est obligatoire")
            String statut) {
    }

    public record DeplouillementRB(
            Integer id,
            Integer urneId,
            Date startedAt,
            Date finishedAt,
            Integer version,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}