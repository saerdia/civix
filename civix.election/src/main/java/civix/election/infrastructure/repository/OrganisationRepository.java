/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.election.infrastructure.repository;

import civix.core.model.entities.Organisation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author A1047782
 */
public interface OrganisationRepository extends JpaRepository<Organisation, Integer> {

    Optional<Organisation> findByIdAndStatutNot(Integer id, String statut);

    boolean existsByEmailAndStatutNot(String email, String statut);

    boolean existsByTelephoneAndStatutNot(String telephone, String statut);
}
