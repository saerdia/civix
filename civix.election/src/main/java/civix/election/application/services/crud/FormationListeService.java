package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Formation;
import civix.core.model.entities.FormationListe;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Organisation;
import civix.election.application.dto.FormationListeDto;
import civix.election.application.mappers.FormationListeMapper;
import civix.election.infrastructure.repository.FormationListeRepository;
import civix.election.infrastructure.repository.FormationRepository;
import civix.election.infrastructure.repository.ListeRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormationListeService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final FormationListeRepository formationListeRepository;
    private final FormationRepository formationRepository;
    private final ListeRepository listeRepository;
    private final FormationListeMapper formationListeMapper;

    public FormationListeService(
            OrganisationService organisationService,
            ElectionService electionService,
            FormationListeRepository formationListeRepository,
            FormationRepository formationRepository,
            ListeRepository listeRepository,
            FormationListeMapper formationListeMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.formationListeRepository = formationListeRepository;
        this.formationRepository = formationRepository;
        this.listeRepository = listeRepository;
        this.formationListeMapper = formationListeMapper;
    }

    public FormationListeDto.FormationListeRB get(Integer formationListeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        FormationListe formationListe = formationListeRepository.findById(formationListeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : rattachement formation-liste inexistant.")
        );

        electionService.accessElection(formationListe.getListeId().getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return formationListeMapper.toDto(formationListe);
    }

    public List<FormationListeDto.FormationListeRB> list(Integer listeId, Integer formationId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (listeId == null && formationId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : listeId ou formationId.");
        }

        if (listeId != null) {
            Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
            );

            electionService.accessElection(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

            return formationListeRepository.findByListeId(liste)
                    .stream()
                    .filter(fl -> formationId == null || fl.getFormationId().getId().equals(formationId))
                    .map(formationListeMapper::toDto)
                    .toList();
        }

        Formation formation = formationRepository.findById(formationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
        );

        List<FormationListe> liens = formationListeRepository.findByFormationId(formation);

        return liens.stream()
                .filter(fl -> fl.getListeId().getScrutinId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId()))
                .map(formationListeMapper::toDto)
                .toList();
    }

    @Transactional
    public FormationListeDto.FormationListeRB create(FormationListeDto.FormationListeCreatePB formationListeCreatePB,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Formation formation = formationRepository.findById(formationListeCreatePB.formationId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
        );

        Liste liste = listeRepository.findById(formationListeCreatePB.listeId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.ensureUpdatable(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validatePourcentage(formationListeCreatePB.pourcentage());

        if (formationListeRepository.findByFormationIdAndListeId(formation, liste).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cette formation est déjà rattachée à cette liste.");
        }

        validateListeTypeRulesOnCreate(liste);

        FormationListe formationListe = formationListeMapper.toEntity(formationListeCreatePB);
        formationListe.setFormationId(formation);
        formationListe.setListeId(liste);

        formationListe = formationListeRepository.save(formationListe);

        return formationListeMapper.toDto(formationListe);
    }

    @Transactional
    public FormationListeDto.FormationListeRB update(FormationListeDto.FormationListeUpdatePB formationListeUpdatePB,
                                                     Integer formationListeId,
                                                     UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        FormationListe formationListe = formationListeRepository.findById(formationListeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : rattachement formation-liste inexistant.")
        );

        electionService.ensureUpdatable(
                formationListe.getListeId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validatePourcentage(formationListeUpdatePB.pourcentage());

        formationListe = formationListeMapper.toEntity(formationListeUpdatePB, formationListe);
        formationListe = formationListeRepository.save(formationListe);

        return formationListeMapper.toDto(formationListe);
    }

    @Transactional
    public void delete(Integer formationListeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        FormationListe formationListe = formationListeRepository.findById(formationListeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : rattachement formation-liste inexistant.")
        );

        electionService.ensureUpdatable(
                formationListe.getListeId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validateListeTypeRulesOnDelete(formationListe);

        formationListeRepository.delete(formationListe);
    }

    private void validatePourcentage(BigDecimal pourcentage) {
        if (pourcentage == null) {
            return;
        }

        if (pourcentage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le pourcentage doit être strictement positif.");
        }

        if (pourcentage.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le pourcentage ne peut pas dépasser 100.");
        }
    }

    private void validateListeTypeRulesOnCreate(Liste liste) {
        String type = liste.getType();
        long count = formationListeRepository.countByListeId(liste);

        if ("INDEPENDANTE".equals(type)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Une liste indépendante ne peut pas être rattachée à une formation.");
        }

        if ("AFFILIEE".equals(type) && count >= 1) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Une liste affiliée ne peut être rattachée qu'à une seule formation.");
        }

        if (!"AFFILIEE".equals(type) && !"COMMUNE".equals(type) && !"INDEPENDANTE".equals(type)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le type de la liste est invalide.");
        }
    }

    private void validateListeTypeRulesOnDelete(FormationListe formationListe) {
        Liste liste = formationListe.getListeId();
        String type = liste.getType();
        long count = formationListeRepository.countByListeId(liste);

        if ("AFFILIEE".equals(type) && count <= 1) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Une liste affiliée doit rester rattachée à une formation.");
        }
    }
}