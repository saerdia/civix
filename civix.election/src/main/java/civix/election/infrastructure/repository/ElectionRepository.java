package civix.election.infrastructure.repository;

import civix.core.model.entities.Election;
import civix.core.model.entities.Organisation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<Election, Integer> {

    Optional<Election> findByIdAndStatutNot(Integer id, String statut);

    List<Election> findByOrganisationIdAndStatutNot(Organisation organisation, String statut);

    Optional<Election> findByNomAndOrganisationIdAndStatutNot(String nom, Organisation organisation, String statut);

    Optional<Election> findByNomAndOrganisationIdAndIdNotAndStatutNot(String nom, Organisation organisation, Integer id, String statut);
}