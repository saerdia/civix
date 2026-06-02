package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Scrutin;
import civix.election.application.dto.ListeDto;
import civix.election.application.mappers.ListeMapper;
import civix.election.infrastructure.repository.ListeRepository;
import civix.election.infrastructure.repository.ScrutinRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListeService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ScrutinRepository scrutinRepository;
    private final ListeRepository listeRepository;
    private final ListeMapper listeMapper;

    public ListeService(
            OrganisationService organisationService,
            ElectionService electionService,
            ScrutinRepository scrutinRepository,
            ListeRepository listeRepository,
            ListeMapper listeMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.scrutinRepository = scrutinRepository;
        this.listeRepository = listeRepository;
        this.listeMapper = listeMapper;
    }

    public ListeDto.ListeRB get(Integer listeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.accessElection(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return listeMapper.toDto(liste);
    }

    public List<ListeDto.ListeRB> list(Integer scrutinId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(scrutinId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.accessElection(scrutin.getCollegeId().getElectionId().getId(), organisation);

        return listeRepository.findByScrutinId(scrutin)
                .stream()
                .map(listeMapper::toDto)
                .toList();
    }

    @Transactional
    public ListeDto.ListeRB create(ListeDto.ListeCreatePB listeCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Scrutin scrutin = scrutinRepository.findByIdAndStatutNot(listeCreatePB.scrutinId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : scrutin inexistant.")
        );

        electionService.ensureUpdatable(scrutin.getCollegeId().getElectionId().getId(), organisation);

        validateType(listeCreatePB.type());

        if (listeRepository.findByNomAndScrutinId(listeCreatePB.nom(), scrutin).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de liste est déjà utilisé pour ce scrutin.");
        }

        Liste liste = listeMapper.toEntity(listeCreatePB);
        liste.setScrutinId(scrutin);

        liste = listeRepository.save(liste);

        return listeMapper.toDto(liste);
    }

    @Transactional
    public ListeDto.ListeRB update(ListeDto.ListeUpdatePB listeUpdatePB, Integer listeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.ensureUpdatable(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateType(listeUpdatePB.type());

        if (listeRepository.findByNomAndScrutinIdAndIdNot(
                listeUpdatePB.nom(),
                liste.getScrutinId(),
                liste.getId()
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce nom de liste est déjà utilisé pour ce scrutin.");
        }

        liste = listeMapper.toEntity(listeUpdatePB, liste);
        liste = listeRepository.save(liste);

        return listeMapper.toDto(liste);
    }

    @Transactional
    public void delete(Integer listeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.ensureUpdatable(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        listeRepository.delete(liste);
    }

    private void validateType(String type) {
        if (type == null || type.isBlank()) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le type de la liste est obligatoire.");
        }

        if (!"INDEPENDANTE".equals(type)
                && !"AFFILIEE".equals(type)
                && !"COMMUNE".equals(type)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le type de la liste est invalide.");
        }
    }
}