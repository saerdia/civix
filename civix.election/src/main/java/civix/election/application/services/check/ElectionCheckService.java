package civix.election.application.services.check;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Labels;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.College;
import civix.core.model.entities.Election;
import civix.core.model.entities.Organisation;
import civix.election.application.dto.ElectionDto;
import civix.election.application.services.crud.OrganisationService;
import civix.election.infrastructure.repository.CollegeRepository;
import civix.election.infrastructure.repository.ElectionRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ElectionCheckService extends AbstractElectionCheckService {

    private final OrganisationService organisationService;
    private final ElectionRepository electionRepository;
    private final CollegeRepository collegeRepository;
    private final ElectionAccessService electionAccessService;

    public ElectionCheckService(
            OrganisationService organisationService,
            ElectionRepository electionRepository,
            CollegeRepository collegeRepository,
            ElectionAccessService electionAccessService
    ) {
        this.organisationService = organisationService;
        this.electionRepository = electionRepository;
        this.collegeRepository = collegeRepository;
        this.electionAccessService = electionAccessService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer electionId,
            UtilisateurDto.UtilisateurReadRB admin
    ) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED)
                .orElseThrow(() ->
                        new BusinessException(
                                400,
                                ErrorCodes.INVALID_REFERENCE,
                                "Référence invalide : élection inexistante."
                        )
                );

        electionAccessService.accessElection(election.getId(), organisation);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        checkElectionDates(election, checks, issues);
        checkCollegesPresence(election, checks, issues);

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private void checkElectionDates(
            Election election,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        boolean ok = election.getDateDebut() != null
                && election.getDateFin() != null
                && election.getDateDebut().before(election.getDateFin());

        addCheck(
                checks,
                "ELECTION_DATES_VALID",
                "Dates de l'élection valides",
                ok,
                ok
                        ? "Les dates de l'élection sont cohérentes."
                        : "Les dates de l'élection sont incohérentes."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "INVALID_ELECTION_DATES",
                    "Les dates de l'élection sont invalides.",
                    "ELECTION",
                    election.getId()
            );
        }
    }

    private void checkCollegesPresence(
            Election election,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<College> colleges = collegeRepository.findByElectionIdAndStatutNot(
                election,
                Status.DELETED
        );

        boolean ok = !colleges.isEmpty();

        addCheck(
                checks,
                "ELECTION_HAS_COLLEGES",
                "Au moins un collège est présent",
                ok,
                ok
                        ? colleges.size() + " collège(s) trouvé(s)."
                        : "Aucun collège trouvé."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_COLLEGE_FOUND",
                    "Aucun collège n'est défini pour cette élection.",
                    "ELECTION",
                    election.getId()
            );
        }
    }
}