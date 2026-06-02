package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Electeur;
import civix.core.model.entities.Emargement;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Tour;
import civix.election.application.dto.EmargementDto;
import civix.election.application.mappers.EmargementMapper;
import civix.election.infrastructure.repository.ElecteurRepository;
import civix.election.infrastructure.repository.EmargementRepository;
import civix.election.infrastructure.repository.TourRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmargementService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final EmargementRepository emargementRepository;
    private final ElecteurRepository electeurRepository;
    private final TourRepository tourRepository;
    private final EmargementMapper emargementMapper;

    public EmargementService(
            OrganisationService organisationService,
            ElectionService electionService,
            EmargementRepository emargementRepository,
            ElecteurRepository electeurRepository,
            TourRepository tourRepository,
            EmargementMapper emargementMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.emargementRepository = emargementRepository;
        this.electeurRepository = electeurRepository;
        this.tourRepository = tourRepository;
        this.emargementMapper = emargementMapper;
    }

    public EmargementDto.EmargementRB get(Integer emargementId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Emargement emargement = emargementRepository.findById(emargementId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : émargement inexistant.")
        );

        electionService.accessElection(
                emargement.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return emargementMapper.toDto(emargement);
    }

    public List<EmargementDto.EmargementRB> list(Integer tourId, Integer electeurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (tourId == null && electeurId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : tourId ou electeurId.");
        }

        if (tourId != null) {
            Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
            );

            electionService.accessElection(
                    tour.getScrutinId().getCollegeId().getElectionId().getId(),
                    organisation
            );

            return emargementRepository.findByTourId(tour)
                    .stream()
                    .filter(e -> electeurId == null || e.getElecteurId().getId().equals(electeurId))
                    .map(emargementMapper::toDto)
                    .toList();
        }

        Electeur electeur = electeurRepository.findByIdAndStatutNot(electeurId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : électeur inexistant.")
        );

        electionService.accessElection(
                electeur.getBureauId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return emargementRepository.findByElecteurId(electeur)
                .stream()
                .map(emargementMapper::toDto)
                .toList();
    }

//    @Transactional
//    public EmargementDto.EmargementRB create(EmargementDto.EmargementCreatePB emargementCreatePB,
//                                             UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        Electeur electeur = electeurRepository.findByIdAndStatutNot(emargementCreatePB.electeurId(), Status.DELETED).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : électeur inexistant.")
//        );
//
//        Tour tour = tourRepository.findByIdAndStatutNot(emargementCreatePB.tourId(), Status.DELETED).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                tour.getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        validateSameScrutin(electeur, tour);
//
//        if (emargementRepository.findByElecteurIdAndTourId(electeur, tour).isPresent()) {
//            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
//                    "Cet électeur a déjà émargé pour ce tour.");
//        }
//
//        Emargement emargement = emargementMapper.toEntity(emargementCreatePB);
//        emargement.setElecteurId(electeur);
//        emargement.setTourId(tour);
//
//        emargement = emargementRepository.save(emargement);
//
//        return emargementMapper.toDto(emargement);
//    }
//
//    @Transactional
//    public void delete(Integer emargementId, UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        Emargement emargement = emargementRepository.findById(emargementId).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : émargement inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                emargement.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        emargementRepository.delete(emargement);
//    }
//
//    private void validateSameScrutin(Electeur electeur, Tour tour) {
//        Integer collegeElecteurId = electeur.getBureauId().getCollegeId().getId();
//        Integer collegeTourId = tour.getScrutinId().getCollegeId().getId();
//
//        if (!collegeElecteurId.equals(collegeTourId)) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Incohérence de rattachement : l'électeur et le tour doivent appartenir au même collège électoral.");
//        }
//    }
}