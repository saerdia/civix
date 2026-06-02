package civix.election.infrastructure.repository;

import civix.core.model.entities.Bureau;
import civix.core.model.entities.Electeur;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElecteurRepository extends JpaRepository<Electeur, Integer> {

    Optional<Electeur> findByIdAndStatutNot(Integer id, String statut);

    List<Electeur> findByBureauIdAndStatutNot(Bureau bureau, String statut);

    List<Electeur> findByUtilisateurIdAndStatutNot(Utilisateur utilisateur, String statut);

    Optional<Electeur> findByBureauIdAndUtilisateurIdAndStatutNot(Bureau bureau, Utilisateur utilisateur, String statut);

    Optional<Electeur> findByNumeroElecteurAndStatutNot(String numeroElecteur, String statut);

    Optional<Electeur> findByNumeroElecteurAndIdNotAndStatutNot(String numeroElecteur, Integer id, String statut);
}