package civix.election.application.mappers;

import civix.core.model.entities.Formation;
import civix.election.application.dto.FormationDto;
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
public interface FormationMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Formation toEntity(FormationDto.FormationCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Formation toEntity(FormationDto.FormationUpdatePB dto, @MappingTarget Formation entity);

    FormationDto.FormationRB toDto(Formation entity);
}
