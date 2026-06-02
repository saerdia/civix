package civix.election.infrastructure.repository;

import civix.core.model.entities.Liste;
import civix.core.model.entities.Scrutin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListeRepository extends JpaRepository<Liste, Integer> {

    List<Liste> findByScrutinId(Scrutin scrutin);

    Optional<Liste> findByNomAndScrutinId(String nom, Scrutin scrutin);

    Optional<Liste> findByNomAndScrutinIdAndIdNot(String nom, Scrutin scrutin, Integer id);
}