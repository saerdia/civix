package civix.election.application.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class TourDto {

    public record TourCreatePB(
            @NotNull(message = "La référence du scrutin est obligatoire")
            Integer scrutinId,

            @NotNull(message = "Le numéro du tour est obligatoire")
            Integer numero,

            @NotNull(message = "La date de début est obligatoire")
            Date dateDebut,

            @NotNull(message = "La date de fin est obligatoire")
            Date dateFin) {
    }

    public record TourUpdatePB(
            @NotNull(message = "Le numéro du tour est obligatoire")
            Integer numero,

            @NotNull(message = "La date de début est obligatoire")
            Date dateDebut,

            @NotNull(message = "La date de fin est obligatoire")
            Date dateFin) {
    }

    public record TourRB(
            Integer id,
            Integer scrutinId,
            Integer numero,
            Date dateDebut,
            Date dateFin,
            String statut,
            Date createdAt,
            Date updatedAt) {
    }
}