/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.election.application.mappers;

import civix.core.model.entities.TypeElection;
import civix.election.application.dto.TypeElectionDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 *
 * @author A1047782
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface TypeElectionMapper {

    TypeElection toEntity(TypeElectionDto.TypeElectionCreatePB dto);
    
    TypeElectionDto.TypeElectionRB toDto(TypeElection entity);
}
