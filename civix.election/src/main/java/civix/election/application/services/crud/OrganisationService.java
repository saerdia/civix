/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/Service.java to edit this template
 */
package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Roles;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Utilisateur;
import civix.election.application.dto.OrganisationDto;
import civix.election.application.mappers.OrganisationMapper;
import civix.election.infrastructure.repository.UtilisateurRepository;
import civix.election.infrastructure.repository.OrganisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author A1047782
 */
@Service
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final OrganisationMapper organisationMapper;
    private final UtilisateurRepository utilisateurRepository;

    public OrganisationService(OrganisationRepository organisationRepository, OrganisationMapper organisationMapper, UtilisateurRepository utilisateurRepository) {
        this.organisationRepository = organisationRepository;
        this.organisationMapper = organisationMapper;
        this.utilisateurRepository = utilisateurRepository;
    }

    public OrganisationDto.OrganisationRB get(UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = validateAdminAndGetOrganisation(admin);
        return organisationMapper.toDto(organisation);
    }

    @Transactional
    public OrganisationDto.OrganisationRB create(OrganisationDto.OrganisationCreatePB organisationCreatePB, Integer UtilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findByIdAndStatutNot(UtilisateurId, Status.DELETED).get();
        if (utilisateur.getOrganisationId() != null) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT, "Vous êtes déjà membre d'une organisation, vous ne pouvez pas en crée une autre");
        } else if (organisationRepository.existsByEmailAndStatutNot(organisationCreatePB.email(), Status.DELETED)) {
            throw new BusinessException(409, ErrorCodes.EMAIL_ALREADY_USED, "L'email '" + organisationCreatePB.email() + "' est déjà utilisé.");
        } else if (organisationRepository.existsByTelephoneAndStatutNot(organisationCreatePB.telephone(), Status.DELETED)) {
            throw new BusinessException(409, ErrorCodes.PHONE_ALREADY_USED, "Le numéro de téléphone '" + organisationCreatePB.telephone() + "' est déjà utilisé.");
        }

        Organisation organisation = organisationMapper.toEntity(organisationCreatePB);
        organisation.setStatut(Status.DRAFT);
        organisation = organisationRepository.save(organisation);

        utilisateur.setOrganisationId(organisation);
        utilisateur.setRole(Roles.ORG_ADMIN);
        utilisateurRepository.save(utilisateur);

        return organisationMapper.toDto(organisation);
    }

    public OrganisationDto.OrganisationRB update(OrganisationDto.OrganisationUpdatePB organisationUpdatePB, UtilisateurDto.UtilisateurReadRB admin) {
        Organisation organisation = validateAdminAndGetOrganisation(admin);
        organisationMapper.toEntity(organisationUpdatePB, organisation);
        organisation = organisationRepository.save(organisation);
        return organisationMapper.toDto(organisation);
    }

    public Organisation validateAdminAndGetOrganisation(UtilisateurDto.UtilisateurReadRB admin) {

        Utilisateur adminUser = utilisateurRepository.findByIdAndStatutNot(admin.id(), Status.DELETED).orElseThrow(()
                -> new BusinessException(404, ErrorCodes.INVALID_REFERENCE, "Aucun utilisateur ne correspond à votre demande."));

        Organisation organisation = organisationRepository.findByIdAndStatutNot(adminUser.getOrganisationId().getId(), Status.DELETED).orElseThrow(()
                -> new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Votre compte n'est pas encore rattaché à une organisation."));

        if (!Status.ACTIVE.equals(organisation.getStatut())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Votre organisation n'est pas encore activée.");
        }

        if (!Roles.ORG_ADMIN.equals(adminUser.getRole())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Vous n'avez pas accès à cette fonctionnalité.");
        }

        return organisation;
    }
}
