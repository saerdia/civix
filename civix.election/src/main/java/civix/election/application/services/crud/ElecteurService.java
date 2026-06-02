package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Bureau;
import civix.core.model.entities.Electeur;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import civix.election.application.dto.ElecteurDto;
import civix.election.application.mappers.ElecteurMapper;
import civix.election.infrastructure.repository.BureauRepository;
import civix.election.infrastructure.repository.ElecteurRepository;
import civix.election.infrastructure.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElecteurService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ElecteurRepository electeurRepository;
    private final BureauRepository bureauRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ElecteurMapper electeurMapper;

    public ElecteurService(
            OrganisationService organisationService,
            ElectionService electionService,
            ElecteurRepository electeurRepository,
            BureauRepository bureauRepository,
            UtilisateurRepository utilisateurRepository,
            ElecteurMapper electeurMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.electeurRepository = electeurRepository;
        this.bureauRepository = bureauRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.electeurMapper = electeurMapper;
    }

    public ElecteurDto.ElecteurRB get(Integer electeurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Electeur electeur = electeurRepository.findByIdAndStatutNot(electeurId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : électeur inexistant.")
        );

        electionService.accessElection(electeur.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        return electeurMapper.toDto(electeur);
    }

    public List<ElecteurDto.ElecteurRB> list(Integer bureauId, Integer utilisateurId, UtilisateurDto.UtilisateurReadRB admin) {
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

            return electeurRepository.findByBureauIdAndStatutNot(bureau, Status.DELETED)
                    .stream()
                    .filter(e -> utilisateurId == null || e.getUtilisateurId().getId().equals(utilisateurId))
                    .map(electeurMapper::toDto)
                    .toList();
        }

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        List<Electeur> electeurs = electeurRepository.findByUtilisateurIdAndStatutNot(utilisateur, Status.DELETED);

        if (!electeurs.isEmpty()) {
            boolean hasAccess = electeurs.stream().anyMatch(e ->
                    e.getBureauId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId())
            );

            if (!hasAccess) {
                throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Accès refusé à ces données.");
            }
        }

        return electeurs.stream()
                .filter(e -> e.getBureauId().getCollegeId().getElectionId().getOrganisationId().getId().equals(organisation.getId()))
                .map(electeurMapper::toDto)
                .toList();
    }

    @Transactional
    public ElecteurDto.ElecteurRB create(ElecteurDto.ElecteurCreatePB electeurCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Bureau bureau = bureauRepository.findByIdAndStatutNot(electeurCreatePB.bureauId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : bureau inexistant.")
        );

        electionService.ensureUpdatable(bureau.getCollegeId().getElectionId().getId(), organisation);

        Utilisateur utilisateur = utilisateurRepository.findById(electeurCreatePB.utilisateurId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        validateNumeroElecteurAvailableOnCreate(electeurCreatePB.numeroElecteur());
        validateBureauUtilisateurUniquenessOnCreate(bureau, utilisateur);

        Electeur electeur = electeurMapper.toEntity(electeurCreatePB);
        electeur.setBureauId(bureau);
        electeur.setUtilisateurId(utilisateur);
        electeur.setStatut(Status.DRAFT);

        electeur = electeurRepository.save(electeur);

        return electeurMapper.toDto(electeur);
    }

    @Transactional
    public ElecteurDto.ElecteurRB update(ElecteurDto.ElecteurUpdatePB electeurUpdatePB, Integer electeurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Electeur electeur = electeurRepository.findByIdAndStatutNot(electeurId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : électeur inexistant.")
        );

        electionService.ensureUpdatable(electeur.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        validateNumeroElecteurAvailableOnUpdate(electeurUpdatePB.numeroElecteur(), electeur.getId());

        electeur = electeurMapper.toEntity(electeurUpdatePB, electeur);
        electeur = electeurRepository.save(electeur);

        return electeurMapper.toDto(electeur);
    }

    @Transactional
    public void delete(Integer electeurId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Electeur electeur = electeurRepository.findByIdAndStatutNot(electeurId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : électeur inexistant.")
        );

        electionService.ensureUpdatable(electeur.getBureauId().getCollegeId().getElectionId().getId(), organisation);

        electeur.setStatut(Status.DELETED);
        electeurRepository.save(electeur);
    }

    private void validateNumeroElecteurAvailableOnCreate(String numeroElecteur) {
        if (electeurRepository.findByNumeroElecteurAndStatutNot(numeroElecteur, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce numéro d'électeur est déjà utilisé.");
        }
    }

    private void validateNumeroElecteurAvailableOnUpdate(String numeroElecteur, Integer electeurId) {
        if (electeurRepository.findByNumeroElecteurAndIdNotAndStatutNot(numeroElecteur, electeurId, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Ce numéro d'électeur est déjà utilisé.");
        }
    }

    private void validateBureauUtilisateurUniquenessOnCreate(Bureau bureau, Utilisateur utilisateur) {
        if (electeurRepository.findByBureauIdAndUtilisateurIdAndStatutNot(bureau, utilisateur, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur est déjà enregistré comme électeur dans ce bureau.");
        }
    }
}