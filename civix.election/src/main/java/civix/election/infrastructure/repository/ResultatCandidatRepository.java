package civix.election.infrastructure.repository;

import civix.core.model.entities.Candidat;
import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.ResultatCandidat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultatCandidatRepository extends JpaRepository<ResultatCandidat, Integer> {

    List<ResultatCandidat> findByDeplouillementId(Deplouillement deplouillement);

    List<ResultatCandidat> findByCandidatId(Candidat candidat);

    Optional<ResultatCandidat> findByCandidatIdAndDeplouillementId(Candidat candidat, Deplouillement deplouillement);

    Optional<ResultatCandidat> findByCandidatIdAndDeplouillementIdAndIdNot(Candidat candidat, Deplouillement deplouillement, Integer id);
}