package civix.election.application.mappers;

import civix.core.model.entities.BureauCentral;
import civix.election.application.dto.BureauCentralDto;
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
public interface BureauCentralMapper {

    @Mapping(target = "collegeId.id", source = "collegeId")
    BureauCentral toEntity(BureauCentralDto.BureauCentralCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    BureauCentral toEntity(BureauCentralDto.BureauCentralUpdatePB dto, @MappingTarget BureauCentral entity);

    @Mapping(target = "collegeId", source = "collegeId.id")
    BureauCentralDto.BureauCentralRB toDto(BureauCentral entity);
}