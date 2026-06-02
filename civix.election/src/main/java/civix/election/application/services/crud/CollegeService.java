package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.College;
import civix.core.model.entities.Election;
import civix.core.model.entities.Organisation;
import civix.election.application.dto.CollegeDto;
import civix.election.application.mappers.CollegeMapper;
import civix.election.infrastructure.repository.CollegeRepository;
import civix.election.infrastructure.repository.ElectionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollegeService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ElectionRepository electionRepository;
    private final CollegeRepository collegeRepository;
    private final CollegeMapper collegeMapper;

    public CollegeService(
            OrganisationService organisationService,
            ElectionService electionService,
            ElectionRepository electionRepository,
            CollegeRepository collegeRepository,
            CollegeMapper collegeMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.electionRepository = electionRepository;
        this.collegeRepository = collegeRepository;
        this.collegeMapper = collegeMapper;
    }

    public CollegeDto.CollegeRB get(Integer collegeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findByIdAndStatutNot(collegeId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.accessElection(college.getElectionId().getId(), organisation);

        return collegeMapper.toDto(college);
    }

    public List<CollegeDto.CollegeRB> list(Integer electionId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        electionService.accessElection(election.getId(), organisation);

        return collegeRepository.findByElectionIdAndStatutNot(election, Status.DELETED)
                .stream()
                .map(collegeMapper::toDto)
                .toList();
    }

    @Transactional
    public CollegeDto.CollegeRB create(CollegeDto.CollegeCreatePB collegeCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Election election = electionRepository.findByIdAndStatutNot(collegeCreatePB.electionId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        electionService.ensureUpdatable(election.getId(), organisation);

        if (collegeRepository.findByNomAndElectionIdAndStatutNot(collegeCreatePB.nom(), election, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de collège est déjà utilisé pour cette élection.");
        }

        College college = collegeMapper.toEntity(collegeCreatePB);
        college.setElectionId(election);
        college.setStatut(Status.DRAFT);

        college = collegeRepository.save(college);

        return collegeMapper.toDto(college);
    }

    @Transactional
    public CollegeDto.CollegeRB update(CollegeDto.CollegeUpdatePB collegeUpdatePB, Integer collegeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findByIdAndStatutNot(collegeId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.ensureUpdatable(college.getElectionId().getId(), organisation);

        if (collegeRepository.findByNomAndElectionIdAndIdNotAndStatutNot(
                collegeUpdatePB.nom(),
                college.getElectionId(),
                college.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de collège est déjà utilisé pour cette élection.");
        }

        college = collegeMapper.toEntity(collegeUpdatePB, college);
        college = collegeRepository.save(college);

        return collegeMapper.toDto(college);
    }

    @Transactional
    public void delete(Integer collegeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findByIdAndStatutNot(collegeId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.ensureUpdatable(college.getElectionId().getId(), organisation);

        college.setStatut(Status.DELETED);
        collegeRepository.save(college);
    }
}