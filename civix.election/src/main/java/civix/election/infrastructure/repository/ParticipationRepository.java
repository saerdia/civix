package civix.election.infrastructure.repository;

import civix.core.model.entities.Liste;
import civix.core.model.entities.Participation;
import civix.core.model.entities.Tour;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Integer> {

    List<Participation> findByTourId(Tour tour);

    List<Participation> findByListeId(Liste liste);

    Optional<Participation> findByTourIdAndListeId(Tour tour, Liste liste);
}