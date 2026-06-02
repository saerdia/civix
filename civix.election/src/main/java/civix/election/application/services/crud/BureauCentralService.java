package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.College;
import civix.core.model.entities.Organisation;
import civix.election.application.dto.BureauCentralDto;
import civix.election.application.mappers.BureauCentralMapper;
import civix.election.infrastructure.repository.BureauCentralRepository;
import civix.election.infrastructure.repository.BureauRepository;
import civix.election.infrastructure.repository.CollegeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BureauCentralService {

    private final OrganisationService organisationService;
    private final BureauCentralMapper bureauCentralMapper;
    private final BureauCentralRepository bureauCentralRepository;
    private final BureauRepository bureauRepository;
    private final CollegeRepository collegeRepository;
    private final ElectionService electionService;

    public BureauCentralService(OrganisationService organisationService, BureauCentralMapper bureauCentralMapper, BureauCentralRepository bureauCentralRepository, BureauRepository bureauRepository, CollegeRepository collegeRepository, ElectionService electionService) {
        this.organisationService = organisationService;
        this.bureauCentralMapper = bureauCentralMapper;
        this.bureauCentralRepository = bureauCentralRepository;
        this.bureauRepository = bureauRepository;
        this.collegeRepository = collegeRepository;
        this.electionService = electionService;
    }

    public BureauCentralDto.BureauCentralRB get(Integer bureauCentralId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        BureauCentral bureauCentral = bureauCentralRepository
                .findByIdAndStatutNot(bureauCentralId, Status.DELETED)
                .orElseThrow(() -> new BusinessException(
                400,
                ErrorCodes.INVALID_REFERENCE,
                "Référence invalide : bureau central inexistant."
        ));

        electionService.accessElection(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

        return bureauCentralMapper.toDto(bureauCentral);
    }

    public List<BureauCentralDto.BureauCentralRB> list(Integer collegeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findById(collegeId).orElseThrow(()
                -> new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.accessElection(college.getElectionId().getId(), organisation);

        List<BureauCentral> bureauCentrals = bureauCentralRepository.findByCollegeIdAndStatutNot(college, Status.DELETED);

        return bureauCentrals.stream()
                .map(bureauCentralMapper::toDto)
                .toList();
    }

    @Transactional
    public BureauCentralDto.BureauCentralRB create(BureauCentralDto.BureauCentralCreatePB bureauCentralCreatePB,
            UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findById(bureauCentralCreatePB.collegeId()).orElseThrow(()
                -> new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.ensureUpdatable(college.getElectionId().getId(), organisation);

        if (bureauCentralRepository
                .findByNomAndCollegeIdAndStatutNot(bureauCentralCreatePB.nom(), college, Status.DELETED)
                .isPresent()) {
            throw new BusinessException(
                    409,
                    ErrorCodes.DATA_CONFLICT,
                    "Ce nom de bureau central est déjà utilisé pour ce collège."
            );
        }

        BureauCentral bureauCentral = bureauCentralMapper.toEntity(bureauCentralCreatePB);
        bureauCentral.setCollegeId(college);
        bureauCentral.setStatut(Status.DRAFT);

        bureauCentral = bureauCentralRepository.save(bureauCentral);

        return bureauCentralMapper.toDto(bureauCentral);
    }

    @Transactional
    public BureauCentralDto.BureauCentralRB update(BureauCentralDto.BureauCentralUpdatePB bureauCentralUpdatePB,
            Integer bureauCentralId,
            UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        BureauCentral bureauCentral = bureauCentralRepository
                .findByIdAndStatutNot(bureauCentralId, Status.DELETED)
                .orElseThrow(() -> new BusinessException(
                400,
                ErrorCodes.INVALID_REFERENCE,
                "Référence invalide : bureau central inexistant."
        ));

        electionService.ensureUpdatable(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

        if (bureauCentralRepository.findByNomAndCollegeIdAndIdNotAndStatutNot(
                bureauCentralUpdatePB.nom(),
                bureauCentral.getCollegeId(),
                bureauCentral.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(
                    409,
                    ErrorCodes.DATA_CONFLICT,
                    "Ce nom de bureau central est déjà utilisé pour ce collège."
            );
        }

        bureauCentral = bureauCentralMapper.toEntity(bureauCentralUpdatePB, bureauCentral);
        bureauCentral = bureauCentralRepository.save(bureauCentral);

        return bureauCentralMapper.toDto(bureauCentral);
    }

    @Transactional
    public void delete(Integer bureauCentralId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        BureauCentral bureauCentral = bureauCentralRepository
                .findByIdAndStatutNot(bureauCentralId, Status.DELETED)
                .orElseThrow(() -> new BusinessException(
                400,
                ErrorCodes.INVALID_REFERENCE,
                "Référence invalide : bureau central inexistant."
        ));

        electionService.ensureUpdatable(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

        if (!bureauRepository.findByBureauCentralIdAndStatutNot(bureauCentral, Status.DELETED).isEmpty()) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Impossible de supprimer ce bureau central car des bureaux actifs y sont rattachés.");
        }
        bureauCentral.setStatut(Status.DELETED);
        bureauCentralRepository.save(bureauCentral);
    }
}
