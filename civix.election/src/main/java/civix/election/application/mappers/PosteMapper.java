package civix.election.application.mappers;

import civix.core.model.entities.Poste;
import civix.election.application.dto.PosteDto;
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
public interface PosteMapper {

    @Mapping(target = "scrutinId.id", source = "scrutinId")
    Poste toEntity(PosteDto.PosteCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "scrutinId", ignore = true)
    Poste toEntity(PosteDto.PosteUpdatePB dto, @MappingTarget Poste entity);

    @Mapping(target = "scrutinId", source = "scrutinId.id")
    PosteDto.PosteRB toDto(Poste entity);
}