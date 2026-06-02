package civix.election.infrastructure.repository;

import civix.core.model.entities.College;
import civix.core.model.entities.Election;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollegeRepository extends JpaRepository<College, Integer> {

    Optional<College> findByIdAndStatutNot(Integer id, String statut);

    List<College> findByElectionIdAndStatutNot(Election election, String statut);

    Optional<College> findByNomAndElectionIdAndStatutNot(String nom, Election election, String statut);

    Optional<College> findByNomAndElectionIdAndIdNotAndStatutNot(String nom, Election election, Integer id, String statut);
}