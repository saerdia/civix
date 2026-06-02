package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.Date;

public class ResultatListeDto {

//    public record ResultatListeCreatePB(
//            @NotNull(message = "La référence du dépouillement est obligatoire")
//            Integer deplouillementId,
//
//            @NotNull(message = "La référence de la liste est obligatoire")
//            Integer listeId,
//
//            @NotNull(message = "Le nombre de voix est obligatoire")
//            @PositiveOrZero(message = "Le nombre de voix doit être positif ou nul")
//            Integer nombreVoix,
//
//            BigDecimal pourcentage) {
//    }
//
//    public record ResultatListeUpdatePB(
//            @NotNull(message = "Le nombre de voix est obligatoire")
//            @PositiveOrZero(message = "Le nombre de voix doit être positif ou nul")
//            Integer nombreVoix,
//
//            BigDecimal pourcentage,
//
//            @NotNull(message = "Le statut du résultat est obligatoire")
//            String statut) {
//    }

    public record ResultatListeRB(
            Integer id,
            Integer deplouillementId,
            Integer listeId,
            Integer nombreVoix,
            BigDecimal pourcentage,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}