/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.services.check;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.entities.Election;
import civix.core.model.entities.Organisation;
import civix.election.infrastructure.repository.ElectionRepository;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class ElectionAccessService {

    private final ElectionRepository electionRepository;

    public ElectionAccessService(ElectionRepository electionRepository) {
        this.electionRepository = electionRepository;
    }

    public Election accessElection(Integer electionId, Organisation organisation) {
        Election election = electionRepository.findByIdAndStatutNot(electionId, Status.DELETED).orElseThrow(()
                -> new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : élection inexistante.")
        );

        if (!election.getOrganisationId().getId().equals(organisation.getId())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED,
                    "Accès refusé à cette élection.");
        }

        return election;
    }

    public Election ensureUpdatable(Integer electionId, Organisation organisation) {
        Election election = accessElection(electionId, organisation);

        if (!Status.DRAFT.equals(election.getStatut())) {
            throw new BusinessException(409, ErrorCodes.INVALID_REQUEST,
                    "Cette élection n'est plus modifiable dans son état actuel.");
        }

        return election;
    }
}
