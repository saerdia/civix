package civix.election.application.dto;

import civix.election.application.validation.annotation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;
import java.util.List;

public class ElectionDto {

    public record ElectionCreatePB(
            @NotNull(message = "La référence de l'organisation est obligatoire")
            Integer organisationId,
            @NotNull(message = "La référence du type d'élection est obligatoire")
            Integer typeElectionId,
            @NotBlank(message = "Le nom de l'élection est obligatoire")
            String nom,
            String description,
            @NotNull(message = "La date de début est obligatoire")
            Date dateDebut,
            @NotNull(message = "La date de fin est obligatoire")
            Date dateFin) {

    }

    public record ElectionUpdatePB(
            @NotBlank(message = "Le nom de l'élection est obligatoire")
            String nom,
            String description,
            @NotNull(message = "La date de début est obligatoire")
            Date dateDebut,
            @NotNull(message = "La date de fin est obligatoire")
            Date dateFin) {

    }

    public record ElectionRB(
            Integer id,
            Integer organisationId,
            Integer typeElectionId,
            String nom,
            String description,
            Date dateDebut,
            Date dateFin,
            String statut,
            Date createdAt,
            Date updatedAt) {

    }

    @ValidDateRange(start = "dateDebut", end = "dateFin")
    public record DeleguesPersonnelSnInitializePB(
            @NotBlank(message = "Le nom de l'élection est obligatoire")
            @Size(max = 255, message = "Le nom de l'élection ne doit pas dépasser 255 caractères")
            String nom,
            @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
            String description,
            @NotNull(message = "La date de début est obligatoire")
            Date dateDebut,
            @NotNull(message = "La date de fin est obligatoire")
            Date dateFin,
            @NotNull(message = "La liste des collèges est obligatoire")
            @Size(min = 1, message = "Au moins un collège est obligatoire")
            List<
                @NotBlank(message = "Le nom du collège est obligatoire")
            @Size(max = 255, message = "Le nom du collège ne doit pas dépasser 255 caractères") String> nomsColleges) {

    }

    public record DeleguesPersonnelSnInitializeRB(
            Integer electionId,
            String electionStatus,
            List<Integer> collegeIds,
            List<Integer> scrutinIds) {

    }

    public record ElectionConfigurationStatusRB(
            Integer electionId,
            String electionNom,
            String electionStatus,
            boolean configurable,
            int completionPercentage,
            SummaryRB summary,
            List<CheckRB> checks,
            List<IssueRB> blockingIssues,
            List<IssueRB> warnings) {

    }

    public record SummaryRB(
            int collegesCount,
            int bureauxCount,
            int scrutinsCount,
            int toursCount,
            int reglesTour1Count,
            int urnesCount,
            int electeursCount,
            int listesCount,
            int candidatsCount) {

    }

    public record CheckStatusRB(
            List<CheckRB> checks,
            List<IssueRB> issues) {

    }

    public record CheckRB(
            String code,
            String label,
            boolean ok,
            String detail) {

    }

    public record IssueRB(
            String severity,
            String code,
            String message,
            String scope,
            Integer entityId) {

    }
}
