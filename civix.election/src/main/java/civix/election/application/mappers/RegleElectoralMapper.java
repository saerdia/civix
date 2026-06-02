package civix.election.application.mappers;

import civix.core.model.entities.RegleElectoral;
import civix.election.application.dto.RegleElectoralDto;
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
public interface RegleElectoralMapper {

    @Mapping(target = "tourId.id", source = "tourId")
    RegleElectoral toEntity(RegleElectoralDto.RegleElectoralCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "tourId", ignore = true)
    RegleElectoral toEntity(RegleElectoralDto.RegleElectoralUpdatePB dto, @MappingTarget RegleElectoral entity);

    @Mapping(target = "tourId", source = "tourId.id")
    RegleElectoralDto.RegleElectoralRB toDto(RegleElectoral entity);
}