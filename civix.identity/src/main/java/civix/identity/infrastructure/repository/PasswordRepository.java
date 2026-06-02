/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.infrastructure.repository;

import civix.core.model.entities.Password;
import civix.core.model.entities.Utilisateur;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author A1047782
 */
public interface PasswordRepository extends JpaRepository<Password, Integer> {

    Optional<Password> findTopByUtilisateurIdAndRevokedAtIsNullOrderByCreatedAtDesc(Utilisateur utilisateur);

    @Modifying
    @Transactional
    @Query("UPDATE Password p SET p.revokedAt = now() WHERE p.utilisateurId = :utilisateurId")
    void revokePasswordByUserId(@Param("utilisateurId") Utilisateur utilisateurId);

}
