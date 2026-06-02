package civix.election.infrastructure.repository;

import civix.core.model.entities.Candidat;
import civix.core.model.entities.Liste;
import civix.core.model.entities.Poste;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatRepository extends JpaRepository<Candidat, Integer> {

    Optional<Candidat> findByIdAndStatutNot(Integer id, String statut);

    List<Candidat> findByListeIdAndStatutNot(Liste liste, String statut);

    List<Candidat> findByPosteIdAndStatutNot(Poste poste, String statut);

    List<Candidat> findByUtilisateurIdAndStatutNot(Utilisateur utilisateur, String statut);

    Optional<Candidat> findByUtilisateurIdAndListeIdAndPosteIdAndStatutNot(
            Utilisateur utilisateur,
            Liste liste,
            Poste poste,
            String statut
    );

    Optional<Candidat> findByUtilisateurIdAndListeIdAndPosteIdAndIdNotAndStatutNot(
            Utilisateur utilisateur,
            Liste liste,
            Poste poste,
            Integer id,
            String statut
    );

    Optional<Candidat> findByListeIdAndPosteIdAndOrdreAndStatutNot(
            Liste liste,
            Poste poste,
            Integer ordre,
            String statut
    );

    Optional<Candidat> findByListeIdAndPosteIdAndOrdreAndIdNotAndStatutNot(
            Liste liste,
            Poste poste,
            Integer ordre,
            Integer id,
            String statut
    );
}