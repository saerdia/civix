package civix.election.application.mappers;

import civix.core.model.entities.College;
import civix.election.application.dto.CollegeDto;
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
public interface CollegeMapper {

    @Mapping(target = "electionId.id", source = "electionId")
    College toEntity(CollegeDto.CollegeCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "electionId", ignore = true)
    College toEntity(CollegeDto.CollegeUpdatePB dto, @MappingTarget College entity);

    @Mapping(target = "electionId", source = "electionId.id")
    CollegeDto.CollegeRB toDto(College entity);
}