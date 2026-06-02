package civix.election.application.mappers;

import civix.core.model.entities.Electeur;
import civix.election.application.dto.ElecteurDto;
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
public interface ElecteurMapper {

    @Mapping(target = "bureauId.id", source = "bureauId")
    @Mapping(target = "utilisateurId.id", source = "utilisateurId")
    Electeur toEntity(ElecteurDto.ElecteurCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "bureauId", ignore = true)
    @Mapping(target = "utilisateurId", ignore = true)
    Electeur toEntity(ElecteurDto.ElecteurUpdatePB dto, @MappingTarget Electeur entity);

    @Mapping(target = "bureauId", source = "bureauId.id")
    @Mapping(target = "utilisateurId", source = "utilisateurId.id")
    ElecteurDto.ElecteurRB toDto(Electeur entity);
}