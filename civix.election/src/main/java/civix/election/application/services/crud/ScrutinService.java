package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.College;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Scrutin;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.mappers.ScrutinMapper;
import civix.election.infrastructure.repository.CollegeRepository;
import civix.election.infrastructure.repository.ScrutinRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScrutinService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final CollegeRepository collegeRepository;
    private final ScrutinRepository scrutinRepository;
    private final ScrutinMapper scrutinMapper;

    public ScrutinService(
            OrganisationService organisationService,
            ElectionService electionService,
            CollegeRepository collegeRepository,
            ScrutinRepository scrutinRepository,
            ScrutinMapper scrutinMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.collegeRepository = collegeRepository;
        this.scrutinRepository = scrutinRepository;
        this.scrutinMapper = scrutinMapper;
    }

    public ScrutinDto.ScrutinRB get(Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.accessElection(scrutin.getCollegeId().getElectionId().getId(), organisation);

        return scrutinMapper.toDto(scrutin);
    }

    public List<ScrutinDto.ScrutinRB> list(Integer collegeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findByIdAndStatutNot(collegeId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.accessElection(college.getElectionId().getId(), organisation);

        return scrutinRepository.findByCollegeIdAndStatutNot(college, Status.DELETED)
                .stream()
                .map(scrutinMapper::toDto)
                .toList();
    }

    @Transactional
    public ScrutinDto.ScrutinRB create(ScrutinDto.ScrutinCreatePB scrutinCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        College college = collegeRepository.findByIdAndStatutNot(scrutinCreatePB.collegeId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : collège inexistant.")
        );

        electionService.ensureUpdatable(college.getElectionId().getId(), organisation);

        if (scrutinRepository.findByNomAndCollegeIdAndStatutNot(scrutinCreatePB.nom(), college, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de scrutin est déjà utilisé pour ce collège.");
        }

        Scrutin scrutin = scrutinMapper.toEntity(scrutinCreatePB);
        scrutin.setCollegeId(college);
        scrutin.setStatut(Status.DRAFT);

        scrutin = scrutinRepository.save(scrutin);

        return scrutinMapper.toDto(scrutin);
    }

    @Transactional
    public ScrutinDto.ScrutinRB update(ScrutinDto.ScrutinUpdatePB scrutinUpdatePB, Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.ensureUpdatable(scrutin.getCollegeId().getElectionId().getId(), organisation);

        if (scrutinRepository.findByNomAndCollegeIdAndIdNotAndStatutNot(
                scrutinUpdatePB.nom(),
                scrutin.getCollegeId(),
                scrutin.getId(),
                Status.DELETED
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de scrutin est déjà utilisé pour ce collège.");
        }

        scrutin = scrutinMapper.toEntity(scrutinUpdatePB, scrutin);
        scrutin = scrutinRepository.save(scrutin);

        return scrutinMapper.toDto(scrutin);
    }

    @Transactional
    public void delete(Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.ensureUpdatable(scrutin.getCollegeId().getElectionId().getId(), organisation);

        scrutin.setStatut(Status.DELETED);
        scrutinRepository.save(scrutin);
    }
}