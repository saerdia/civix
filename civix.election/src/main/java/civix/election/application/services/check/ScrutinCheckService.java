package civix.election.application.services.check;

import civix.core.constantes.CheckCodes;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.ListeDto;
import civix.election.application.dto.PosteDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.dto.TourDto;
import civix.election.application.services.crud.ListeService;
import civix.election.application.services.crud.PosteService;
import civix.election.application.services.crud.ScrutinService;
import civix.election.application.services.crud.TourService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ScrutinCheckService extends AbstractElectionCheckService {

    private final ScrutinService scrutinService;
    private final PosteService posteService;
    private final ListeService listeService;
    private final TourService tourService;

    public ScrutinCheckService(
            ScrutinService scrutinService,
            PosteService posteService,
            ListeService listeService,
            TourService tourService
    ) {
        this.scrutinService = scrutinService;
        this.posteService = posteService;
        this.listeService = listeService;
        this.tourService = tourService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer scrutinId,
            UtilisateurDto.UtilisateurReadRB admin,
            List<String> checkList
    ) {
        ScrutinDto.ScrutinRB scrutin = scrutinService.get(scrutinId, admin);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        if (shouldRun(checkList, CheckCodes.SCRUTIN_HAS_POSTES)) {
            checkPostesPresence(admin, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.SCRUTIN_HAS_LISTES)) {
            checkListesPresence(admin, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.SCRUTIN_HAS_TOURS)) {
            checkToursPresence(admin, scrutin, checks, issues);
        }

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private boolean shouldRun(List<String> checkList, String checkCode) {
        return checkList == null || checkList.isEmpty() || checkList.contains(checkCode);
    }

    private void checkPostesPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<PosteDto.PosteRB> postes = posteService.list(scrutin.id(), admin);

        boolean ok = !postes.isEmpty();

        addCheck(
                checks,
                CheckCodes.SCRUTIN_HAS_POSTES,
                "Au moins un poste est présent",
                ok,
                ok
                        ? "Le scrutin \"" + scrutin.nom() + "\" contient " + postes.size() + " poste(s)."
                        : "Aucun poste n'est encore défini pour le scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_POSTE_FOUND",
                    "Aucun poste n'est encore défini pour le scrutin \"" + scrutin.nom() + "\".",
                    "SCRUTIN",
                    scrutin.id()
            );
        }
    }

    private void checkListesPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<ListeDto.ListeRB> listes = listeService.list(scrutin.id(), admin);

        boolean ok = !listes.isEmpty();

        addCheck(
                checks,
                CheckCodes.SCRUTIN_HAS_LISTES,
                "Au moins une liste est présente",
                ok,
                ok
                        ? "Le scrutin \"" + scrutin.nom() + "\" contient " + listes.size() + " liste(s)."
                        : "Aucune liste n'est encore définie pour le scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_LISTE_FOUND",
                    "Aucune liste n'est encore définie pour le scrutin \"" + scrutin.nom() + "\".",
                    "SCRUTIN",
                    scrutin.id()
            );
        }
    }

    private void checkToursPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<TourDto.TourRB> tours = tourService.list(scrutin.id(), admin);

        boolean ok = !tours.isEmpty();

        addCheck(
                checks,
                CheckCodes.SCRUTIN_HAS_TOURS,
                "Au moins un tour est présent",
                ok,
                ok
                        ? "Le scrutin \"" + scrutin.nom() + "\" contient " + tours.size() + " tour(s)."
                        : "Aucun tour n'est encore défini pour le scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_TOUR_FOUND",
                    "Aucun tour n'est encore défini pour le scrutin \"" + scrutin.nom() + "\".",
                    "SCRUTIN",
                    scrutin.id()
            );
        }
    }
}