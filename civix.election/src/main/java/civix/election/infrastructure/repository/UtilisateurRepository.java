/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.infrastructure.repository;

import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author A1047782
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    Optional<Utilisateur> findByIdAndStatutNot(Integer id, String statut);

    List<Utilisateur> findByOrganisationId(Organisation organisationId);
}
