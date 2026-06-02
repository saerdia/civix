package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.MembreBcv;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import civix.election.application.dto.MembreBcvDto;
import civix.election.application.mappers.MembreBcvMapper;
import civix.election.infrastructure.repository.BureauCentralRepository;
import civix.election.infrastructure.repository.MembreBcvRepository;
import civix.election.infrastructure.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembreBcvService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final MembreBcvRepository membreBcvRepository;
    private final BureauCentralRepository bureauCentralRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final MembreBcvMapper membreBcvMapper;

    public MembreBcvService(
            OrganisationService organisationService,
            ElectionService electionService,
            MembreBcvRepository membreBcvRepository,
            BureauCentralRepository bureauCentralRepository,
            UtilisateurRepository utilisateurRepository,
            MembreBcvMapper membreBcvMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.membreBcvRepository = membreBcvRepository;
        this.bureauCentralRepository = bureauCentralRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.membreBcvMapper = membreBcvMapper;
    }

    public MembreBcvDto.MembreBcvRB get(Integer membreBcvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBcv membreBcv = membreBcvRepository.findByIdAndStatutNot(membreBcvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau central inexistant.")
        );

        electionService.accessElection(membreBcv.getBureauCentralId().getCollegeId().getElectionId().getId(), organisation);

        return membreBcvMapper.toDto(membreBcv);
    }

    public List<MembreBcvDto.MembreBcvRB> list(Integer bureauCentralId, Integer utilisateurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (bureauCentralId == null && utilisateurId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : bureauCentralId ou utilisateurId.");
        }

        if (bureauCentralId != null) {
            BureauCentral bureauCentral = bureauCentralRepository.findByIdAndStatutNot(bureauCentralId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
            );

            electionService.accessElection(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

            return membreBcvRepository.findByBureauCentralIdAndStatutNot(bureauCentral, Status.DELETED)
                    .stream()
                    .filter(m -> utilisateurId == null || m.getUtilisateurId().getId().equals(utilisateurId))
                    .map(membreBcvMapper::toDto)
                    .toList();
        }

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        List<MembreBcv> membres = membreBcvRepository.findByUtilisateurIdAndStatutNot(utilisateur, Status.DELETED);

        if (!membres.isEmpty()) {
            boolean hasAccess = membres.stream().anyMatch(m ->
                    m.getBureauCentralId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId())
            );

            if (!hasAccess) {
                throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED,
                        "Accès refusé à ces données.");
            }
        }

        return membres.stream()
                .filter(m -> m.getBureauCentralId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId()))
                .map(membreBcvMapper::toDto)
                .toList();
    }

    @Transactional
    public MembreBcvDto.MembreBcvRB create(MembreBcvDto.MembreBcvCreatePB membreBcvCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        BureauCentral bureauCentral = bureauCentralRepository.findByIdAndStatutNot(membreBcvCreatePB.bureauCentralId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
        );

        electionService.ensureUpdatable(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

        Utilisateur utilisateur = utilisateurRepository.findById(membreBcvCreatePB.utilisateurId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        if (membreBcvRepository.findByUtilisateurIdAndBureauCentralIdAndRoleAndStatutNot(
                utilisateur,
                bureauCentral,
                membreBcvCreatePB.role(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur occupe déjà ce rôle dans ce bureau central.");
        }

        MembreBcv membreBcv = membreBcvMapper.toEntity(membreBcvCreatePB);
        membreBcv.setBureauCentralId(bureauCentral);
        membreBcv.setUtilisateurId(utilisateur);
        membreBcv.setStatut(Status.DRAFT);

        membreBcv = membreBcvRepository.save(membreBcv);

        return membreBcvMapper.toDto(membreBcv);
    }

    @Transactional
    public MembreBcvDto.MembreBcvRB update(MembreBcvDto.MembreBcvUpdatePB membreBcvUpdatePB, Integer membreBcvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBcv membreBcv = membreBcvRepository.findByIdAndStatutNot(membreBcvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau central inexistant.")
        );

        electionService.ensureUpdatable(membreBcv.getBureauCentralId().getCollegeId().getElectionId().getId(), organisation);

        if (membreBcvRepository.findByUtilisateurIdAndBureauCentralIdAndRoleAndIdNotAndStatutNot(
                membreBcv.getUtilisateurId(),
                membreBcv.getBureauCentralId(),
                membreBcvUpdatePB.role(),
                membreBcv.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur occupe déjà ce rôle dans ce bureau central.");
        }

        membreBcv = membreBcvMapper.toEntity(membreBcvUpdatePB, membreBcv);
        membreBcv = membreBcvRepository.save(membreBcv);

        return membreBcvMapper.toDto(membreBcv);
    }

    @Transactional
    public void delete(Integer membreBcvId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        MembreBcv membreBcv = membreBcvRepository.findByIdAndStatutNot(membreBcvId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : membre du bureau central inexistant.")
        );

        electionService.ensureUpdatable(membreBcv.getBureauCentralId().getCollegeId().getElectionId().getId(), organisation);

        membreBcv.setStatut(Status.DELETED);
        membreBcvRepository.save(membreBcv);
    }
}