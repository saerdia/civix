package civix.election.infrastructure.repository;

import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.College;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BureauCentralRepository extends JpaRepository<BureauCentral, Integer> {

    Optional<BureauCentral> findByIdAndStatutNot(Integer id, String statut);

    List<BureauCentral> findByCollegeIdAndStatutNot(College college, String statut);

    Optional<BureauCentral> findByNomAndCollegeIdAndStatutNot(String nom, College college, String statut);

    Optional<BureauCentral> findByNomAndCollegeIdAndIdNotAndStatutNot(String nom, College college, Integer id, String statut);
}