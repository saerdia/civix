package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Poste;
import civix.core.model.entities.Scrutin;
import civix.election.application.dto.PosteDto;
import civix.election.application.mappers.PosteMapper;
import civix.election.infrastructure.repository.PosteRepository;
import civix.election.infrastructure.repository.ScrutinRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PosteService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ScrutinRepository scrutinRepository;
    private final PosteRepository posteRepository;
    private final PosteMapper posteMapper;

    public PosteService(
            OrganisationService organisationService,
            ElectionService electionService,
            ScrutinRepository scrutinRepository,
            PosteRepository posteRepository,
            PosteMapper posteMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.scrutinRepository = scrutinRepository;
        this.posteRepository = posteRepository;
        this.posteMapper = posteMapper;
    }

    public PosteDto.PosteRB get(Integer posteId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Poste poste = posteRepository.findById(posteId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : poste inexistant.")
        );

        electionService.accessElection(poste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return posteMapper.toDto(poste);
    }

    public List<PosteDto.PosteRB> list(Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, civix.core.constantes.Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.accessElection(scrutin.getCollegeId().getElectionId().getId(), organisation);

        return posteRepository.findByScrutinId(scrutin)
                .stream()
                .map(posteMapper::toDto)
                .toList();
    }

    @Transactional
    public PosteDto.PosteRB create(PosteDto.PosteCreatePB posteCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(posteCreatePB.scrutinId(), civix.core.constantes.Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.ensureUpdatable(scrutin.getCollegeId().getElectionId().getId(), organisation);

        validateNombrePlaces(posteCreatePB.nombrePlaces());

        if (posteRepository.findByNomAndScrutinId(posteCreatePB.nom(), scrutin).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de poste est déjà utilisé pour ce scrutin.");
        }

        Poste poste = posteMapper.toEntity(posteCreatePB);
        poste.setScrutinId(scrutin);

        poste = posteRepository.save(poste);

        return posteMapper.toDto(poste);
    }

    @Transactional
    public PosteDto.PosteRB update(PosteDto.PosteUpdatePB posteUpdatePB, Integer posteId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Poste poste = posteRepository.findById(posteId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : poste inexistant.")
        );

        electionService.ensureUpdatable(poste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateNombrePlaces(posteUpdatePB.nombrePlaces());

        if (posteRepository.findByNomAndScrutinIdAndIdNot(
                posteUpdatePB.nom(),
                poste.getScrutinId(),
                poste.getId()
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de poste est déjà utilisé pour ce scrutin.");
        }

        poste = posteMapper.toEntity(posteUpdatePB, poste);
        poste = posteRepository.save(poste);

        return posteMapper.toDto(poste);
    }

    @Transactional
    public void delete(Integer posteId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Poste poste = posteRepository.findById(posteId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : poste inexistant.")
        );

        electionService.ensureUpdatable(poste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        posteRepository.delete(poste);
    }

    private void validateNombrePlaces(Integer nombrePlaces) {
        if (nombrePlaces == null || nombrePlaces <= 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le nombre de places doit être strictement positif.");
        }
    }
}