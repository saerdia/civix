/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/RestController.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.core.model.dto.UtilisateurDto;
import civix.core.utils.HttpUtils;
import civix.identity.application.services.AccountRegistrationService;
import civix.identity.presentation.web.annotation.CurrentSession;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author A1047782
 */
@RestController
@RequestMapping("/api/accounts/registration")
public class AccountRegistrationRestController {

    private final AccountRegistrationService accountRegistrationService;

    public AccountRegistrationRestController(AccountRegistrationService accountRegistrationService) {
        this.accountRegistrationService = accountRegistrationService;
    }

    @PostMapping("/add-me")
    public ResponseEntity<ApiResponse<UtilisateurDto.UtilisateurReadRB>> registerMe(@Valid @RequestBody UtilisateurDto.UtilisateurCreateMePB utilisateurCreateMePB) {
        var account = accountRegistrationService.registerMe(utilisateurCreateMePB);
        return ResponseEntity.ok(ApiResponse.ok(account, "Votre compte a bien été créé. Si l’adresse email fournie est valide, un lien d’activation vous a été envoyé. Merci de vérifier votre boîte de réception (et vos courriers indésirables)."));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/add-user")
    public ResponseEntity<ApiResponse<UtilisateurDto.UtilisateurReadRB>> addUser(@CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody UtilisateurDto.UtilisateurCreateUserPB utilisateurCreateUserPB,
            @Parameter(
                    description = "Indique le comportement en cas d’existence d’un compte avec le même email. "
                    + "Si true : le compte existant sera mis à jour, sinon il sera créé s’il n’existe pas. "
                    + "Si false : une erreur sera renvoyée si un compte existe déjà.",
                    required = true
            ) @RequestParam("updateAction") boolean updateAction) throws NoSuchAlgorithmException, JsonProcessingException, Exception {
        var account = accountRegistrationService.addUser(session.utilisateur(), utilisateurCreateUserPB, updateAction);
        return ResponseEntity.ok(ApiResponse.ok(account, "L’opération a été effectuée avec succès."));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping(value = "import-users", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<UtilisateurDto.UtilisateurReadRB>>> registerUserImport(@CurrentSession SessionDto.SessionReadRB session,
            @Parameter(
                    description = "Fichier Excel contenant la liste des utilisateur",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE, schema = @Schema(type = "string", format = "binary"))
            )
            @RequestPart("file") MultipartFile multipartFile,
            @Parameter(
                    description = "Indique le comportement en cas d’existence d’un compte avec le même email. "
                    + "Si true : le compte existant sera mis à jour, sinon il sera créé s’il n’existe pas. "
                    + "Si false : une erreur sera renvoyée si un compte existe déjà.",
                    required = true
            )
            @RequestParam("updateAction") boolean updateAction) throws NoSuchAlgorithmException, Exception {
        var accounts = accountRegistrationService.importUsers(session.utilisateur(), multipartFile, updateAction);
        return ResponseEntity.ok(ApiResponse.ok(accounts, "Les comptes ont bien été créés. Si les adresses email fournies sont valides, des liens d’activation ont été envoyés aux utilisateurs."));
    }
}
