package civix.election.infrastructure.repository;

import civix.core.model.entities.Formation;
import civix.core.model.entities.FormationListe;
import civix.core.model.entities.Liste;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationListeRepository extends JpaRepository<FormationListe, Integer> {

    List<FormationListe> findByListeId(Liste liste);

    List<FormationListe> findByFormationId(Formation formation);

    Optional<FormationListe> findByFormationIdAndListeId(Formation formation, Liste liste);

    Optional<FormationListe> findByFormationIdAndListeIdAndIdNot(Formation formation, Liste liste, Integer id);

    long countByListeId(Liste liste);
}