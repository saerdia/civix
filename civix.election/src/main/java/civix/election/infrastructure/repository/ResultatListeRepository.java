package civix.election.infrastructure.repository;

import civix.core.model.entities.Deplouillement;
import civix.core.model.entities.Liste;
import civix.core.model.entities.ResultatListe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultatListeRepository extends JpaRepository<ResultatListe, Integer> {

    List<ResultatListe> findByDeplouillementId(Deplouillement deplouillement);

    List<ResultatListe> findByListeId(Liste liste);

    Optional<ResultatListe> findByListeIdAndDeplouillementId(Liste liste, Deplouillement deplouillement);

    Optional<ResultatListe> findByListeIdAndDeplouillementIdAndIdNot(Liste liste, Deplouillement deplouillement, Integer id);
}