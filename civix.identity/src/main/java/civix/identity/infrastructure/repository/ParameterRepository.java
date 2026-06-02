/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.infrastructure.repository;

import civix.core.model.entities.Parameter;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author A1047782
 */
public interface ParameterRepository extends JpaRepository<Parameter, Integer> {

    @Query("SELECT p FROM Parameter p WHERE "
            + "(:input1 IS NULL OR p.input1 = :input1) AND "
            + "(:input2 IS NULL OR p.input2 = :input2) AND "
            + "(:input3 IS NULL OR p.input3 = :input3) AND "
            + "(:input4 IS NULL OR p.input4 = :input4) AND "
            + "(:input5 IS NULL OR p.input5 = :input5)")
    Optional<Parameter> findParam(String input1, String input2, String input3, String input4, String input5);
}
