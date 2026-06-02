package civix.election.application.services;

import civix.election.application.services.crud.UrneService;
import civix.election.application.services.crud.TourService;
import civix.election.application.services.crud.OrganisationService;
import civix.election.application.services.crud.RegleElectoralService;
import civix.election.application.services.crud.ScrutinService;
import civix.election.application.services.crud.ElectionService;
import civix.election.application.services.crud.CollegeService;
import civix.election.application.services.crud.BureauService;
import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Labels;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.TypeElection;
import civix.election.application.dto.BureauDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.dto.RegleElectoralDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.dto.TourDto;
import civix.election.application.dto.UrneDto;
import civix.election.infrastructure.repository.TypeElectionRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElectionDeleguesPersonnelSnInitializationService {



    private final OrganisationService organisationService;
    private final TypeElectionRepository typeElectionRepository;
    private final ElectionService electionService;
    private final CollegeService collegeService;
    private final BureauService bureauService;
    private final ScrutinService scrutinService;
    private final TourService tourService;
    private final RegleElectoralService regleElectoralService;
    private final UrneService urneService;

    public ElectionDeleguesPersonnelSnInitializationService(
            OrganisationService organisationService,
            TypeElectionRepository typeElectionRepository,
            ElectionService electionService,
            CollegeService collegeService,
            BureauService bureauService,
            ScrutinService scrutinService,
            TourService tourService,
            RegleElectoralService regleElectoralService,
            UrneService urneService
    ) {
        this.organisationService = organisationService;
        this.typeElectionRepository = typeElectionRepository;
        this.electionService = electionService;
        this.collegeService = collegeService;
        this.bureauService = bureauService;
        this.scrutinService = scrutinService;
        this.tourService = tourService;
        this.regleElectoralService = regleElectoralService;
        this.urneService = urneService;
    }

    @Transactional
    public ElectionDto.DeleguesPersonnelSnInitializeRB initialize(
            @Valid ElectionDto.DeleguesPersonnelSnInitializePB payload,
            UtilisateurDto.UtilisateurReadRB admin
    ) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        TypeElection typeElection = typeElectionRepository.findByCode(Labels.TYPE_ELECTION_CODE)
                .orElseThrow(() -> new BusinessException(
                404,
                ErrorCodes.NO_DATA_FOUND,
                "Le type d'élection '" + Labels.TYPE_ELECTION_CODE + "' est introuvable."
        ));

        List<String> collegeNames = normalizeAndValidateCollegeNames(payload.nomsColleges());

        ElectionDto.ElectionCreatePB electionCreatePB = new ElectionDto.ElectionCreatePB(
                organisation.getId(),
                typeElection.getId(),
                payload.nom().trim(),
                payload.description() != null ? payload.description().trim() : null,
                payload.dateDebut(),
                payload.dateFin()
        );

        ElectionDto.ElectionRB election = electionService.create(electionCreatePB, admin);

        List<Integer> collegeIds = new ArrayList<>();
        List<Integer> scrutinIds = new ArrayList<>();

        for (String collegeName : collegeNames) {
            var college = collegeService.create(
                    new civix.election.application.dto.CollegeDto.CollegeCreatePB(
                            election.id(),
                            collegeName,
                            null
                    ),
                    admin
            );
            collegeIds.add(college.id());

            BureauDto.BureauRB bureauUnique = bureauService.create(
                    new BureauDto.BureauCreatePB(
                            college.id(),
                            null,
                            Labels.BUREAU_UNIQUE + " - " + collegeName
                    ),
                    admin
            );

            ScrutinDto.ScrutinRB scrutinTitulaires = scrutinService.create(
                    new ScrutinDto.ScrutinCreatePB(
                            college.id(),
                            Labels.SCRUTIN_TITULAIRES,
                            "Scrutin des titulaires"
                    ),
                    admin
            );
            scrutinIds.add(scrutinTitulaires.id());

            TourDto.TourRB tour1Titulaires = tourService.create(
                    new TourDto.TourCreatePB(
                            scrutinTitulaires.id(),
                            1,
                            payload.dateDebut(),
                            payload.dateFin()
                    ),
                    admin
            );

            urneService.create(
                    new UrneDto.UrneCreatePB(
                            tour1Titulaires.id(),
                            bureauUnique.id(),
                            buildUrneCode(tour1Titulaires.id(), bureauUnique.id())
                    ),
                    admin
            );

            createDefaultRegleTour1(tour1Titulaires.id(), admin);

            ScrutinDto.ScrutinRB scrutinSuppleants = scrutinService.create(
                    new ScrutinDto.ScrutinCreatePB(
                            college.id(),
                            Labels.SCRUTIN_SUPPLEANTS,
                            "Scrutin des suppléants"
                    ),
                    admin
            );
            scrutinIds.add(scrutinSuppleants.id());

            TourDto.TourRB tour1Suppleants = tourService.create(
                    new TourDto.TourCreatePB(
                            scrutinSuppleants.id(),
                            1,
                            payload.dateDebut(),
                            payload.dateFin()
                    ),
                    admin
            );

            urneService.create(
                    new UrneDto.UrneCreatePB(
                            tour1Suppleants.id(),
                            bureauUnique.id(),
                            buildUrneCode(tour1Suppleants.id(), bureauUnique.id())
                    ),
                    admin
            );

            createDefaultRegleTour1(tour1Suppleants.id(), admin);
        }

        return new ElectionDto.DeleguesPersonnelSnInitializeRB(
                election.id(),
                election.statut(),
                collegeIds,
                scrutinIds
        );
    }

    private List<String> normalizeAndValidateCollegeNames(List<String> nomsColleges) {
        if (nomsColleges == null || nomsColleges.isEmpty()) {
            throw new BusinessException(
                    400,
                    ErrorCodes.VALIDATION_FAILED,
                    "Au moins un collège est obligatoire."
            );
        }

        List<String> normalized = nomsColleges.stream()
                .map(this::normalizeCollegeName)
                .toList();

        Set<String> uniqueNormalizedKeys = new LinkedHashSet<>();
        for (String name : normalized) {
            String key = normalizeKey(name);
            if (!uniqueNormalizedKeys.add(key)) {
                throw new BusinessException(
                        400,
                        ErrorCodes.VALIDATION_FAILED,
                        "Les noms des collèges doivent être uniques."
                );
            }
        }

        return normalized;
    }

    private String normalizeCollegeName(String value) {
        if (value == null) {
            throw new BusinessException(
                    400,
                    ErrorCodes.VALIDATION_FAILED,
                    "Le nom du collège est obligatoire."
            );
        }

        String trimmed = value.trim().replaceAll("\\s+", " ");
        if (trimmed.isBlank()) {
            throw new BusinessException(
                    400,
                    ErrorCodes.VALIDATION_FAILED,
                    "Le nom du collège est obligatoire."
            );
        }

        return trimmed;
    }

    private String normalizeKey(String value) {
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private String buildUrneCode(Integer tourId, Integer bureauId) {
        return "URNE-" + tourId + "-" + bureauId + "-"
                + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
    }

    private RegleElectoralDto.RegleElectoralRB createDefaultRegleTour1(
            int tourId,
            UtilisateurDto.UtilisateurReadRB admin
    ) {
        RegleElectoralDto.RegleElectoralCreatePB regleElectoralCreatePB
                = new RegleElectoralDto.RegleElectoralCreatePB(
                        tourId,
                        new BigDecimal("50.00"),
                        Short.valueOf("1"),
                        new BigDecimal("50.00"),
                        new BigDecimal("10.00"),
                        null,
                        "PROPORTIONNEL",
                        new BigDecimal("5.00")
                );

        return regleElectoralService.create(regleElectoralCreatePB, admin);
    }
}
