package civix.election.infrastructure.repository;

import civix.core.model.entities.Bureau;
import civix.core.model.entities.Tour;
import civix.core.model.entities.Urne;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UrneRepository extends JpaRepository<Urne, Integer> {

    Optional<Urne> findByIdAndStatutNot(Integer id, String statut);

    List<Urne> findByTourIdAndStatutNot(Tour tour, String statut);

    List<Urne> findByBureauIdAndStatutNot(Bureau bureau, String statut);

    Optional<Urne> findByTourIdAndBureauIdAndStatutNot(Tour tour, Bureau bureau, String statut);

    Optional<Urne> findByCodeAndStatutNot(String code, String statut);

    Optional<Urne> findByCodeAndIdNotAndStatutNot(String code, Integer id, String statut);
}