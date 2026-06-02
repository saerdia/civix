/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.election.infrastructure.repository;

import civix.core.model.entities.TypeElection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author A1047782
 */
public interface TypeElectionRepository extends JpaRepository<TypeElection, Integer> {

    Optional<TypeElection> findByCode(String code);
}
