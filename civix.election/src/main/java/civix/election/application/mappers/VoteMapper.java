package civix.election.application.mappers;

import civix.core.model.entities.Vote;
import civix.election.application.dto.VoteDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface VoteMapper {

    @Mapping(target = "urneId.id", source = "urneId")
    Vote toEntity(VoteDto.VoteCreatePB dto);

    @Mapping(target = "urneId", source = "urneId.id")
    VoteDto.VoteRB toDto(Vote entity);
}