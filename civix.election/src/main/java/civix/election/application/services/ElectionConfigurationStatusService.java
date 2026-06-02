package civix.election.application.services;

import civix.core.constantes.CheckCodes;
import civix.election.application.services.crud.UrneService;
import civix.election.application.services.crud.TourService;
import civix.election.application.services.crud.OrganisationService;
import civix.election.application.services.crud.RegleElectoralService;
import civix.election.application.services.crud.ListeService;
import civix.election.application.services.crud.ScrutinService;
import civix.election.application.services.crud.ElectionService;
import civix.election.application.services.crud.CandidatService;
import civix.election.application.services.crud.ElecteurService;
import civix.election.application.services.crud.CollegeService;
import civix.election.application.services.crud.BureauService;
import civix.core.constantes.Labels;
import civix.core.model.dto.UtilisateurDto;
import civix.election.application.dto.BureauDto;
import civix.election.application.dto.CollegeDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.ListeDto;
import civix.election.application.dto.PosteDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.services.check.BureauCheckService;
import civix.election.application.services.check.CollegeCheckService;
import civix.election.application.services.check.ElectionCheckService;
import civix.election.application.services.check.ListeCheckService;
import civix.election.application.services.check.PosteCheckService;
import civix.election.application.services.check.ScrutinCheckService;
import civix.election.application.services.crud.PosteService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service de lecture du statut de configuration d'une élection.
 *
 * <p>
 * Son objectif n'est pas de modifier l'élection, mais de produire une vue
 * consolidée de son niveau de préparation métier.
 * </p>
 *
 * <p>
 * Ce service permet de répondre à des questions comme :
 * </p>
 * <ul>
 * <li>L'élection possède-t-elle bien son socle minimal ?</li>
 * <li>Les collèges, bureaux, scrutins, tours, règles et urnes existent-ils
 * ?</li>
 * <li>Les données métier de complétion (électeurs, listes, candidats)
 * sont-elles présentes ?</li>
 * <li>L'élection peut-elle passer à l'état CONFIGURED ?</li>
 * </ul>
 *
 * <p>
 * Le service renvoie :
 * </p>
 * <ul>
 * <li>un résumé quantitatif des objets existants,</li>
 * <li>une liste de contrôles métier,</li>
 * <li>les anomalies bloquantes,</li>
 * <li>les avertissements,</li>
 * <li>un booléen final "configurable".</li>
 * </ul>
 *
 * <p>
 * Important : ce service est la base naturelle du futur endpoint de transition
 * {@code POST /api/elections/{id}/configure}. Le jour où l'on voudra faire
 * passer une élection à CONFIGURED, on réutilisera les mêmes règles de contrôle
 * que celles exposées ici.
 * </p>
 */
