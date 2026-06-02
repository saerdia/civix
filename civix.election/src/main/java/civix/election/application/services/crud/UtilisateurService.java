/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/Service.java to edit this template
 */
package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.mappers.UtilisateurMapper;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import civix.election.infrastructure.repository.UtilisateurRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final OrganisationService organisationService;
    private final UtilisateurMapper utilisateurMapper = UtilisateurMapper.INSTANCE;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, OrganisationService organisationService) {
        this.utilisateurRepository = utilisateurRepository;
        this.organisationService = organisationService;
    }
    
    public List<UtilisateurDto.UtilisateurReadRB> getUtilisateurs(UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = organisationService.validateAdminAndGetOrganisation(admin);
        return utilisateurRepository.findByOrganisationId(organisation).stream().map(c -> utilisateurMapper.toDto(c)).toList();
    }
}
