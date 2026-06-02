package civix.election.infrastructure.repository;

import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.Urne;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeplouillementRepository extends JpaRepository<Deplouillement, Integer> {

    Optional<Deplouillement> findByIdAndStatutNot(Integer id, String statut);

    List<Deplouillement> findByUrneIdAndStatutNot(Urne urne, String statut);

    Optional<Deplouillement> findByUrneIdAndVersionAndStatutNot(Urne urne, Integer version, String statut);

    Optional<Deplouillement> findByUrneIdAndVersionAndIdNotAndStatutNot(Urne urne, Integer version, Integer id, String statut);
}