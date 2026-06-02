package civix.election.infrastructure.repository;

import civix.core.model.entities.Scrutin;
import civix.core.model.entities.Tour;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourRepository extends JpaRepository<Tour, Integer> {

    Optional<Tour> findByIdAndStatutNot(Integer id, String statut);

    List<Tour> findByScrutinIdAndStatutNot(Scrutin scrutin, String statut);

    Optional<Tour> findByNumeroAndScrutinIdAndStatutNot(Integer numero, Scrutin scrutin, String statut);

    Optional<Tour> findByNumeroAndScrutinIdAndIdNotAndStatutNot(Integer numero, Scrutin scrutin, Integer id, String statut);
}