package civix.election.application.services.check;

import civix.core.constantes.CheckCodes;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.CandidatDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.FormationListeDto;
import civix.election.application.dto.ListeDto;
import civix.election.application.dto.ParticipationDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.services.crud.CandidatService;
import civix.election.application.services.crud.FormationListeService;
import civix.election.application.services.crud.ListeService;
import civix.election.application.services.crud.ParticipationService;
import civix.election.application.services.crud.ScrutinService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ListeCheckService extends AbstractElectionCheckService {

    private final ListeService listeService;
    private final ScrutinService scrutinService;
    private final CandidatService candidatService;
    private final FormationListeService formationListeService;
    private final ParticipationService participationService;

    public ListeCheckService(
            ListeService listeService,
            ScrutinService scrutinService,
            CandidatService candidatService,
            FormationListeService formationListeService,
            ParticipationService participationService
    ) {
        this.listeService = listeService;
        this.scrutinService = scrutinService;
        this.candidatService = candidatService;
        this.formationListeService = formationListeService;
        this.participationService = participationService;
    }

    public ElectionDto.CheckStatusRB checkStatus(
            Integer listeId,
            UtilisateurDto.UtilisateurReadRB admin,
            List<String> checkList
    ) {
        ListeDto.ListeRB liste = listeService.get(listeId, admin);
        ScrutinDto.ScrutinRB scrutin = scrutinService.get(liste.scrutinId(), admin);

        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> issues = new ArrayList<>();

        if (shouldRun(checkList, CheckCodes.LISTE_HAS_CANDIDATS)) {
            checkCandidatsPresence(admin, liste, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.LISTE_HAS_FORMATIONS)) {
            checkFormationsPresence(admin, liste, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.LISTE_HAS_PARTICIPATIONS)) {
            checkParticipationsPresence(admin, liste, scrutin, checks, issues);
        }

        if (shouldRun(checkList, CheckCodes.LISTE_CONFIGURATION_TYPE_VALID)) {
            checkTypeConfiguration(admin, liste, scrutin, checks, issues);
        }

        return new ElectionDto.CheckStatusRB(checks, issues);
    }

    private boolean shouldRun(List<String> checkList, String checkCode) {
        return checkList == null || checkList.isEmpty() || checkList.contains(checkCode);
    }

    private void checkCandidatsPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ListeDto.ListeRB liste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<CandidatDto.CandidatRB> candidats = candidatService.list(liste.id(), null, admin);

        boolean ok = !candidats.isEmpty();

        addCheck(
                checks,
                CheckCodes.LISTE_HAS_CANDIDATS,
                "Au moins un candidat est rattaché à la liste",
                ok,
                ok
                        ? "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" contient " + candidats.size() + " candidat(s)."
                        : "Aucun candidat n'est encore rattaché à la liste \"" + liste.nom()
                        + "\" du scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "NO_CANDIDAT_FOUND",
                    "Aucun candidat n'est encore rattaché à la liste \"" + liste.nom()
                    + "\" du scrutin \"" + scrutin.nom() + "\".",
                    "LISTE",
                    liste.id()
            );
        }
    }

    private void checkFormationsPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ListeDto.ListeRB liste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<FormationListeDto.FormationListeRB> formations = formationListeService.list(liste.id(), null, admin);

        boolean ok = !formations.isEmpty();

        addCheck(
                checks,
                CheckCodes.LISTE_HAS_FORMATIONS,
                "Au moins une formation est rattachée à la liste",
                ok,
                ok
                        ? "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" contient " + formations.size() + " formation(s)."
                        : "Aucune formation n'est encore rattachée à la liste \"" + liste.nom()
                        + "\" du scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.WARNING,
                    "NO_FORMATION_FOUND",
                    "Aucune formation n'est encore rattachée à la liste \"" + liste.nom()
                    + "\" du scrutin \"" + scrutin.nom() + "\".",
                    "LISTE",
                    liste.id()
            );
        }
    }

    private void checkParticipationsPresence(
            UtilisateurDto.UtilisateurReadRB admin,
            ListeDto.ListeRB liste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<ParticipationDto.ParticipationRB> participations = participationService.list(null, liste.id(), admin);

        boolean ok = !participations.isEmpty();

        addCheck(
                checks,
                CheckCodes.LISTE_HAS_PARTICIPATIONS,
                "Au moins une participation est rattachée à la liste",
                ok,
                ok
                        ? "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" contient " + participations.size() + " participation(s)."
                        : "Aucune participation n'est encore rattachée à la liste \"" + liste.nom()
                        + "\" du scrutin \"" + scrutin.nom() + "\"."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.WARNING,
                    "NO_PARTICIPATION_FOUND",
                    "Aucune participation n'est encore rattachée à la liste \"" + liste.nom()
                    + "\" du scrutin \"" + scrutin.nom() + "\".",
                    "LISTE",
                    liste.id()
            );
        }
    }

    private void checkTypeConfiguration(
            UtilisateurDto.UtilisateurReadRB admin,
            ListeDto.ListeRB liste,
            ScrutinDto.ScrutinRB scrutin,
            List<ElectionDto.CheckRB> checks,
            List<ElectionDto.IssueRB> issues
    ) {
        List<FormationListeDto.FormationListeRB> formations = formationListeService.list(liste.id(), null, admin);

        String type = liste.type();
        int formationCount = formations.size();

        boolean ok;
        String expectedRule;

        switch (type) {
            case "INDEPENDANTE" -> {
                ok = formationCount == 0;
                expectedRule = "aucune formation rattachée";
            }
            case "AFFILIEE" -> {
                ok = formationCount >= 1;
                expectedRule = "au moins une formation rattachée";
            }
            case "COMMUNE" -> {
                ok = formationCount >= 2;
                expectedRule = "au moins deux formations rattachées";
            }
            default -> {
                ok = false;
                expectedRule = "type de liste reconnu";
            }
        }

        addCheck(
                checks,
                CheckCodes.LISTE_CONFIGURATION_TYPE_VALID,
                "La configuration de la liste est cohérente avec son type",
                ok,
                ok
                        ? "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" est correctement configurée pour le type \"" + type + "\"."
                        : "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                        + "\" n'est pas correctement configurée pour le type \"" + type
                        + "\" : " + expectedRule + "."
        );

        if (!ok) {
            addIssue(
                    issues,
                    Labels.ERROR,
                    "INVALID_LISTE_TYPE_CONFIGURATION",
                    "La liste \"" + liste.nom() + "\" du scrutin \"" + scrutin.nom()
                    + "\" n'est pas correctement configurée pour le type \"" + type
                    + "\" : " + expectedRule + ".",
                    "LISTE",
                    liste.id()
            );
        }
    }
}
