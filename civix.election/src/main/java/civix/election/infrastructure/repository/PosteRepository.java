package civix.election.infrastructure.repository;

import civix.core.model.entities.Poste;
import civix.core.model.entities.Scrutin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PosteRepository extends JpaRepository<Poste, Integer> {

    List<Poste> findByScrutinId(Scrutin scrutin);

    Optional<Poste> findByNomAndScrutinId(String nom, Scrutin scrutin);

    Optional<Poste> findByNomAndScrutinIdAndIdNot(String nom, Scrutin scrutin, Integer id);
}