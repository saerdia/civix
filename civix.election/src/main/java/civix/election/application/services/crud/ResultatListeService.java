package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.ResultatListe;
import civix.election.application.dto.ResultatListeDto;
import civix.election.application.mappers.ResultatListeMapper;
import civix.election.infrastructure.repository.DeplouillementRepository;
import civix.election.infrastructure.repository.ListeRepository;
import civix.election.infrastructure.repository.ResultatListeRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ResultatListeService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ResultatListeRepository resultatListeRepository;
    private final DeplouillementRepository deplouillementRepository;
    private final ListeRepository listeRepository;
    private final ResultatListeMapper resultatListeMapper;

    public ResultatListeService(
            OrganisationService organisationService,
            ElectionService electionService,
            ResultatListeRepository resultatListeRepository,
            DeplouillementRepository deplouillementRepository,
            ListeRepository listeRepository,
            ResultatListeMapper resultatListeMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.resultatListeRepository = resultatListeRepository;
        this.deplouillementRepository = deplouillementRepository;
        this.listeRepository = listeRepository;
        this.resultatListeMapper = resultatListeMapper;
    }

    public ResultatListeDto.ResultatListeRB get(Integer resultatListeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        ResultatListe resultatListe = resultatListeRepository.findById(resultatListeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de liste inexistant.")
        );

        electionService.accessElection(
                resultatListe.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return resultatListeMapper.toDto(resultatListe);
    }

    public List<ResultatListeDto.ResultatListeRB> list(Integer deplouillementId, Integer listeId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (deplouillementId == null && listeId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : deplouillementId ou listeId.");
        }

        if (deplouillementId != null) {
            Deplouillement deplouillement = deplouillementRepository.findById(deplouillementId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
            );

            electionService.accessElection(
                    deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                    organisation
            );

            return resultatListeRepository.findByDeplouillementId(deplouillement)
                    .stream()
                    .filter(r -> listeId == null || r.getListeId().getId().equals(listeId))
                    .map(resultatListeMapper::toDto)
                    .toList();
        }

        Liste liste = listeRepository.findById(listeId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
        );

        electionService.accessElection(
                liste.getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return resultatListeRepository.findByListeId(liste)
                .stream()
                .map(resultatListeMapper::toDto)
                .toList();
    }
//
//    @Transactional
//    public ResultatListeDto.ResultatListeRB create(ResultatListeDto.ResultatListeCreatePB resultatListeCreatePB,
//                                                   UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        Deplouillement deplouillement = deplouillementRepository.findById(resultatListeCreatePB.deplouillementId()).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
//        );
//
//        Liste liste = listeRepository.findById(resultatListeCreatePB.listeId()).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : liste inexistante.")
//        );
//
//        electionService.ensureUpdatable(
//                deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        validateSameScrutin(deplouillement, liste);
//        validatePourcentage(resultatListeCreatePB.pourcentage());
//
//        if (resultatListeRepository.findByListeIdAndDeplouillementId(liste, deplouillement).isPresent()) {
//            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
//                    "Un résultat existe déjà pour cette liste dans ce dépouillement.");
//        }
//
//        ResultatListe resultatListe = resultatListeMapper.toEntity(resultatListeCreatePB);
//        resultatListe.setDeplouillementId(deplouillement);
//        resultatListe.setListeId(liste);
//        resultatListe.setStatut("PROVISIONAL");
//
//        resultatListe = resultatListeRepository.save(resultatListe);
//
//        return resultatListeMapper.toDto(resultatListe);
//    }
//
//    @Transactional
//    public ResultatListeDto.ResultatListeRB update(ResultatListeDto.ResultatListeUpdatePB resultatListeUpdatePB,
//                                                   Integer resultatListeId,
//                                                   UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        ResultatListe resultatListe = resultatListeRepository.findById(resultatListeId).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de liste inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                resultatListe.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        validatePourcentage(resultatListeUpdatePB.pourcentage());
//        validateStatut(resultatListeUpdatePB.statut());
//
//        resultatListe = resultatListeMapper.toEntity(resultatListeUpdatePB, resultatListe);
//        resultatListe = resultatListeRepository.save(resultatListe);
//
//        return resultatListeMapper.toDto(resultatListe);
//    }
//
//    @Transactional
//    public void delete(Integer resultatListeId, UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        ResultatListe resultatListe = resultatListeRepository.findById(resultatListeId).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de liste inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                resultatListe.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        resultatListeRepository.delete(resultatListe);
//    }

//    private void validateSameScrutin(Deplouillement deplouillement, Liste liste) {
//        Integer scrutinDeplouillementId = deplouillement.getUrneId().getTourId().getScrutinId().getId();
//        Integer scrutinListeId = liste.getScrutinId().getId();
//
//        if (!scrutinDeplouillementId.equals(scrutinListeId)) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Incohérence de rattachement : la liste et le dépouillement doivent appartenir au même scrutin.");
//        }
//    }

//    private void validatePourcentage(BigDecimal pourcentage) {
//        if (pourcentage == null) {
//            return;
//        }
//
//        if (pourcentage.compareTo(BigDecimal.ZERO) < 0) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Le pourcentage ne peut pas être négatif.");
//        }
//
//        if (pourcentage.compareTo(new BigDecimal("100")) > 0) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Le pourcentage ne peut pas dépasser 100.");
//        }
//    }

//    private void validateStatut(String statut) {
//        if (statut == null || statut.isBlank()) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Le statut du résultat est obligatoire.");
//        }
//
//        if (!"PROVISIONAL".equals(statut)
//                && !"VALIDATED".equals(statut)
//                && !"CANCELLED".equals(statut)) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Le statut du résultat est invalide.");
//        }
//    }
}