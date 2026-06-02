package civix.election.application.mappers;

import civix.core.model.entities.ResultatCandidat;
import civix.election.application.dto.ResultatCandidatDto;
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
public interface ResultatCandidatMapper {

//    @Mapping(target = "deplouillementId.id", source = "deplouillementId")
//    @Mapping(target = "candidatId.id", source = "candidatId")
//    @Mapping(target = "statut", ignore = true)
//    ResultatCandidat toEntity(ResultatCandidatDto.ResultatCandidatCreatePB dto);
//
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "deplouillementId", ignore = true)
//    @Mapping(target = "candidatId", ignore = true)
//    ResultatCandidat toEntity(ResultatCandidatDto.ResultatCandidatUpdatePB dto, @MappingTarget ResultatCandidat entity);

    @Mapping(target = "deplouillementId", source = "deplouillementId.id")
    @Mapping(target = "candidatId", source = "candidatId.id")
    ResultatCandidatDto.ResultatCandidatRB toDto(ResultatCandidat entity);
}