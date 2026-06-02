package civix.election.application.dto;

import java.util.List;

public class ElectionConfigurationDto {

    public record InitializePB(
            Integer organisationId,
            Integer typeElectionId,
            String nom,
            String description,
            java.util.Date dateDebut,
            java.util.Date dateFin) {

    }

    public record InitializeRB(
            Integer electionId,
            String electionStatus,
            String configStatus,
            Integer configVersion) {

    }

    public record DraftConfigRB(
            Integer electionId,
            Integer fileId,
            String fileName,
            String configStatus,
            Integer configVersion) {

    }

    public record ConfigurationTemplateRB(
            Integer electionId,
            Integer fileId,
            String fileName,
            String configStatus,
            Integer configVersion) {

    }

    public record ConfigurationImportRB(
            Integer electionId,
            Integer importId,
            Integer fileId,
            String importStatus,
            String configStatus,
            Integer configVersion,
            int errorCount,
            int warningCount) {

    }

    public record ConfigurationValidationRB(
            Integer electionId,
            Integer importId,
            String importStatus,
            String configStatus,
            boolean valid,
            int errorCount,
            int warningCount) {

    }

    public record ConfigurationIssueRB(
            String severity,
            String sheetName,
            Integer rowNumber,
            String columnName,
            String code,
            String message) {

    }

    public record ConfigurationReportRB(
            Integer electionId,
            Integer importId,
            String electionStatus,
            String configStatus,
            String importStatus,
            Integer configVersion,
            int errorCount,
            int warningCount,
            List<ConfigurationIssueRB> issues) {

    }
}
