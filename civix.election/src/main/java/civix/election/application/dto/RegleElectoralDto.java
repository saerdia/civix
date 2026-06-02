package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

public class RegleElectoralDto {

    public record RegleElectoralCreatePB(
            @NotNull(message = "La référence du tour est obligatoire")
            Integer tourId,
            BigDecimal quorum,
            Short majoriteAbsolue,
            BigDecimal majoritePourcentage,
            BigDecimal seuilAccesTourSuivant,
            Integer maxCandidatsTourSuivant,
            String modeRepartition,
            BigDecimal seuilElimination) {
    }

    public record RegleElectoralUpdatePB(
            BigDecimal quorum,
            Short majoriteAbsolue,
            BigDecimal majoritePourcentage,
            BigDecimal seuilAccesTourSuivant,
            Integer maxCandidatsTourSuivant,
            String modeRepartition,
            BigDecimal seuilElimination) {
    }

    public record RegleElectoralRB(
            Integer id,
            Integer tourId,
            BigDecimal quorum,
            Short majoriteAbsolue,
            BigDecimal majoritePourcentage,
            BigDecimal seuilAccesTourSuivant,
            Integer maxCandidatsTourSuivant,
            String modeRepartition,
            BigDecimal seuilElimination,
            Date createdAt,
            Date updatedAt) {
    }
}