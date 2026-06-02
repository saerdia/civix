package civix.election.infrastructure.repository;

import civix.core.model.entities.Formation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Integer> {

    Optional<Formation> findByNomAndPays(String nom, String pays);

    Optional<Formation> findByNomAndPaysAndIdNot(String nom, String pays, Integer id);
}