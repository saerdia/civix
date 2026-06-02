package civix.election.application.services.check;

import civix.core.constantes.CheckCodes;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.BureauCentralDto;
import civix.election.application.dto.BureauDto;
import civix.election.application.dto.CollegeDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.services.crud.BureauCentralService;
import civix.election.application.services.crud.BureauService;
import civix.election.application.services.crud.CollegeService;
import civix.election.application.services.crud.ScrutinService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CollegeCheckService extends AbstractElectionCheckService {

    private final CollegeService collegeService;
    private final BureauService bureauService;
    private final BureauCentralService bureauCentralService;
    private final ScrutinService scrutinService;

    public CollegeCheckService(
            CollegeService collegeService,
            BureauService bureauService,
            BureauCentralService bureauCentralService,
            ScrutinService scrutinService
    ) {
        this.collegeService = collegeService;
        this.bureauService = bureauService;
        this.bureauCentralService = bureauCentralService;
        this.scrutinService = scrutinService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer collegeId,
            UtilisateurDto.UtilisateurReadRB admin,
            List<String> checkList
    ) {
        CollegeDto.CollegeRB college = collegeService.get(collegeId, admin);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        if (shouldRun(checkList, CheckCodes.COLLEGE_HAS_BUREAUX)) {
            checkBureauxPresence(admin, college, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.COLLEGE_HAS_BUREAU_CENTRAL)) {
            checkBureauCentralPresence(admin, college, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.COLLEGE_HAS_SCRUTINS)) {
            checkScrutinsPresence(admin, college, checks, issues);
        }

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private boolean shouldRun(List<String> checkList, String checkCode) {
        return checkList == null || checkList.isEmpty() || checkList.contains(checkCode);
    }

    private void checkBureauxPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            CollegeDto.CollegeRB college,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<BureauDto.BureauRB> bureaux = bureauService.list(college.id(), null, admin);

        boolean ok = !bureaux.isEmpty();

        addCheck(
                checks,
                CheckCodes.COLLEGE_HAS_BUREAUX,
                "Au moins un bureau est présent",
                ok,
                ok
                        ? "Le collège \"" + college.nom() + "\" contient " + bureaux.size() + " bureau(x)."
                        : "Aucun bureau n'est encore défini pour le collège \"" + college.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_BUREAU_FOUND",
                    "Aucun bureau n'est encore défini pour le collège \"" + college.nom() + "\".",
                    "COLLEGE",
                    college.id()
            );
        }
    }

    private void checkBureauCentralPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            CollegeDto.CollegeRB college,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<BureauCentralDto.BureauCentralRB> bureauxCentraux =
                bureauCentralService.list(college.id(), admin);

        boolean ok = !bureauxCentraux.isEmpty();

        addCheck(
                checks,
                CheckCodes.COLLEGE_HAS_BUREAU_CENTRAL,
                "Au moins un bureau central est présent",
                ok,
                ok
                        ? "Le collège \"" + college.nom() + "\" contient " + bureauxCentraux.size() + " bureau(x) central(aux)."
                        : "Aucun bureau central n'est encore défini pour le collège \"" + college.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.WARNING,
                    "NO_BUREAU_CENTRAL_FOUND",
                    "Aucun bureau central n'est encore défini pour le collège \"" + college.nom() + "\".",
                    "COLLEGE",
                    college.id()
            );
        }
    }

    private void checkScrutinsPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            CollegeDto.CollegeRB college,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<ScrutinDto.ScrutinRB> scrutins = scrutinService.list(college.id(), admin);

        boolean ok = !scrutins.isEmpty();

        addCheck(
                checks,
                CheckCodes.COLLEGE_HAS_SCRUTINS,
                "Au moins un scrutin est présent",
                ok,
                ok
                        ? "Le collège \"" + college.nom() + "\" contient " + scrutins.size() + " scrutin(s)."
                        : "Aucun scrutin n'est encore défini pour le collège \"" + college.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_SCRUTIN_FOUND",
                    "Aucun scrutin n'est encore défini pour le collège \"" + college.nom() + "\".",
                    "COLLEGE",
                    college.id()
            );
        }
    }
}