package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.RegleElectoral;
import civix.core.model.entities.Tour;
import civix.election.application.dto.RegleElectoralDto;
import civix.election.application.mappers.RegleElectoralMapper;
import civix.election.infrastructure.repository.RegleElectoralRepository;
import civix.election.infrastructure.repository.TourRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegleElectoralService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final RegleElectoralRepository regleElectoralRepository;
    private final TourRepository tourRepository;
    private final RegleElectoralMapper regleElectoralMapper;

    public RegleElectoralService(
            OrganisationService organisationService,
            ElectionService electionService,
            RegleElectoralRepository regleElectoralRepository,
            TourRepository tourRepository,
            RegleElectoralMapper regleElectoralMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.regleElectoralRepository = regleElectoralRepository;
        this.tourRepository = tourRepository;
        this.regleElectoralMapper = regleElectoralMapper;
    }

    public RegleElectoralDto.RegleElectoralRB get(Integer regleElectoralId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        RegleElectoral regleElectoral = regleElectoralRepository.findById(regleElectoralId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : règle électorale inexistante.")
        );

        electionService.accessElection(
                regleElectoral.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return regleElectoralMapper.toDto(regleElectoral);
    }

    public List<RegleElectoralDto.RegleElectoralRB> list(Integer tourId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        electionService.accessElection(
                tour.getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return regleElectoralRepository.findByTourId(tour)
                .stream()
                .map(regleElectoralMapper::toDto)
                .toList();
    }

    @Transactional
    public RegleElectoralDto.RegleElectoralRB create(RegleElectoralDto.RegleElectoralCreatePB regleElectoralCreatePB,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(regleElectoralCreatePB.tourId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        electionService.ensureUpdatable(
                tour.getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        if (regleElectoralRepository.findByTourId(tour).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Une règle électorale existe déjà pour ce tour.");
        }

        validateBusinessValues(
                regleElectoralCreatePB.quorum(),
                regleElectoralCreatePB.majoriteAbsolue(),
                regleElectoralCreatePB.majoritePourcentage(),
                regleElectoralCreatePB.seuilAccesTourSuivant(),
                regleElectoralCreatePB.maxCandidatsTourSuivant(),
                regleElectoralCreatePB.seuilElimination()
        );

        RegleElectoral regleElectoral = regleElectoralMapper.toEntity(regleElectoralCreatePB);
        regleElectoral.setTourId(tour);

        regleElectoral = regleElectoralRepository.save(regleElectoral);

        return regleElectoralMapper.toDto(regleElectoral);
    }

    @Transactional
    public RegleElectoralDto.RegleElectoralRB update(RegleElectoralDto.RegleElectoralUpdatePB regleElectoralUpdatePB,
                                                     Integer regleElectoralId,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        RegleElectoral regleElectoral = regleElectoralRepository.findById(regleElectoralId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : règle électorale inexistante.")
        );

        electionService.ensureUpdatable(
                regleElectoral.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validateBusinessValues(
                regleElectoralUpdatePB.quorum(),
                regleElectoralUpdatePB.majoriteAbsolue(),
                regleElectoralUpdatePB.majoritePourcentage(),
                regleElectoralUpdatePB.seuilAccesTourSuivant(),
                regleElectoralUpdatePB.maxCandidatsTourSuivant(),
                regleElectoralUpdatePB.seuilElimination()
        );

        regleElectoral = regleElectoralMapper.toEntity(regleElectoralUpdatePB, regleElectoral);
        regleElectoral = regleElectoralRepository.save(regleElectoral);

        return regleElectoralMapper.toDto(regleElectoral);
    }

    @Transactional
    public void delete(Integer regleElectoralId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        RegleElectoral regleElectoral = regleElectoralRepository.findById(regleElectoralId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : règle électorale inexistante.")
        );

        electionService.ensureUpdatable(
                regleElectoral.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        regleElectoralRepository.delete(regleElectoral);
    }

    private void validateBusinessValues(
            BigDecimal quorum,
            Short majoriteAbsolue,
            BigDecimal majoritePourcentage,
            BigDecimal seuilAccesTourSuivant,
            Integer maxCandidatsTourSuivant,
            BigDecimal seuilElimination) {

        validatePercentage(quorum, "Le quorum");
        validatePercentage(majoritePourcentage, "Le pourcentage de majorité");
        validatePercentage(seuilAccesTourSuivant, "Le seuil d'accès au tour suivant");
        validatePercentage(seuilElimination, "Le seuil d'élimination");

        if (majoriteAbsolue != null && majoriteAbsolue != 0 && majoriteAbsolue != 1) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La majorité absolue doit valoir 0 ou 1.");
        }

        if (maxCandidatsTourSuivant != null && maxCandidatsTourSuivant <= 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le nombre maximal de candidats au tour suivant doit être strictement positif.");
        }
    }

    private void validatePercentage(BigDecimal value, String label) {
        if (value == null) {
            return;
        }

        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    label + " ne peut pas être négatif.");
        }

        if (value.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    label + " ne peut pas dépasser 100.");
        }
    }
}