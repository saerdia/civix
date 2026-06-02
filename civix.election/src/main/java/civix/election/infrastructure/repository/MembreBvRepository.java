package civix.election.infrastructure.repository;

import civix.core.model.entities.Bureau;
import civix.core.model.entities.MembreBv;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreBvRepository extends JpaRepository<MembreBv, Integer> {

    Optional<MembreBv> findByIdAndStatutNot(Integer id, String statut);

    List<MembreBv> findByBureauIdAndStatutNot(Bureau bureau, String statut);

    List<MembreBv> findByUtilisateurIdAndStatutNot(Utilisateur utilisateur, String statut);

    Optional<MembreBv> findByUtilisateurIdAndBureauIdAndRoleAndStatutNot(
            Utilisateur utilisateur,
            Bureau bureau,
            String role,
            String statut
    );

    Optional<MembreBv> findByUtilisateurIdAndBureauIdAndRoleAndIdNotAndStatutNot(
            Utilisateur utilisateur,
            Bureau bureau,
            String role,
            Integer id,
            String statut
    );
}