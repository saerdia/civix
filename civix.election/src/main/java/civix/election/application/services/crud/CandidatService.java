package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Candidat;
import civix.core.model.entities.Formation;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Poste;
import civix.core.model.entities.Utilisateur;
import civix.election.application.dto.CandidatDto;
import civix.election.application.mappers.CandidatMapper;
import civix.election.infrastructure.repository.CandidatRepository;
import civix.election.infrastructure.repository.FormationRepository;
import civix.election.infrastructure.repository.ListeRepository;
import civix.election.infrastructure.repository.PosteRepository;
import civix.election.infrastructure.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidatService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final CandidatRepository candidatRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ListeRepository listeRepository;
    private final PosteRepository posteRepository;
    private final FormationRepository formationRepository;
    private final CandidatMapper candidatMapper;

    public CandidatService(
            OrganisationService organisationService,
            ElectionService electionService,
            CandidatRepository candidatRepository,
            UtilisateurRepository utilisateurRepository,
            ListeRepository listeRepository,
            PosteRepository posteRepository,
            FormationRepository formationRepository,
            CandidatMapper candidatMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.candidatRepository = candidatRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.listeRepository = listeRepository;
        this.posteRepository = posteRepository;
        this.formationRepository = formationRepository;
        this.candidatMapper = candidatMapper;
    }

    public CandidatDto.CandidatRB get(Integer candidatId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Candidat candidat = candidatRepository.findByIdAndStatutNot(candidatId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : candidat inexistant.")
        );

        electionService.accessElection(candidat.getListeId().getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return candidatMapper.toDto(candidat);
    }

    public List<CandidatDto.CandidatRB> list(Integer listeId, Integer posteId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (listeId == null && posteId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : listeId ou posteId.");
        }

        if (listeId != null) {
            Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
            );

            electionService.accessElection(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

            return candidatRepository.findByListeIdAndStatutNot(liste, Status.DELETED)
                    .stream()
                    .filter(c -> posteId == null || c.getPosteId().getId().equals(posteId))
                    .map(candidatMapper::toDto)
                    .toList();
        }

        Poste poste = posteRepository.findById(posteId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : poste inexistant.")
        );

        electionService.accessElection(poste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        return candidatRepository.findByPosteIdAndStatutNot(poste, Status.DELETED)
                .stream()
                .map(candidatMapper::toDto)
                .toList();
    }

    @Transactional
    public CandidatDto.CandidatRB create(CandidatDto.CandidatCreatePB candidatCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Utilisateur utilisateur = utilisateurRepository.findById(candidatCreatePB.utilisateurId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : utilisateur inexistant.")
        );

        Liste liste = listeRepository.findById(candidatCreatePB.listeId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        Poste poste = posteRepository.findById(candidatCreatePB.posteId()).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : poste inexistant.")
        );

        electionService.ensureUpdatable(liste.getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateSameScrutin(liste, poste);
        validateUniqueUserListePosteOnCreate(utilisateur, liste, poste);
        validateUniqueOrdreOnCreate(liste, poste, candidatCreatePB.ordre());

        Formation formation = null;
        if (candidatCreatePB.formationId() != null) {
            formation = formationRepository.findById(candidatCreatePB.formationId()).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
            );
        }

        Candidat candidat = candidatMapper.toEntity(candidatCreatePB);
        candidat.setUtilisateurId(utilisateur);
        candidat.setListeId(liste);
        candidat.setPosteId(poste);
        candidat.setFormationId(formation);
        candidat.setStatut(Status.DRAFT);

        candidat = candidatRepository.save(candidat);

        return candidatMapper.toDto(candidat);
    }

    @Transactional
    public CandidatDto.CandidatRB update(CandidatDto.CandidatUpdatePB candidatUpdatePB, Integer candidatId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Candidat candidat = candidatRepository.findByIdAndStatutNot(candidatId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : candidat inexistant.")
        );

        electionService.ensureUpdatable(candidat.getListeId().getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        validateUniqueOrdreOnUpdate(candidat.getListeId(), candidat.getPosteId(), candidatUpdatePB.ordre(), candidat.getId());

        Formation formation = null;
        if (candidatUpdatePB.formationId() != null) {
            formation = formationRepository.findById(candidatUpdatePB.formationId()).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
            );
        }

        candidat = candidatMapper.toEntity(candidatUpdatePB, candidat);
        candidat.setFormationId(formation);

        candidat = candidatRepository.save(candidat);

        return candidatMapper.toDto(candidat);
    }

    @Transactional
    public void delete(Integer candidatId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Candidat candidat = candidatRepository.findByIdAndStatutNot(candidatId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : candidat inexistant.")
        );

        electionService.ensureUpdatable(candidat.getListeId().getScrutinId().getCollegeId().getElectionId().getId(), organisation);

        candidat.setStatut(Status.DELETED);
        candidatRepository.save(candidat);
    }

    private void validateSameScrutin(Liste liste, Poste poste) {
        if (!liste.getScrutinId().getId().equals(poste.getScrutinId().getId())) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Incohérence de rattachement : la liste et le poste doivent appartenir au même scrutin.");
        }
    }

    private void validateUniqueUserListePosteOnCreate(Utilisateur utilisateur, Liste liste, Poste poste) {
        if (candidatRepository.findByUtilisateurIdAndListeIdAndPosteIdAndStatutNot(
                utilisateur, liste, poste, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet utilisateur est déjà candidat pour cette liste et ce poste.");
        }
    }

    private void validateUniqueOrdreOnCreate(Liste liste, Poste poste, Integer ordre) {
        if (candidatRepository.findByListeIdAndPosteIdAndOrdreAndStatutNot(
                liste, poste, ordre, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet ordre est déjà utilisé pour cette liste et ce poste.");
        }
    }

    private void validateUniqueOrdreOnUpdate(Liste liste, Poste poste, Integer ordre, Integer candidatId) {
        if (candidatRepository.findByListeIdAndPosteIdAndOrdreAndIdNotAndStatutNot(
                liste, poste, ordre, candidatId, Status.DELETED).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Cet ordre est déjà utilisé pour cette liste et ce poste.");
        }
    }
}