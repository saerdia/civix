package civix.election.infrastructure.repository;

import civix.core.model.entities.Bureau;
import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.College;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BureauRepository extends JpaRepository<Bureau, Integer> {

    Optional<Bureau> findByIdAndStatutNot(Integer id, String statut);

    List<Bureau> findByCollegeIdAndStatutNot(College college, String statut);

    List<Bureau> findByBureauCentralIdAndStatutNot(BureauCentral bureauCentral, String statut);

    List<Bureau> findByCollegeIdAndBureauCentralIdAndStatutNot(College college, BureauCentral bureauCentral, String statut);

    Optional<Bureau> findByNomAndCollegeIdAndStatutNot(String nom, College college, String statut);

    Optional<Bureau> findByNomAndCollegeIdAndIdNotAndStatutNot(String nom, College college, Integer id, String statut);
}