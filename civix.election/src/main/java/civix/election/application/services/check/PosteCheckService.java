package civix.election.application.services.check;

import civix.core.constantes.CheckCodes;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.CandidatDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.PosteDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.services.crud.CandidatService;
import civix.election.application.services.crud.PosteService;
import civix.election.application.services.crud.ScrutinService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PosteCheckService extends AbstractElectionCheckService {

    private final PosteService posteService;
    private final ScrutinService scrutinService;
    private final CandidatService candidatService;

    public PosteCheckService(
            PosteService posteService,
            ScrutinService scrutinService,
            CandidatService candidatService
    ) {
        this.posteService = posteService;
        this.scrutinService = scrutinService;
        this.candidatService = candidatService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer posteId,
            UtilisateurDto.UtilisateurReadRB admin,
            List<String> checkList
    ) {
        PosteDto.PosteRB poste = posteService.get(posteId, admin);
        ScrutinDto.ScrutinRB scrutin = scrutinService.get(poste.scrutinId(), admin);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        if (shouldRun(checkList, CheckCodes.POSTE_HAS_VALID_NOMBRE_PLACES)) {
            checkNombrePlaces(poste, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.POSTE_HAS_CANDIDATS)) {
            checkCandidatsPresence(admin, poste, scrutin, checks, issues);
        }

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private boolean shouldRun(List<String> checkList, String checkCode) {
        return checkList == null || checkList.isEmpty() || checkList.contains(checkCode);
    }

    private void checkNombrePlaces(
            PosteDto.PosteRB poste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        boolean ok = poste.nombrePlaces() > 0;

        addCheck(
                checks,
                CheckCodes.POSTE_HAS_VALID_NOMBRE_PLACES,
                "Le nombre de places du poste est valide",
                ok,
                ok
                        ? "Le poste \"" + poste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" prévoit " + poste.nombrePlaces() + " place(s)."
                        : "Le nombre de places du poste \"" + poste.nom()
                        + "\" du scrutin \"" + scrutin.nom() + "\" est invalide."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "INVALID_NOMBRE_PLACES",
                    "Le nombre de places du poste \"" + poste.nom()
                    + "\" du scrutin \"" + scrutin.nom() + "\" doit être supérieur à zéro.",
                    "POSTE",
                    poste.id()
            );
        }
    }

    private void checkCandidatsPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            PosteDto.PosteRB poste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<CandidatDto.CandidatRB> candidats = candidatService.list(null, poste.id(), admin);

        boolean ok = !candidats.isEmpty();

        addCheck(
                checks,
                CheckCodes.POSTE_HAS_CANDIDATS,
                "Au moins un candidat est rattaché au poste",
                ok,
                ok
                        ? "Le poste \"" + poste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" contient " + candidats.size() + " candidat(s)."
                        : "Aucun candidat n'est encore rattaché au poste \"" + poste.nom()
                        + "\" du scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.WARNING,
                    "NO_CANDIDAT_FOUND",
                    "Aucun candidat n'est encore rattaché au poste \"" + poste.nom()
                    + "\" du scrutin \"" + scrutin.nom() + "\".",
                    "POSTE",
                    poste.id()
            );
        }
    }
}
