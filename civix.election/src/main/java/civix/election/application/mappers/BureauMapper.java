package civix.election.application.mappers;

import civix.core.model.entities.Bureau;
import civix.election.application.dto.BureauDto;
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
public interface BureauMapper {

    @Mapping(target = "collegeId.id", source = "collegeId")
    @Mapping(target = "bureauCentralId.id", source = "bureauCentralId")
    Bureau toEntity(BureauDto.BureauCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "collegeId", ignore = true)
    @Mapping(target = "bureauCentralId", ignore = true)
    Bureau toEntity(BureauDto.BureauUpdatePB dto, @MappingTarget Bureau entity);

    @Mapping(target = "collegeId", source = "collegeId.id")
    @Mapping(target = "bureauCentralId", source = "bureauCentralId.id")
    BureauDto.BureauRB toDto(Bureau entity);
}
