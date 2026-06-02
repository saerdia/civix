/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.identity.infrastructure.repository;

import civix.core.model.entities.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author A1047782
 */
public interface OrganisationRepository extends JpaRepository<Organisation, Integer> {

}
