package civix.election.application.mappers;

import civix.core.model.entities.ResultatListe;
import civix.election.application.dto.ResultatListeDto;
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
public interface ResultatListeMapper {

//    @Mapping(target = "deplouillementId.id", source = "deplouillementId")
//    @Mapping(target = "listeId.id", source = "listeId")
//    @Mapping(target = "statut", ignore = true)
//    ResultatListe toEntity(ResultatListeDto.ResultatListeCreatePB dto);
//
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "deplouillementId", ignore = true)
//    @Mapping(target = "listeId", ignore = true)
//    ResultatListe toEntity(ResultatListeDto.ResultatListeUpdatePB dto, @MappingTarget ResultatListe entity);

    @Mapping(target = "deplouillementId", source = "deplouillementId.id")
    @Mapping(target = "listeId", source = "listeId.id")
    ResultatListeDto.ResultatListeRB toDto(ResultatListe entity);
}