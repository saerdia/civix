package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

public class FormationListeDto {

    public record FormationListeCreatePB(
            @NotNull(message = "La référence de la formation est obligatoire")
            Integer formationId,

            @NotNull(message = "La référence de la liste est obligatoire")
            Integer listeId,

            BigDecimal pourcentage) {
    }

    public record FormationListeUpdatePB(
            BigDecimal pourcentage) {
    }

    public record FormationListeRB(
            Integer id,
            Integer formationId,
            Integer listeId,
            BigDecimal pourcentage,
            Date createdAt) {
    }
}