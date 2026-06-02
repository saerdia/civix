package civix.election.infrastructure.repository;

import civix.core.model.entities.Electeur;
import civix.core.model.entities.Emargement;
import civix.core.model.entities.Tour;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmargementRepository extends JpaRepository<Emargement, Integer> {

    List<Emargement> findByTourId(Tour tour);

    List<Emargement> findByElecteurId(Electeur electeur);

    Optional<Emargement> findByElecteurIdAndTourId(Electeur electeur, Tour tour);
}