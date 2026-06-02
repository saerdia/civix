package civix.election.application.mappers;

import civix.core.model.entities.MembreBv;
import civix.election.application.dto.MembreBvDto;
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
public interface MembreBvMapper {

    @Mapping(target = "bureauId.id", source = "bureauId")
    @Mapping(target = "utilisateurId.id", source = "utilisateurId")
    MembreBv toEntity(MembreBvDto.MembreBvCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "bureauId", ignore = true)
    @Mapping(target = "utilisateurId", ignore = true)
    MembreBv toEntity(MembreBvDto.MembreBvUpdatePB dto, @MappingTarget MembreBv entity);

    @Mapping(target = "bureauId", source = "bureauId.id")
    @Mapping(target = "utilisateurId", source = "utilisateurId.id")
    MembreBvDto.MembreBvRB toDto(MembreBv entity);
}