/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Date;

/**
 *
 * @author A1047782
 */
public class TypeElectionDto {

    public record TypeElectionCreatePB(
            @NotBlank String code,
            @NotBlank String libelle,
            @NotBlank String modeScrutin,
            String description) {

    }

    public record TypeElectionRB(
            Integer id,
            String code,
            String libelle,
            String modeScrutin,
            String description,
            Date createdAt,
            Date updatedAt) {

    }
}
