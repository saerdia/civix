package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Candidat;
import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.ResultatCandidat;
import civix.election.application.dto.ResultatCandidatDto;
import civix.election.application.mappers.ResultatCandidatMapper;
import civix.election.infrastructure.repository.CandidatRepository;
import civix.election.infrastructure.repository.DeplouillementRepository;
import civix.election.infrastructure.repository.ResultatCandidatRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultatCandidatService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final ResultatCandidatRepository resultatCandidatRepository;
    private final DeplouillementRepository deplouillementRepository;
    private final CandidatRepository candidatRepository;
    private final ResultatCandidatMapper resultatCandidatMapper;

    public ResultatCandidatService(
            OrganisationService organisationService,
            ElectionService electionService,
            ResultatCandidatRepository resultatCandidatRepository,
            DeplouillementRepository deplouillementRepository,
            CandidatRepository candidatRepository,
            ResultatCandidatMapper resultatCandidatMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.resultatCandidatRepository = resultatCandidatRepository;
        this.deplouillementRepository = deplouillementRepository;
        this.candidatRepository = candidatRepository;
        this.resultatCandidatMapper = resultatCandidatMapper;
    }

    public ResultatCandidatDto.ResultatCandidatRB get(Integer resultatCandidatId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        ResultatCandidat resultatCandidat = resultatCandidatRepository.findById(resultatCandidatId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de candidat inexistant.")
        );

        electionService.accessElection(
                resultatCandidat.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return resultatCandidatMapper.toDto(resultatCandidat);
    }

    public List<ResultatCandidatDto.ResultatCandidatRB> list(Integer deplouillementId, Integer candidatId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        if (deplouillementId == null && candidatId == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Au moins un critère de recherche est obligatoire : deplouillementId ou candidatId.");
        }

        if (deplouillementId != null) {
            Deplouillement deplouillement = deplouillementRepository.findById(deplouillementId).orElseThrow(() ->
                    new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
            );

            electionService.accessElection(
                    deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                    organisation
            );

            return resultatCandidatRepository.findByDeplouillementId(deplouillement)
                    .stream()
                    .filter(r -> candidatId == null || r.getCandidatId().getId().equals(candidatId))
                    .map(resultatCandidatMapper::toDto)
                    .toList();
        }

        Candidat candidat = candidatRepository.findByIdAndStatutNot(candidatId, civix.core.constantes.Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : candidat inexistant.")
        );

        electionService.accessElection(
                candidat.getListeId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return resultatCandidatRepository.findByCandidatId(candidat)
                .stream()
                .map(resultatCandidatMapper::toDto)
                .toList();
    }

//    @Transactional
//    public ResultatCandidatDto.ResultatCandidatRB create(ResultatCandidatDto.ResultatCandidatCreatePB resultatCandidatCreatePB,
//                                                         UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        Deplouillement deplouillement = deplouillementRepository.findById(resultatCandidatCreatePB.deplouillementId()).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : dépouillement inexistant.")
//        );
//
//        Candidat candidat = candidatRepository.findByIdAndStatutNot(resultatCandidatCreatePB.candidatId(), civix.core.constantes.Status.DELETED).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : candidat inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                deplouillement.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        validateSameScrutin(deplouillement, candidat);
//        validatePourcentage(resultatCandidatCreatePB.pourcentage());
//
//        if (resultatCandidatRepository.findByCandidatIdAndDeplouillementId(candidat, deplouillement).isPresent()) {
//            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
//                    "Un résultat existe déjà pour ce candidat dans ce dépouillement.");
//        }
//
//        ResultatCandidat resultatCandidat = resultatCandidatMapper.toEntity(resultatCandidatCreatePB);
//        resultatCandidat.setDeplouillementId(deplouillement);
//        resultatCandidat.setCandidatId(candidat);
//        resultatCandidat.setStatut("PROVISIONAL");
//
//        resultatCandidat = resultatCandidatRepository.save(resultatCandidat);
//
//        return resultatCandidatMapper.toDto(resultatCandidat);
//    }
//
//    @Transactional
//    public ResultatCandidatDto.ResultatCandidatRB update(ResultatCandidatDto.ResultatCandidatUpdatePB resultatCandidatUpdatePB,
//                                                         Integer resultatCandidatId,
//                                                         UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        ResultatCandidat resultatCandidat = resultatCandidatRepository.findById(resultatCandidatId).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de candidat inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                resultatCandidat.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        validatePourcentage(resultatCandidatUpdatePB.pourcentage());
//        validateStatut(resultatCandidatUpdatePB.statut());
//
//        resultatCandidat = resultatCandidatMapper.toEntity(resultatCandidatUpdatePB, resultatCandidat);
//        resultatCandidat = resultatCandidatRepository.save(resultatCandidat);
//
//        return resultatCandidatMapper.toDto(resultatCandidat);
//    }
//
//    @Transactional
//    public void delete(Integer resultatCandidatId, UtilisateurDto.UtilisateurReadRB admin) {
//        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
//
//        ResultatCandidat resultatCandidat = resultatCandidatRepository.findById(resultatCandidatId).orElseThrow(() ->
//                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : résultat de candidat inexistant.")
//        );
//
//        electionService.ensureUpdatable(
//                resultatCandidat.getDeplouillementId().getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
//                organisation
//        );
//
//        resultatCandidatRepository.delete(resultatCandidat);
//    }
//
//    private void validateSameScrutin(Deplouillement deplouillement, Candidat candidat) {
//        Integer scrutinDeplouillementId = deplouillement.getUrneId().getTourId().getScrutinId().getId();
//        Integer scrutinCandidatId = candidat.getListeId().getScrutinId().getId();
//
//        if (!scrutinDeplouillementId.equals(scrutinCandidatId)) {
//            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
//                    "Incohérence de rattachement : le candidat et le dépouillement doivent appartenir au même scrutin.");
//        }
//    }
//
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
//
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