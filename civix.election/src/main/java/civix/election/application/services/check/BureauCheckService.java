package civix.election.application.services.check;

import civix.core.constantes.CheckCodes;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.BureauDto;
import civix.election.application.dto.CollegeDto;
import civix.election.application.dto.ElecteurDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.MembreBvDto;
import civix.election.application.services.crud.BureauService;
import civix.election.application.services.crud.CollegeService;
import civix.election.application.services.crud.ElecteurService;
import civix.election.application.services.crud.MembreBvService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BureauCheckService extends AbstractElectionCheckService {

    private final BureauService bureauService;
    private final ElecteurService electeurService;
    private final MembreBvService membreBvService;
    private final CollegeService collegeService;

    public BureauCheckService(
            BureauService bureauService,
            ElecteurService electeurService,
            MembreBvService membreBvService,
            CollegeService collegeService
    ) {
        this.bureauService = bureauService;
        this.electeurService = electeurService;
        this.membreBvService = membreBvService;
        this.collegeService = collegeService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer bureauId,
            UtilisateurDto.UtilisateurReadRB admin,
            List<String> checkList,
            List<String> requiredRoles
    ) {
        BureauDto.BureauRB bureau = bureauService.get(bureauId, admin);
        CollegeDto.CollegeRB college = collegeService.get(bureau.collegeId(), admin);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        if (shouldRun(checkList, CheckCodes.BUREAU_HAS_ELECTEURS)) {
            checkElecteursPresence(admin, bureau, college, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.BUREAU_HAS_REQUIRED_MEMBERS)) {
            checkRequiredMembers(admin, bureau, college, requiredRoles, checks, issues);
        }

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private boolean shouldRun(List<String> checkList, String checkCode) {
        return checkList == null || checkList.isEmpty() || checkList.contains(checkCode);
    }

    private void checkElecteursPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            BureauDto.BureauRB bureau,
            CollegeDto.CollegeRB college,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<ElecteurDto.ElecteurRB> electeurs = electeurService.list(bureau.id(), null, admin);

        boolean ok = !electeurs.isEmpty();

        addCheck(
                checks,
                CheckCodes.BUREAU_HAS_ELECTEURS,
                "Au moins un électeur est rattaché au bureau",
                ok,
                ok
                        ? "Le bureau \"" + bureau.nom() + "\" du collège \"" + college.nom() + "\" contient "
                        + electeurs.size() + " électeur(s)."
                        : "Aucun électeur n'est encore rattaché au bureau \"" + bureau.nom()
                        + "\" du collège \"" + college.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_ELECTEUR_FOUND",
                    "Aucun électeur n'est encore rattaché au bureau \"" + bureau.nom()
                    + "\" du collège \"" + college.nom() + "\".",
                    "BUREAU",
                    bureau.id()
            );
        }
    }

    private void checkRequiredMembers(
            UtilisateurDto.UtilisateurReadRB admin,
            BureauDto.BureauRB bureau,
            CollegeDto.CollegeRB college,
            List<String> requiredRoles,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<MembreBvDto.MembreBvRB> membres = membreBvService.list(bureau.id(), null, admin);

        List<String> effectiveRequiredRoles = requiredRoles == null ? List.of() : requiredRoles;
        List<String> missingRoles = new ArrayList<>();

        for (String role : effectiveRequiredRoles) {
            boolean present = membres.stream().anyMatch(m -> role.equals(m.role()));
            if (!present) {
                missingRoles.add(role);
            }
        }

        boolean ok = missingRoles.isEmpty();

        addCheck(
                checks,
                CheckCodes.BUREAU_HAS_REQUIRED_MEMBERS,
                "Les membres obligatoires du bureau sont présents",
                ok,
                ok
                        ? "Tous les membres obligatoires sont présents pour le bureau \"" + bureau.nom()
                        + "\" du collège \"" + college.nom() + "\"."
                        : "Il manque des membres obligatoires pour le bureau \"" + bureau.nom()
                        + "\" du collège \"" + college.nom() + "\" : "
                        + String.join(", ", missingRoles) + "."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "MISSING_REQUIRED_BUREAU_MEMBERS",
                    "Il manque des membres obligatoires pour le bureau \"" + bureau.nom()
                    + "\" du collège \"" + college.nom() + "\" : "
                    + String.join(", ", missingRoles) + ".",
                    "BUREAU",
                    bureau.id()
            );
        }
    }
}
