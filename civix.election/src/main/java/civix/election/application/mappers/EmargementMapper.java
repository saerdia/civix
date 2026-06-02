package civix.election.application.mappers;

import civix.core.model.entities.Emargement;
import civix.election.application.dto.EmargementDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EmargementMapper {

    @Mapping(target = "electeurId.id", source = "electeurId")
    @Mapping(target = "tourId.id", source = "tourId")
    Emargement toEntity(EmargementDto.EmargementCreatePB dto);

    @Mapping(target = "electeurId", source = "electeurId.id")
    @Mapping(target = "tourId", source = "tourId.id")
    EmargementDto.EmargementRB toDto(Emargement entity);
}