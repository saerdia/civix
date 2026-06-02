package civix.election.application.mappers;

import civix.core.model.entities.Liste;
import civix.election.application.dto.ListeDto;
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
public interface ListeMapper {

    @Mapping(target = "scrutinId.id", source = "scrutinId")
    Liste toEntity(ListeDto.ListeCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "scrutinId", ignore = true)
    Liste toEntity(ListeDto.ListeUpdatePB dto, @MappingTarget Liste entity);

    @Mapping(target = "scrutinId", source = "scrutinId.id")
    ListeDto.ListeRB toDto(Liste entity);
}