@Service
public class ElectionConfigurationStatusService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final CollegeService collegeService;
    private final BureauService bureauService;
    private final ScrutinService scrutinService;
    private final TourService tourService;
    private final RegleElectoralService regleElectoralService;
    private final UrneService urneService;
    private final ElecteurService electeurService;
    private final ListeService listeService;
    private final CandidatService candidatService;
    private final ElectionCheckService electionCheckService;
    private final CollegeCheckService collegeCheckService;
    private final ScrutinCheckService scrutinCheckService;
    private final BureauCheckService bureauCheckService;
    private final PosteCheckService posteCheckService;
    private final PosteService posteService;
    private final ListeCheckService listeCheckService;

    public ElectionConfigurationStatusService(OrganisationService organisationService, ElectionService electionService, CollegeService collegeService, BureauService bureauService, ScrutinService scrutinService, TourService tourService, RegleElectoralService regleElectoralService, UrneService urneService, ElecteurService electeurService, ListeService listeService, CandidatService candidatService, ElectionCheckService electionCheckService, CollegeCheckService collegeCheckService, ScrutinCheckService scrutinCheckService, BureauCheckService bureauCheckService, PosteCheckService posteCheckService, PosteService posteService, ListeCheckService listeCheckService) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.collegeService = collegeService;
        this.bureauService = bureauService;
        this.scrutinService = scrutinService;
        this.tourService = tourService;
        this.regleElectoralService = regleElectoralService;
        this.urneService = urneService;
        this.electeurService = electeurService;
        this.listeService = listeService;
        this.candidatService = candidatService;
        this.electionCheckService = electionCheckService;
        this.collegeCheckService = collegeCheckService;
        this.scrutinCheckService = scrutinCheckService;
        this.bureauCheckService = bureauCheckService;
        this.posteCheckService = posteCheckService;
        this.posteService = posteService;
        this.listeCheckService = listeCheckService;
    }

    public ElectionDto.ElectionConfigurationStatusRB getStatus(Integer electionId, UtilisateurDto.UtilisateurReadRB admin) {

        /*
         *
         * checks         -> vision détaillée et pédagogique de chaque contrôle
         * blockingIssues -> anomalies qui empêchent de considérer l'élection comme "configurable"
         * warnings       -> anomalies ou incohérences non forcément bloquantes, mais utiles à signaler
         */
        List<ElectionDto.CheckRB> checks = new ArrayList<>();
        List<ElectionDto.IssueRB> blockingIssues = new ArrayList<>();
        List<ElectionDto.IssueRB> warnings = new ArrayList<>();

        ElectionDto.ElectionRB election = electionService.get(electionId, admin);
        ElectionDto.CheckStatusRB electionCheckStatusRB = electionCheckService.checkStatus(electionId, admin);
        checks.addAll(electionCheckStatusRB.checks());
        blockingIssues.addAll(electionCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
        warnings.addAll(electionCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());

        List<CollegeDto.CollegeRB> colleges = collegeService.list(electionId, admin);
        for (CollegeDto.CollegeRB college : colleges) {
            ElectionDto.CheckStatusRB collegeCheckStatusRB = collegeCheckService.checkStatus(
                    college.id(),
                    admin, List.of(CheckCodes.COLLEGE_HAS_BUREAUX, CheckCodes.COLLEGE_HAS_SCRUTINS));
            checks.addAll(collegeCheckStatusRB.checks());
            blockingIssues.addAll(collegeCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
            warnings.addAll(collegeCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());

            List<ScrutinDto.ScrutinRB> scrutins = scrutinService.list(college.id(), admin);
            for (ScrutinDto.ScrutinRB scrutin : scrutins) {
                ElectionDto.CheckStatusRB scrutinCheckStatusRB = scrutinCheckService.checkStatus(scrutin.id(), admin, List.of(CheckCodes.SCRUTIN_HAS_POSTES, CheckCodes.SCRUTIN_HAS_TOURS, CheckCodes.SCRUTIN_HAS_LISTES));
                checks.addAll(scrutinCheckStatusRB.checks());
                blockingIssues.addAll(scrutinCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
                warnings.addAll(scrutinCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());

                List<PosteDto.PosteRB> postes = posteService.list(scrutin.id(), admin);
                for (PosteDto.PosteRB poste : postes) {
                    ElectionDto.CheckStatusRB posteCheckStatusRB = posteCheckService.checkStatus(poste.id(), admin, List.of(CheckCodes.POSTE_HAS_VALID_NOMBRE_PLACES, CheckCodes.POSTE_HAS_CANDIDATS));
                    checks.addAll(posteCheckStatusRB.checks());
                    blockingIssues.addAll(posteCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
                    warnings.addAll(posteCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());
                }

                List<ListeDto.ListeRB> listes = listeService.list(scrutin.id(), admin);
                for (ListeDto.ListeRB liste : listes) {
                    ElectionDto.CheckStatusRB listeCheckStatusRB = listeCheckService.checkStatus(liste.id(), admin, List.of(CheckCodes.LISTE_HAS_CANDIDATS, CheckCodes.LISTE_HAS_FORMATIONS, CheckCodes.LISTE_HAS_PARTICIPATIONS, CheckCodes.LISTE_CONFIGURATION_TYPE_VALID));
                    checks.addAll(listeCheckStatusRB.checks());
                    blockingIssues.addAll(listeCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
                    warnings.addAll(listeCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());
                }
            }

            List<BureauDto.BureauRB> bureaux = bureauService.list(college.id(), null, admin);
            for (BureauDto.BureauRB bureau : bureaux) {
                ElectionDto.CheckStatusRB bureauCheckStatusRB = bureauCheckService.checkStatus(bureau.id(), admin, List.of(CheckCodes.BUREAU_HAS_ELECTEURS, CheckCodes.BUREAU_HAS_REQUIRED_MEMBERS), new ArrayList());
                checks.addAll(bureauCheckStatusRB.checks());
                blockingIssues.addAll(bureauCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.ERROR)).toList());
                warnings.addAll(bureauCheckStatusRB.issues().stream().filter(i -> i.severity().equals(Labels.WARNING)).toList());
            }
        }
        return new ElectionDto.ElectionConfigurationStatusRB(
                election.id(),
                election.nom(),
                election.statut(),
                false,
                0,
                null,
                checks,
                blockingIssues,
                warnings
        );
    }

}
