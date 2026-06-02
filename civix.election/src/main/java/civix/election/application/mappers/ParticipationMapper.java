package civix.election.application.mappers;

import civix.core.model.entities.Participation;
import civix.election.application.dto.ParticipationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ParticipationMapper {

    @Mapping(target = "tourId.id", source = "tourId")
    @Mapping(target = "listeId.id", source = "listeId")
    Participation toEntity(ParticipationDto.ParticipationCreatePB dto);

    @Mapping(target = "tourId", source = "tourId.id")
    @Mapping(target = "listeId", source = "listeId.id")
    ParticipationDto.ParticipationRB toDto(Participation entity);
}