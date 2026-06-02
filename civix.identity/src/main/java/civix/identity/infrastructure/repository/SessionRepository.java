/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.identity.infrastructure.repository;

import civix.core.model.entities.Session;
import civix.core.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author A1047782
 */
public interface SessionRepository extends JpaRepository<Session, Integer> {

    //Optional<Session> findByIdAndRevokedAtIsNull(Integer id);

    Optional<List<Session>> findByUtilisateurIdAndRevokedAtIsNull(Utilisateur utilisateur);
}
