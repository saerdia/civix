/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.constantes.Parameters;
import civix.core.constantes.Roles;
import civix.core.constantes.Status;
import civix.core.exception.BusinessException;
import civix.core.mappers.UtilisateurMapper;
import civix.core.model.dto.UtilisateurDto;
import civix.core.model.entities.Organisation;
import civix.core.model.entities.Parameter;
import civix.core.model.entities.Password;
import civix.core.model.entities.Utilisateur;
import civix.core.utils.Excel2CSV;
import civix.core.utils.ExcelImport;
import civix.identity.application.constantes.TokenSingleUse;
import civix.identity.application.constantes.TokenTargetTypes;
import civix.identity.application.constantes.TokenTypes;
import civix.identity.application.security.PasswordHasher;
import civix.identity.infrastructure.repository.OrganisationRepository;
import civix.identity.infrastructure.repository.PasswordRepository;
import civix.identity.infrastructure.repository.UtilisateurRepository;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author A1047782
 */
@Service
public class AccountRegistrationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordRepository passwordRepository;
    private final OrganisationRepository organisationRepository;

    private final TokenService tokenService;
    private final ParameterService parameterService;
    private final EmailService emailService;

    private final PasswordHasher passwordHasher;

    private final UtilisateurMapper utilisateurMapper = UtilisateurMapper.INSTANCE;

    public AccountRegistrationService(UtilisateurRepository utilisateurRepository, PasswordRepository passwordRepository, OrganisationRepository organisationRepository, TokenService tokenService, ParameterService parameterService, EmailService emailService, PasswordHasher passwordHasher) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordRepository = passwordRepository;
        this.organisationRepository = organisationRepository;
        this.tokenService = tokenService;
        this.parameterService = parameterService;
        this.emailService = emailService;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public UtilisateurDto.UtilisateurReadRB registerMe(UtilisateurDto.UtilisateurCreateMePB utilisateurCreateMePB) {
        if (utilisateurRepository.findByEmail(utilisateurCreateMePB.email()).isPresent()) {
            throw new BusinessException(409, ErrorCodes.EMAIL_ALREADY_USED, "L'email '" + utilisateurCreateMePB.email() + "' est déjà utilisé.");
        }
        Utilisateur utilisateur = utilisateurMapper.toEntity(utilisateurCreateMePB);
        utilisateur.setStatut(Status.DRAFT);
        utilisateur.setRole(Roles.ORG_ADMIN);
        utilisateur = utilisateurRepository.save(utilisateur);

        Password password = new Password();
        password.setUtilisateurId(utilisateur);
        password.setPasswordHash(passwordHasher.hash(utilisateurCreateMePB.password()));
        passwordRepository.save(password);

        String rawToken = tokenService.createTokenAndSave(TokenTypes.EMAIL_VALIDATION, TokenTargetTypes.UTILISATEUR, utilisateur.getId(), TokenSingleUse.YES, parameterService.getExpiresAt(Parameters.EMAIL_VALIDATION_EXPIRATION_DELAY));
        emailService.sendEmailValidation(utilisateur.getEmail(), rawToken);
        return utilisateurMapper.toDto(utilisateur);
    }

    //@Transactional
    public UtilisateurDto.UtilisateurReadRB addUser(UtilisateurDto.UtilisateurReadRB admin, UtilisateurDto.UtilisateurCreateUserPB dto, boolean updateAction) {
        Organisation organisation = validateAdmin(admin);
        Utilisateur utilisateur = saveUser(dto, organisation, updateAction);
        return utilisateurMapper.toDto(utilisateur);
    }

    public List<UtilisateurDto.UtilisateurReadRB> importUsers(UtilisateurDto.UtilisateurReadRB admin, MultipartFile multipartFile, boolean updateAction) throws Exception {

        Organisation organisation = validateAdmin(admin);

        File excelFile = File.createTempFile("civix-", ".xlsx");

        try (OutputStream os = new FileOutputStream(excelFile)) {
            os.write(multipartFile.getBytes());
        }

        Excel2CSV converter = new Excel2CSV();
        converter.convertExcelToCSV(excelFile.getAbsolutePath(), "/Temp");
        Map<String, File> sheet2files = converter.getSheet2files();

        String sheetName = "Utilisateurs";
        File csvFile = sheet2files.get(sheetName);

        Parameter parameterHeaders = parameterService.getParam(Parameters.IMPORT_FILE_HEADERS, Parameters.USER_CREATION, null, null, null);
        ExcelImport importService = new ExcelImport();
        List<UtilisateurDto.UtilisateurCreateUserPB> utilisateursDto
                = importService.processSheet(
                        sheetName,
                        csvFile,
                        parameterHeaders.getOutput1(),
                        UtilisateurDto.UtilisateurCreateUserPB.class
                );

        return utilisateursDto.stream()
                .map(dto -> {
                    try {
                        return saveUser(dto, organisation, updateAction);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .map(utilisateurMapper::toDto)
                .toList();
    }

    private Organisation validateAdmin(UtilisateurDto.UtilisateurReadRB admin) {

        Utilisateur adminUser = utilisateurRepository.findById(admin.id())
                .orElseThrow(() -> new BusinessException(404, ErrorCodes.NO_DATA_FOUND, "Aucun utilisateur ne correspond à votre demande."));

        if (adminUser.getOrganisationId() == null) {
            throw new BusinessException(404, ErrorCodes.NO_DATA_FOUND, "Votre compte n'est pas encore rattaché à une organisation.");
        }

        Organisation organisation = organisationRepository.findById(adminUser.getOrganisationId().getId())
                .orElseThrow(() -> new BusinessException(404, ErrorCodes.NO_DATA_FOUND, "Votre compte n'est pas encore rattaché à une organisation."));

        if (!Status.ACTIVE.equals(adminUser.getStatut())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Votre compte administrateur n'est pas encore activé.");
        }

        if (!Status.ACTIVE.equals(organisation.getStatut())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Votre organisation n'est pas encore activée.");
        }

        if (!Roles.ORG_ADMIN.equals(adminUser.getRole())) {
            throw new BusinessException(403, ErrorCodes.NOT_AUTHORIZED, "Vous n'avez pas accès à cette fonctionnalité.");
        }

        return organisation;
    }

    private Utilisateur saveUser(UtilisateurDto.UtilisateurCreateUserPB dto, Organisation organisation, boolean updateAction) {

        Optional<Utilisateur> existingOpt = utilisateurRepository.findByEmail(dto.email());

        // -------- USER EXISTS --------
        if (existingOpt.isPresent()) {

            if (!updateAction) {
                throw new BusinessException(409, ErrorCodes.EMAIL_ALREADY_USED, "L'email '" + dto.email() + "' est déjà utilisé.");
            }

            Utilisateur utilisateur = existingOpt.get();
            Utilisateur before = new Utilisateur();
            BeanUtils.copyProperties(utilisateur, before);

            utilisateurMapper.updateUtilisateurFromDto(dto, utilisateur);

            if (!utilisateurMapper.toDto(before).equals(utilisateurMapper.toDto(utilisateur))) {
                utilisateur = utilisateurRepository.save(utilisateur);
                emailService.sendNotif(utilisateur.getEmail(), "Vos données personnelles ont été mises à jour.");
            }

            return utilisateur;
        }

        // -------- USER DOES NOT EXIST --------
        Utilisateur utilisateur = utilisateurMapper.toEntity(dto);
        utilisateur.setStatut(Status.DRAFT);
        utilisateur.setRole(Roles.STANDARD_USER);
        utilisateur.setOrganisationId(organisation);
        utilisateur = utilisateurRepository.save(utilisateur);

        String rawToken = tokenService.createTokenAndSave(TokenTypes.PASSWORD_RESET, TokenTargetTypes.UTILISATEUR, utilisateur.getId(), TokenSingleUse.YES, null);
        emailService.sendOrganisationMemberAccountValidation(utilisateur.getEmail(), rawToken);
        return utilisateur;
    }
}
