package civix.election.application.mappers;

import civix.core.model.entities.Urne;
import civix.election.application.dto.UrneDto;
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
public interface UrneMapper {

    @Mapping(target = "tourId.id", source = "tourId")
    @Mapping(target = "bureauId.id", source = "bureauId")
    Urne toEntity(UrneDto.UrneCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "voteList", ignore = true)
    @Mapping(target = "deplouillementList", ignore = true)
    @Mapping(target = "bureauId", ignore = true)
    @Mapping(target = "tourId", ignore = true)
    Urne toEntity(UrneDto.UrneUpdatePB dto, @MappingTarget Urne entity);

    @Mapping(target = "tourId", source = "tourId.id")
    @Mapping(target = "bureauId", source = "bureauId.id")
    UrneDto.UrneRB toDto(Urne entity);
}