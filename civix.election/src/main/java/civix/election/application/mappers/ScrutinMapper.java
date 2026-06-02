package civix.election.application.mappers;

import civix.core.model.entities.Scrutin;
import civix.election.application.dto.ScrutinDto;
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
public interface ScrutinMapper {

    @Mapping(target = "collegeId.id", source = "collegeId")
    Scrutin toEntity(ScrutinDto.ScrutinCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "collegeId", ignore = true)
    Scrutin toEntity(ScrutinDto.ScrutinUpdatePB dto, @MappingTarget Scrutin entity);

    @Mapping(target = "collegeId", source = "collegeId.id")
    ScrutinDto.ScrutinRB toDto(Scrutin entity);
}