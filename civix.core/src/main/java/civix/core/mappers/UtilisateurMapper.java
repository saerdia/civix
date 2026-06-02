/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.mappers;

import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 *
 * @author A1047782
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UtilisateurMapper {

    UtilisateurMapper INSTANCE = Mappers.getMapper(UtilisateurMapper.class);

    Utilisateur toEntity(UtilisateurDto.UtilisateurCreateMePB dto);

    Utilisateur toEntity(UtilisateurDto.UtilisateurCreateUserPB dto);

    @Mappings({
        @Mapping(target = "organisationId", source = "organisationId", qualifiedByName = "orgToId")})
    UtilisateurDto.UtilisateurReadRB toDto(Utilisateur entity);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUtilisateurFromDto(
            UtilisateurDto.UtilisateurCreateUserPB dto,
            @MappingTarget Utilisateur entity
    );

    @Named("orgToId")
    default Integer orgToId(Organisation org) {
        return org == null ? null : org.getId();
    }
}
