package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Bureau;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Tour;
import civix.core.model.entities.Urne;
import civix.election.application.dto.UrneDto;
import civix.election.application.mappers.UrneMapper;
import civix.election.infrastructure.repository.BureauRepository;
import civix.election.infrastructure.repository.TourRepository;
import civix.election.infrastructure.repository.UrneRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrneService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final UrneRepository urneRepository;
    private final TourRepository tourRepository;
    private final BureauRepository bureauRepository;
    private final UrneMapper urneMapper;

    public UrneService(
            OrganisationService organisationService,
            ElectionService electionService,
            UrneRepository urneRepository,
            TourRepository tourRepository,
            BureauRepository bureauRepository,
            UrneMapper urneMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.urneRepository = urneRepository;
        this.tourRepository = tourRepository;
        this.bureauRepository = bureauRepository;
        this.urneMapper = urneMapper;
    }

    public UrneDto.UrneRB get(Integer urneId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(urneId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.accessElection(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return urneMapper.toDto(urne);
    }

    public List<UrneDto.UrneRB> list(Integer tourId, Integer bureauId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (tourId == null && bureauId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : tourId ou bureauId.");
        }

        if (tourId != null) {
            Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
            );

            electionService.accessElection(
                    tour.getScrutinId().getCollegeId().getElectionId().getId(),
                    organisation
            );

            return urneRepository.findByTourIdAndStatutNot(tour, Status.DELETED)
                    .stream()
                    .filter(u -> bureauId == null || u.getBureauId().getId().equals(bureauId))
                    .map(urneMapper::toDto)
                    .toList();
        }

        Bureau bureau = bureauRepository.findByIdAndStatutNot(bureauId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.accessElection(
                bureau.getCollegeId().getElectionId().getId(),
                organisation
        );

        return urneRepository.findByBureauIdAndStatutNot(bureau, Status.DELETED)
                .stream()
                .map(urneMapper::toDto)
                .toList();
    }

    @Transactional
    public UrneDto.UrneRB create(UrneDto.UrneCreatePB urneCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(urneCreatePB.tourId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        Bureau bureau = bureauRepository.findByIdAndStatutNot(urneCreatePB.bureauId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.ensureUpdatable(
                tour.getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validateSameCollege(bureau, tour);

        if (urneRepository.findByTourIdAndBureauIdAndStatutNot(tour, bureau, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Une urne existe déjà pour ce bureau et ce tour.");
        }

        if (urneRepository.findByCodeAndStatutNot(urneCreatePB.code(), Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce code d'urne est déjà utilisé.");
        }

        Urne urne = urneMapper.toEntity(urneCreatePB);
        urne.setTourId(tour);
        urne.setBureauId(bureau);
        urne.setStatut(Status.DRAFT);

        urne = urneRepository.save(urne);

        return urneMapper.toDto(urne);
    }

    @Transactional
    public UrneDto.UrneRB update(UrneDto.UrneUpdatePB urneUpdatePB, Integer urneId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(urneId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.ensureUpdatable(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        if (urneRepository.findByCodeAndIdNotAndStatutNot(urneUpdatePB.code(), urne.getId(), Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce code d'urne est déjà utilisé.");
        }

        urne = urneMapper.toEntity(urneUpdatePB, urne);
        urne = urneRepository.save(urne);

        return urneMapper.toDto(urne);
    }

    @Transactional
    public void delete(Integer urneId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(urneId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.ensureUpdatable(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        urne.setStatut(Status.DELETED);
        urneRepository.save(urne);
    }

    private void validateSameCollege(Bureau bureau, Tour tour) {
        Integer collegeBureauId = bureau.getCollegeId().getId();
        Integer collegeTourId = tour.getScrutinId().getCollegeId().getId();

        if (!collegeBureauId.equals(collegeTourId)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Incohérence de rattachement : le bureau et le tour doivent appartenir au même collège électoral.");
        }
    }
}