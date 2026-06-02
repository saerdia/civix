/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.mappers;

import civix.core.model.entities.Organisation;
import civix.election.application.dto.OrganisationDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 *
 * @author A1047782
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrganisationMapper {

    Organisation toEntity(OrganisationDto.OrganisationCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toEntity(OrganisationDto.OrganisationUpdatePB dto, @MappingTarget Organisation entity);

    OrganisationDto.OrganisationRB toDto(Organisation entity);
}
