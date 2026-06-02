package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class EmargementDto {

    public record EmargementCreatePB(
            @NotNull(message = "La référence de l'électeur est obligatoire")
            Integer electeurId,

            @NotNull(message = "La référence du tour est obligatoire")
            Integer tourId) {
    }

    public record EmargementRB(
            Integer id,
            Integer electeurId,
            Integer tourId,
            Date createdAt) {
    }
}