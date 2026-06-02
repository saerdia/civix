package civix.election.application.mappers;

import civix.core.model.entities.Election;
import civix.election.application.dto.ElectionDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ElectionMapper {

    @Mapping(target = "organisationId.id", source = "organisationId")
    @Mapping(target = "typeElectionId.id", source = "typeElectionId")
    Election toEntity(ElectionDto.ElectionCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "organisationId", ignore = true)
    @Mapping(target = "typeElectionId", ignore = true)
    Election toEntity(ElectionDto.ElectionUpdatePB dto, @MappingTarget Election entity);

    @Mapping(target = "organisationId", source = "organisationId.id")
    @Mapping(target = "typeElectionId", source = "typeElectionId.id")
    ElectionDto.ElectionRB toDto(Election entity);
}