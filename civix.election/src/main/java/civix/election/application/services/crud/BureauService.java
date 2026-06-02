package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Bureau;
import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.College;
import civix.core.model.entities.Organisation;
import civix.election.application.dto.BureauDto;
import civix.election.application.mappers.BureauMapper;
import civix.election.infrastructure.repository.BureauCentralRepository;
import civix.election.infrastructure.repository.BureauRepository;
import civix.election.infrastructure.repository.CollegeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BureauService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final BureauRepository bureauRepository;
    private final BureauCentralRepository bureauCentralRepository;
    private final CollegeRepository collegeRepository;
    private final BureauMapper bureauMapper;

    public BureauService(
            OrganisationService organisationService,
            ElectionService electionService,
            BureauRepository bureauRepository,
            BureauCentralRepository bureauCentralRepository,
            CollegeRepository collegeRepository,
            BureauMapper bureauMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.bureauRepository = bureauRepository;
        this.bureauCentralRepository = bureauCentralRepository;
        this.collegeRepository = collegeRepository;
        this.bureauMapper = bureauMapper;
    }

    public BureauDto.BureauRB get(Integer bureauId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Bureau bureau = bureauRepository.findByIdAndStatutNot(bureauId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.accessElection(bureau.getCollegeId().getElectionId().getId(), organisation);

        return bureauMapper.toDto(bureau);
    }

    public List<BureauDto.BureauRB> list(Integer collegeId, Integer bureauCentralId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (collegeId == null && bureauCentralId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST, "Au moins un critère de recherche est obligatoire : collegeId ou bureauCentralId.");
        }

        if (collegeId != null && bureauCentralId != null) {
            College college = collegeRepository.findById(collegeId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
            );

            BureauCentral bureauCentral = bureauCentralRepository.findByIdAndStatutNot(bureauCentralId, Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
            );

            electionService.accessElection(college.getElectionId().getId(), organisation);

            if (!bureauCentral.getCollegeId().getId().equals(college.getId())) {
                throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                        "Incohérence de rattachement : le bureau central ne dépend pas du collège indiqué.");
            }

            return bureauRepository.findByCollegeIdAndBureauCentralIdAndStatutNot(college, bureauCentral, Status.DELETED)
                    .stream()
                    .map(bureauMapper::toDto)
                    .toList();
        }

        if (collegeId != null) {
            College college = collegeRepository.findById(collegeId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
            );

            electionService.accessElection(college.getElectionId().getId(), organisation);

            return bureauRepository.findByCollegeIdAndStatutNot(college, Status.DELETED)
                    .stream()
                    .map(bureauMapper::toDto)
                    .toList();
        }

        BureauCentral bureauCentral = bureauCentralRepository.findByIdAndStatutNot(bureauCentralId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
        );

        electionService.accessElection(bureauCentral.getCollegeId().getElectionId().getId(), organisation);

        return bureauRepository.findByBureauCentralIdAndStatutNot(bureauCentral, Status.DELETED)
                .stream()
                .map(bureauMapper::toDto)
                .toList();
    }

    @Transactional
    public BureauDto.BureauRB create(BureauDto.BureauCreatePB bureauCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findById(bureauCreatePB.collegeId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.ensureUpdatable(college.getElectionId().getId(), organisation);

        BureauCentral bureauCentral = null;
        if (bureauCreatePB.bureauCentralId() != null) {
            bureauCentral = bureauCentralRepository.findByIdAndStatutNot(bureauCreatePB.bureauCentralId(), Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
            );

            if (!bureauCentral.getCollegeId().getId().equals(college.getId())) {
                throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                        "Incohérence de rattachement : le bureau central doit appartenir au même collège que le bureau.");
            }
        }

        if (bureauRepository.findByNomAndCollegeIdAndStatutNot(bureauCreatePB.nom(), college, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de bureau est déjà utilisé pour ce collège.");
        }

        Bureau bureau = bureauMapper.toEntity(bureauCreatePB);
        bureau.setCollegeId(college);
        bureau.setBureauCentralId(bureauCentral);
        bureau.setStatut(Status.DRAFT);

        bureau = bureauRepository.save(bureau);

        return bureauMapper.toDto(bureau);
    }

    @Transactional
    public BureauDto.BureauRB update(BureauDto.BureauUpdatePB bureauUpdatePB, Integer bureauId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Bureau bureau = bureauRepository.findByIdAndStatutNot(bureauId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.ensureUpdatable(bureau.getCollegeId().getElectionId().getId(), organisation);

        if (bureauRepository.findByNomAndCollegeIdAndIdNotAndStatutNot(
                bureauUpdatePB.nom(),
                bureau.getCollegeId(),
                bureau.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de bureau est déjà utilisé pour ce collège.");
        }

        BureauCentral bureauCentral = null;
        if (bureauUpdatePB.bureauCentralId() != null) {
            bureauCentral = bureauCentralRepository.findByIdAndStatutNot(bureauUpdatePB.bureauCentralId(), Status.DELETED).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau central inexistant.")
            );

            if (!bureauCentral.getCollegeId().getId().equals(bureau.getCollegeId().getId())) {
                throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                        "Incohérence de rattachement : le bureau central doit appartenir au même collège que le bureau.");
            }
        }

        bureau = bureauMapper.toEntity(bureauUpdatePB, bureau);
        bureau.setBureauCentralId(bureauCentral);

        bureau = bureauRepository.save(bureau);

        return bureauMapper.toDto(bureau);
    }

    @Transactional
    public void delete(Integer bureauId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Bureau bureau = bureauRepository.findByIdAndStatutNot(bureauId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.ensureUpdatable(bureau.getCollegeId().getElectionId().getId(), organisation);

        bureau.setStatut(Status.DELETED);
        bureauRepository.save(bureau);
    }
}