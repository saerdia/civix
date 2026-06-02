package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Date;

public class CandidatDto {

    public record CandidatCreatePB(
            @NotNull(message = "La référence de l'utilisateur est obligatoire")
            Integer utilisateurId,

            @NotNull(message = "La référence de la liste est obligatoire")
            Integer listeId,

            @NotNull(message = "La référence du poste est obligatoire")
            Integer posteId,

            Integer formationId,

            @NotNull(message = "L'ordre du candidat est obligatoire")
            @Positive(message = "L'ordre du candidat doit être strictement positif")
            Integer ordre) {
    }

    public record CandidatUpdatePB(
            Integer formationId,

            @NotNull(message = "L'ordre du candidat est obligatoire")
            @Positive(message = "L'ordre du candidat doit être strictement positif")
            Integer ordre) {
    }

    public record CandidatRB(
            Integer id,
            Integer utilisateurId,
            Integer listeId,
            Integer posteId,
            Integer formationId,
            Integer ordre,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}