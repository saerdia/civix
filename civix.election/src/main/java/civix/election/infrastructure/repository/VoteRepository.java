package civix.election.infrastructure.repository;

import civix.core.model.entities.Urne;
import civix.core.model.entities.Vote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<Vote, Integer> {

    List<Vote> findByUrneId(Urne urne);
}