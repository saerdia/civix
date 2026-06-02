package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Bureau;
import civix.core.model.entities.MembreBv;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import civix.election.application.dto.MembreBvDto;
import civix.election.application.mappers.MembreBvMapper;
import civix.election.infrastructure.repository.BureauRepository;
import civix.election.infrastructure.repository.MembreBvRepository;
import civix.election.infrastructure.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembreBvService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final MembreBvRepository membreBvRepository;
    private final BureauRepository bureauRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final MembreBvMapper membreBvMapper;

    public MembreBvService(
            OrganisationService organisationService,
            ElectionService electionService,
            MembreBvRepository membreBvRepository,
            BureauRepository bureauRepository,
            UtilisateurRepository utilisateurRepository,
            MembreBvMapper membreBvMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.membreBvRepository = membreBvRepository;
        this.bureauRepository = bureauRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.membreBvMapper = membreBvMapper;
    }

    public MembreBvDto.MembreBvRB get(Integer membreBvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBv membreBv = membreBvRepository.findByIdAndStatutNot(membreBvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau de vote inexistant.")
        );

        electionService.accessElection(membreBv.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        return membreBvMapper.toDto(membreBv);
    }

    public List<MembreBvDto.MembreBvRB> list(Integer bureauId, Integer utilisateurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (bureauId == null && utilisateurId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : bureauId ou utilisateurId.");
        }

        if (bureauId != null) {
            Bureau bureau = bureauRepository.findByIdAndStatutNot(bureauId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
            );

            electionService.accessElection(bureau.getCollegeId().getElectionId().getId(), organisation);

            return membreBvRepository.findByBureauIdAndStatutNot(bureau, Status.DELETED)
                    .stream()
                    .filter(m -> utilisateurId == null || m.getUtilisateurId().getId().equals(utilisateurId))
                    .map(membreBvMapper::toDto)
                    .toList();
        }

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        List<MembreBv> membres = membreBvRepository.findByUtilisateurIdAndStatutNot(utilisateur, Status.DELETED);

        if (!membres.isEmpty()) {
            boolean hasAccess = membres.stream().anyMatch(m ->
                    m.getBureauId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId())
            );

            if (!hasAccess) {
                throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED,
                        "Accès refusé à ces données.");
            }
        }

        return membres.stream()
                .filter(m -> m.getBureauId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId()))
                .map(membreBvMapper::toDto)
                .toList();
    }

    @Transactional
    public MembreBvDto.MembreBvRB create(MembreBvDto.MembreBvCreatePB membreBvCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Bureau bureau = bureauRepository.findByIdAndStatutNot(membreBvCreatePB.bureauId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.ensureUpdatable(bureau.getCollegeId().getElectionId().getId(), organisation);

        Utilisateur utilisateur = utilisateurRepository.findById(membreBvCreatePB.utilisateurId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        if (membreBvRepository.findByUtilisateurIdAndBureauIdAndRoleAndStatutNot(
                utilisateur,
                bureau,
                membreBvCreatePB.role(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur occupe déjà ce rôle dans ce bureau.");
        }

        MembreBv membreBv = membreBvMapper.toEntity(membreBvCreatePB);
        membreBv.setBureauId(bureau);
        membreBv.setUtilisateurId(utilisateur);
        membreBv.setStatut(Status.DRAFT);

        membreBv = membreBvRepository.save(membreBv);

        return membreBvMapper.toDto(membreBv);
    }

    @Transactional
    public MembreBvDto.MembreBvRB update(MembreBvDto.MembreBvUpdatePB membreBvUpdatePB, Integer membreBvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBv membreBv = membreBvRepository.findByIdAndStatutNot(membreBvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau de vote inexistant.")
        );

        electionService.ensureUpdatable(membreBv.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        if (membreBvRepository.findByUtilisateurIdAndBureauIdAndRoleAndIdNotAndStatutNot(
                membreBv.getUtilisateurId(),
                membreBv.getBureauId(),
                membreBvUpdatePB.role(),
                membreBv.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur occupe déjà ce rôle dans ce bureau.");
        }

        membreBv = membreBvMapper.toEntity(membreBvUpdatePB, membreBv);
        membreBv = membreBvRepository.save(membreBv);

        return membreBvMapper.toDto(membreBv);
    }

    @Transactional
    public void delete(Integer membreBvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBv membreBv = membreBvRepository.findByIdAndStatutNot(membreBvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau de vote inexistant.")
        );

        electionService.ensureUpdatable(membreBv.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        membreBv.setStatut(Status.DELETED);
        membreBvRepository.save(membreBv);
    }
}