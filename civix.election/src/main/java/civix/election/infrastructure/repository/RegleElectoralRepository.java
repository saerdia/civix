package civix.election.infrastructure.repository;

import civix.core.model.entities.RegleElectoral;
import civix.core.model.entities.Tour;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegleElectoralRepository extends JpaRepository<RegleElectoral, Integer> {

    Optional<RegleElectoral> findByTourId(Tour tour);
}