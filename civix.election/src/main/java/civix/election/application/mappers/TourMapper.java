package civix.election.application.mappers;

import civix.core.model.entities.Tour;
import civix.election.application.dto.TourDto;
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
public interface TourMapper {

    @Mapping(target = "scrutinId.id", source = "scrutinId")
    Tour toEntity(TourDto.TourCreatePB dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "scrutinId", ignore = true)
    Tour toEntity(TourDto.TourUpdatePB dto, @MappingTarget Tour entity);

    @Mapping(target = "scrutinId", source = "scrutinId.id")
    TourDto.TourRB toDto(Tour entity);
}