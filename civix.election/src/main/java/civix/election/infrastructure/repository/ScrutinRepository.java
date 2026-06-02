package civix.election.infrastructure.repository;

import civix.core.model.entities.College;
import civix.core.model.entities.Scrutin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScrutinRepository extends JpaRepository<Scrutin, Integer> {

    Optional<Scrutin> findByIdAndStatutNot(Integer id, String statut);

    List<Scrutin> findByCollegeIdAndStatutNot(College college, String statut);

    Optional<Scrutin> findByNomAndCollegeIdAndStatutNot(String nom, College college, String statut);

    Optional<Scrutin> findByNomAndCollegeIdAndIdNotAndStatutNot(String nom, College college, Integer id, String statut);
}