package civix.election.application.mappers;

import civix.core.model.entities.Candidat;
import civix.election.application.dto.CandidatDto;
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
public interface CandidatMapper {

    @Mapping(target = "utilisateurId.id", source = "utilisateurId")
    @Mapping(target = "listeId.id", source = "listeId")
    @Mapping(target = "posteId.id", source = "posteId")
    @Mapping(target = "formationId.id", source = "formationId")
    Candidat toEntity(CandidatDto.CandidatCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "utilisateurId", ignore = true)
    @Mapping(target = "listeId", ignore = true)
    @Mapping(target = "posteId", ignore = true)
    @Mapping(target = "formationId", ignore = true)
    Candidat toEntity(CandidatDto.CandidatUpdatePB dto, @MappingTarget Candidat entity);

    @Mapping(target = "utilisateurId", source = "utilisateurId.id")
    @Mapping(target = "listeId", source = "listeId.id")
    @Mapping(target = "posteId", source = "posteId.id")
    @Mapping(target = "formationId", source = "formationId.id")
    CandidatDto.CandidatRB toDto(Candidat entity);
}
