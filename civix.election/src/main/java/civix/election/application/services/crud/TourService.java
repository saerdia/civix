package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Scrutin;
import civix.core.model.entities.Tour;
import civix.election.application.dto.TourDto;
import civix.election.application.mappers.TourMapper;
import civix.election.infrastructure.repository.ScrutinRepository;
import civix.election.infrastructure.repository.TourRepository;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TourService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ScrutinRepository scrutinRepository;
    private final TourRepository tourRepository;
    private final TourMapper tourMapper;

    public TourService(
            OrganisationService organisationService,
            ElectionService electionService,
            ScrutinRepository scrutinRepository,
            TourRepository tourRepository,
            TourMapper tourMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.scrutinRepository = scrutinRepository;
        this.tourRepository = tourRepository;
        this.tourMapper = tourMapper;
    }

    public TourDto.TourRB get(Integer tourId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        electionService.accessElection(tour.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return tourMapper.toDto(tour);
    }

    public List<TourDto.TourRB> list(Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.accessElection(scrutin.getCollegeId().getElectionId().getId(), organisation);

        return tourRepository.findByScrutinIdAndStatutNot(scrutin, Status.DELETED)
                .stream()
                .map(tourMapper::toDto)
                .toList();
    }

    @Transactional
    public TourDto.TourRB create(TourDto.TourCreatePB tourCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(tourCreatePB.scrutinId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.ensureUpdatable(scrutin.getCollegeId().getElectionId().getId(), organisation);

        validateNumeroUniquenessOnCreate(tourCreatePB.numero(), scrutin);
        validateDates(tourCreatePB.dateDebut(), tourCreatePB.dateFin(), scrutin);

        Tour tour = tourMapper.toEntity(tourCreatePB);
        tour.setScrutinId(scrutin);
        tour.setStatut(Status.DRAFT);

        tour = tourRepository.save(tour);

        return tourMapper.toDto(tour);
    }

    @Transactional
    public TourDto.TourRB update(TourDto.TourUpdatePB tourUpdatePB, Integer tourId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        electionService.ensureUpdatable(tour.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateNumeroUniquenessOnUpdate(tourUpdatePB.numero(), tour.getScrutinId(), tour.getId());
        validateDates(tourUpdatePB.dateDebut(), tourUpdatePB.dateFin(), tour.getScrutinId());

        tour = tourMapper.toEntity(tourUpdatePB, tour);
        tour = tourRepository.save(tour);

        return tourMapper.toDto(tour);
    }

    @Transactional
    public void delete(Integer tourId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        electionService.ensureUpdatable(tour.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        tour.setStatut(Status.DELETED);
        tourRepository.save(tour);
    }

    private void validateNumeroUniquenessOnCreate(Integer numero, Scrutin scrutin) {
        if (tourRepository.findByNumeroAndScrutinIdAndStatutNot(numero, scrutin, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce numéro de tour est déjà utilisé pour ce scrutin.");
        }
    }

    private void validateNumeroUniquenessOnUpdate(Integer numero, Scrutin scrutin, Integer tourId) {
        if (tourRepository.findByNumeroAndScrutinIdAndIdNotAndStatutNot(numero, scrutin, tourId, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce numéro de tour est déjà utilisé pour ce scrutin.");
        }
    }

    private void validateDates(Date dateDebut, Date dateFin, Scrutin scrutin) {
        if (!dateDebut.before(dateFin)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de début du tour doit être strictement antérieure à la date de fin.");
        }

        Date electionDateDebut = scrutin.getCollegeId().getElectionId().getDateDebut();
        Date electionDateFin = scrutin.getCollegeId().getElectionId().getDateFin();

        if (dateDebut.before(electionDateDebut) || dateDebut.after(electionDateFin)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de début du tour doit être comprise dans la période de l'élection.");
        }

        if (dateFin.before(electionDateDebut) || dateFin.after(electionDateFin)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de fin du tour doit être comprise dans la période de l'élection.");
        }
    }
}