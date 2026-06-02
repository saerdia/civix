package civix.election.infrastructure.repository;

import civix.core.model.entities.BureauCentral;
import civix.core.model.entities.MembreBcv;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreBcvRepository extends JpaRepository<MembreBcv, Integer> {

    Optional<MembreBcv> findByIdAndStatutNot(Integer id, String statut);

    List<MembreBcv> findByBureauCentralIdAndStatutNot(BureauCentral bureauCentral, String statut);

    List<MembreBcv> findByUtilisateurIdAndStatutNot(Utilisateur utilisateur, String statut);

    Optional<MembreBcv> findByUtilisateurIdAndBureauCentralIdAndRoleAndStatutNot(
            Utilisateur utilisateur,
            BureauCentral bureauCentral,
            String role,
            String statut
    );

    Optional<MembreBcv> findByUtilisateurIdAndBureauCentralIdAndRoleAndIdNotAndStatutNot(
            Utilisateur utilisateur,
            BureauCentral bureauCentral,
            String role,
            Integer id,
            String statut
    );
}