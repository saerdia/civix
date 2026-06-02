package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Urne;
import civix.core.model.entities.Vote;
import civix.election.application.dto.VoteDto;
import civix.election.application.mappers.VoteMapper;
import civix.election.infrastructure.repository.UrneRepository;
import civix.election.infrastructure.repository.VoteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VoteService {

    private final OrganisationService organisationService;
    private final ElectionService electionService;
    private final VoteRepository voteRepository;
    private final UrneRepository urneRepository;
    private final VoteMapper voteMapper;

    public VoteService(
            OrganisationService organisationService,
            ElectionService electionService,
            VoteRepository voteRepository,
            UrneRepository urneRepository,
            VoteMapper voteMapper) {
        this.organisationService = organisationService;
        this.electionService = electionService;
        this.voteRepository = voteRepository;
        this.urneRepository = urneRepository;
        this.voteMapper = voteMapper;
    }

    public VoteDto.VoteRB get(Integer voteId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Vote vote = voteRepository.findById(voteId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : vote inexistant.")
        );

        electionService.accessElection(
                vote.getUrneId().getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return voteMapper.toDto(vote);
    }

    public List<VoteDto.VoteRB> list(Integer urneId, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(urneId, Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.accessElection(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        return voteRepository.findByUrneId(urne)
                .stream()
                .map(voteMapper::toDto)
                .toList();
    }

    @Transactional
    public VoteDto.VoteRB create(VoteDto.VoteCreatePB voteCreatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);

        Urne urne = urneRepository.findByIdAndStatutNot(voteCreatePB.urneId(), Status.DELETED).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : urne inexistante.")
        );

        electionService.ensureUpdatable(
                urne.getTourId().getScrutinId().getCollegeId().getElectionId().getId(),
                organisation
        );

        validatePayload(voteCreatePB);

        Vote vote = voteMapper.toEntity(voteCreatePB);
        vote.setUrneId(urne);

        vote = voteRepository.save(vote);

        return voteMapper.toDto(vote);
    }

    private void validatePayload(VoteDto.VoteCreatePB voteCreatePB) {
        if (voteCreatePB.urneId() == null) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La référence de l'urne est obligatoire.");
        }

        if (voteCreatePB.encryptedBallot() == null || voteCreatePB.encryptedBallot().length == 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le bulletin chiffré est obligatoire.");
        }

        if (voteCreatePB.zkProof() == null || voteCreatePB.zkProof().length == 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "La preuve ZK est obligatoire.");
        }

        if (voteCreatePB.hashIntegrity() == null || voteCreatePB.hashIntegrity().length == 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le hash d'intégrité est obligatoire.");
        }

        if (voteCreatePB.ballotHash() == null || voteCreatePB.ballotHash().length == 0) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le hash du bulletin est obligatoire.");
        }
    }
}