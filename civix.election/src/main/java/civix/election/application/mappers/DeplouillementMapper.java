package civix.election.application.mappers;

import civix.core.model.entities.Deplouillement;
import civix.election.application.dto.DeplouillementDto;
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
public interface DeplouillementMapper {

    @Mapping(target = "urneId.id", source = "urneId")
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "resultatCandidatList", ignore = true)
    @Mapping(target = "resultatListeList", ignore = true)
    Deplouillement toEntity(DeplouillementDto.DeplouillementCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "urneId", ignore = true)
    @Mapping(target = "resultatCandidatList", ignore = true)
    @Mapping(target = "resultatListeList", ignore = true)
    Deplouillement toEntity(DeplouillementDto.DeplouillementUpdatePB dto, @MappingTarget Deplouillement entity);

    @Mapping(target = "urneId", source = "urneId.id")
    DeplouillementDto.DeplouillementRB toDto(Deplouillement entity);
}