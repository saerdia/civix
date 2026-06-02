package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Urne;
import civix.election.application.dto.DeplouillementDto;
import civix.election.application.mappers.DeplouillementMapper;
import civix.election.infrastructure.repository.DeplouillementRepository;
import civix.election.infrastructure.repository.UrneRepository;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeplouillementService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final DeplouillementRepository deplouillementRepository;
    private final UrneRepository urneRepository;
    private final DeplouillementMapper deplouillementMapper;

    public DeplouillementService(
            OrganisationService organisationService,
            ElectionService electionService,
            DeplouillementRepository deplouillementRepository,
            UrneRepository urneRepository,
            DeplouillementMapper deplouillementMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.deplouillementRepository = deplouillementRepository;
        this.urneRepository = urneRepository;
        this.deplouillementMapper = deplouillementMapper;
    }

    public DeplouillementDto.DeplouillementRB get(Integer deplouillementId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Deplouillement deplouillement = deplouillementRepository.findByIdAndStatutNot(deplouillementId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
        );

        electionService.accessElection(
                deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return deplouillementMapper.toDto(deplouillement);
    }

    public List<DeplouillementDto.DeplouillementRB> list(Integer urneId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(urneId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.accessElection(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return deplouillementRepository.findByUrneIdAndStatutNot(urne, Status.DELETED)
                .stream()
                .map(deplouillementMapper::toDto)
                .toList();
    }

    @Transactional
    public DeplouillementDto.DeplouillementRB create(DeplouillementDto.DeplouillementCreatePB deplouillementCreatePB,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(deplouillementCreatePB.urneId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.ensureUpdatable(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validateDates(deplouillementCreatePB.startedAt(), deplouillementCreatePB.finishedAt());
        validateVersionOnCreate(urne, deplouillementCreatePB.version());
        validateStatut("DRAFT");

        Deplouillement deplouillement = deplouillementMapper.toEntity(deplouillementCreatePB);
        deplouillement.setUrneId(urne);
        deplouillement.setStatut(Status.DRAFT);

        deplouillement = deplouillementRepository.save(deplouillement);

        return deplouillementMapper.toDto(deplouillement);
    }

    @Transactional
    public DeplouillementDto.DeplouillementRB update(DeplouillementDto.DeplouillementUpdatePB deplouillementUpdatePB,
                                                     Integer deplouillementId,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Deplouillement deplouillement = deplouillementRepository.findByIdAndStatutNot(deplouillementId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
        );

        electionService.ensureUpdatable(
                deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validateDates(deplouillementUpdatePB.startedAt(), deplouillementUpdatePB.finishedAt());
        validateVersionOnUpdate(deplouillement.getUrneId(), deplouillementUpdatePB.version(), deplouillement.getId());
        validateStatut(deplouillementUpdatePB.statut());

        deplouillement = deplouillementMapper.toEntity(deplouillementUpdatePB, deplouillement);
        deplouillement = deplouillementRepository.save(deplouillement);

        return deplouillementMapper.toDto(deplouillement);
    }

    @Transactional
    public void delete(Integer deplouillementId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Deplouillement deplouillement = deplouillementRepository.findByIdAndStatutNot(deplouillementId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
        );

        electionService.ensureUpdatable(
                deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        deplouillement.setStatut(Status.DELETED);
        deplouillementRepository.save(deplouillement);
    }

    private void validateDates(Date startedAt, Date finishedAt) {
        if (startedAt == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de début du dépouillement est obligatoire.");
        }

        if (finishedAt != null && finishedAt.before(startedAt)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La date de fin du dépouillement doit être postérieure ou égale à la date de début.");
        }
    }

    private void validateVersionOnCreate(Urne urne, Integer version) {
        if (deplouillementRepository.findByUrneIdAndVersionAndStatutNot(urne, version, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cette version de dépouillement existe déjà pour cette urne.");
        }
    }

    private void validateVersionOnUpdate(Urne urne, Integer version, Integer deplouillementId) {
        if (deplouillementRepository.findByUrneIdAndVersionAndIdNotAndStatutNot(
                urne, version, deplouillementId, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cette version de dépouillement existe déjà pour cette urne.");
        }
    }

    private void validateStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le statut du dépouillement est obligatoire.");
        }

        if (!"DRAFT".equals(statut)
                && !"IN_PROGRESS".equals(statut)
                && !"COMPLETED".equals(statut)
                && !"VALIDATED".equals(statut)
                && !"CONTESTED".equals(statut)
                && !"SUPERSEDED".equals(statut)
                && !"DELETED".equals(statut)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le statut du dépouillement est invalide.");
        }
    }
}