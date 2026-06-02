package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Participation;
import civix.core.model.entities.Tour;
import civix.election.application.dto.ParticipationDto;
import civix.election.application.mappers.ParticipationMapper;
import civix.election.infrastructure.repository.ListeRepository;
import civix.election.infrastructure.repository.ParticipationRepository;
import civix.election.infrastructure.repository.TourRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipationService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ParticipationRepository participationRepository;
    private final TourRepository tourRepository;
    private final ListeRepository listeRepository;
    private final ParticipationMapper participationMapper;

    public ParticipationService(
            OrganisationService organisationService,
            ElectionService electionService,
            ParticipationRepository participationRepository,
            TourRepository tourRepository,
            ListeRepository listeRepository,
            ParticipationMapper participationMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.participationRepository = participationRepository;
        this.tourRepository = tourRepository;
        this.listeRepository = listeRepository;
        this.participationMapper = participationMapper;
    }

    public ParticipationDto.ParticipationRB get(Integer participationId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Participation participation = participationRepository.findById(participationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : participation inexistante.")
        );

        electionService.accessElection(
                participation.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return participationMapper.toDto(participation);
    }

    public List<ParticipationDto.ParticipationRB> list(Integer tourId, Integer listeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (tourId == null && listeId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : tourId ou listeId.");
        }

        if (tourId != null) {
            Tour tour = tourRepository.findByIdAndStatutNot(tourId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
            );

            electionService.accessElection(tour.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

            return participationRepository.findByTourId(tour)
                    .stream()
                    .filter(p -> listeId == null || p.getListeId().getId().equals(listeId))
                    .map(participationMapper::toDto)
                    .toList();
        }

        Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.accessElection(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return participationRepository.findByListeId(liste)
                .stream()
                .map(participationMapper::toDto)
                .toList();
    }

    @Transactional
    public ParticipationDto.ParticipationRB create(ParticipationDto.ParticipationCreatePB participationCreatePB,
                                                   UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Tour tour = tourRepository.findByIdAndStatutNot(participationCreatePB.tourId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : tour inexistant.")
        );

        Liste liste = listeRepository.findById(participationCreatePB.listeId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.ensureUpdatable(tour.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateSameScrutin(tour, liste);

        if (participationRepository.findByTourIdAndListeId(tour, liste).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cette liste participe déjà à ce tour.");
        }

        Participation participation = participationMapper.toEntity(participationCreatePB);
        participation.setTourId(tour);
        participation.setListeId(liste);

        participation = participationRepository.save(participation);

        return participationMapper.toDto(participation);
    }

    @Transactional
    public void delete(Integer participationId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Participation participation = participationRepository.findById(participationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : participation inexistante.")
        );

        electionService.ensureUpdatable(
                participation.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        participationRepository.delete(participation);
    }

    private void validateSameScrutin(Tour tour, Liste liste) {
        if (!tour.getScrutinId().getId().equals(liste.getScrutinId().getId())) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Incohérence de rattachement : la liste et le tour doivent appartenir au même scrutin.");
        }
    }
}