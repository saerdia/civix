package civix.election.application.mappers;

import civix.core.model.entities.FormationListe;
import civix.election.application.dto.FormationListeDto;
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
public interface FormationListeMapper {

    @Mapping(target = "formationId.id", source = "formationId")
    @Mapping(target = "listeId.id", source = "listeId")
    FormationListe toEntity(FormationListeDto.FormationListeCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "formationId", ignore = true)
    @Mapping(target = "listeId", ignore = true)
    FormationListe toEntity(FormationListeDto.FormationListeUpdatePB dto, @MappingTarget FormationListe entity);

    @Mapping(target = "formationId", source = "formationId.id")
    @Mapping(target = "listeId", source = "listeId.id")
    FormationListeDto.FormationListeRB toDto(FormationListe entity);
}