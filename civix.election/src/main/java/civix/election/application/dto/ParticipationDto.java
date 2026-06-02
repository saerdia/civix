package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class ParticipationDto {

    public record ParticipationCreatePB(
            @NotNull(message = "La référence du tour est obligatoire")
            Integer tourId,

            @NotNull(message = "La référence de la liste est obligatoire")
            Integer listeId) {
    }

    public record ParticipationRB(
            Integer id,
            Integer tourId,
            Integer listeId,
            Date createdAt,
            Date updatedAt) {
    }
}