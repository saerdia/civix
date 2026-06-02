package civix.election.application.mappers;

import civix.core.model.entities.MembreBcv;
import civix.election.application.dto.MembreBcvDto;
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
public interface MembreBcvMapper {

    @Mapping(target = "bureauCentralId.id", source = "bureauCentralId")
    @Mapping(target = "utilisateurId.id", source = "utilisateurId")
    MembreBcv toEntity(MembreBcvDto.MembreBcvCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "bureauCentralId", ignore = true)
    @Mapping(target = "utilisateurId", ignore = true)
    MembreBcv toEntity(MembreBcvDto.MembreBcvUpdatePB dto, @MappingTarget MembreBcv entity);

    @Mapping(target = "bureauCentralId", source = "bureauCentralId.id")
    @Mapping(target = "utilisateurId", source = "utilisateurId.id")
    MembreBcvDto.MembreBcvRB toDto(MembreBcv entity);
}