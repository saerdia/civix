package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Election;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.TypeElection;
import civix.election.application.dto.ElectionDto;
import civix.election.application.mappers.ElectionMapper;
import civix.election.infrastructure.repository.ElectionRepository;
import civix.election.infrastructure.repository.TypeElectionRepository;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElectionService {

    private final OrganisationService organisationService;
    private final ElectionRepository electionRepository;
    private final TypeElectionRepository typeElectionRepository;
    private final ElectionMapper electionMapper;

    public ElectionService(
            OrganisationService organisationService,
            ElectionRepository electionRepository,
            TypeElectionRepository typeElectionRepository,
            ElectionMapper electionMapper) {
        this.organisationService = organisationService;
        this.electionRepository = electionRepository;
        this.typeElectionRepository = typeElectionRepository;
        this.electionMapper = electionMapper;
    }

    public ElectionDto.ElectionRB get(Integer electionId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        accessElection(election.getId(), organisation);

        return electionMapper.toDto(election);
    }

    public List<ElectionDto.ElectionRB> list(UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        return electionRepository.findByOrganisationIdAndStatutNot(organisation, Status.DELETED)
                .stream()
                .map(electionMapper::toDto)
                .toList();
    }

    @Transactional
    public ElectionDto.ElectionRB create(ElectionDto.ElectionCreatePB electionCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (!organisation.getId().equals(electionCreatePB.organisationId())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED,
                    "Vous ne pouvez créer une élection que pour votre propre organisation.");
        }

        TypeElection typeElection = typeElectionRepository.findById(electionCreatePB.typeElectionId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : type d'élection inexistant.")
        );

        validateDates(electionCreatePB.dateDebut(), electionCreatePB.dateFin());

        if (electionRepository.findByNomAndOrganisationIdAndStatutNot(
                electionCreatePB.nom(), organisation, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom d'élection est déjà utilisé pour cette organisation.");
        }

        Election election = electionMapper.toEntity(electionCreatePB);
        election.setOrganisationId(organisation);
        election.setTypeElectionId(typeElection);
        election.setStatut(Status.DRAFT);

        election = electionRepository.save(election);

        return electionMapper.toDto(election);
    }

    @Transactional
    public ElectionDto.ElectionRB update(ElectionDto.ElectionUpdatePB electionUpdatePB, Integer electionId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        ensureUpdatable(election.getId(), organisation);
        validateDates(electionUpdatePB.dateDebut(), electionUpdatePB.dateFin());

        if (electionRepository.findByNomAndOrganisationIdAndIdNotAndStatutNot(
                electionUpdatePB.nom(), election.getOrganisationId(), election.getId(), Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom d'élection est déjà utilisé pour cette organisation.");
        }

        election = electionMapper.toEntity(electionUpdatePB, election);
        election = electionRepository.save(election);

        return electionMapper.toDto(election);
    }

    @Transactional
    public void delete(Integer electionId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        ensureUpdatable(election.getId(), organisation);

        election.setStatut(Status.DELETED);
        electionRepository.save(election);
    }

    public Election accessElection(Integer electionId, Organisation organisation) {
        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        if (!election.getOrganisationId().getId().equals(organisation.getId())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED,
                    "Accès refusé à cette élection.");
        }

        return election;
    }

    public Election ensureUpdatable(Integer electionId, Organisation organisation) {
        Election election = accessElection(electionId, organisation);

        if (!Status.DRAFT.equals(election.getStatut())) {
            throw new BusinessException(409, ErrorCodes.INVALID_REQUEST,
                    "Cette élection n'est plus modifiable dans son état actuel.");
        }

        return election;
    }

    private void validateDates(Date dateDebut, Date dateFin) {
        if (!dateDebut.before(dateFin)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de début de l'élection doit être strictement antérieure à la date de fin.");
        }
    }
}