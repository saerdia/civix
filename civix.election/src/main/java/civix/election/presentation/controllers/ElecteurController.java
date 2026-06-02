package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ElecteurDto;
import civix.election.application.services.crud.ElecteurService;
import civix.election.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/electeurs")
@Tag(name = "Électeurs")
public class ElecteurController {

    private final ElecteurService electeurService;

    public ElecteurController(ElecteurService electeurService) {
        this.electeurService = electeurService;
    }

    @GetMapping("/{electeurId}")
    public ResponseEntity<ApiResponse<ElecteurDto.ElecteurRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electeurId) {

        var result = electeurService.get(electeurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ElecteurDto.ElecteurRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer bureauId,
            @RequestParam(required = false) Integer utilisateurId) {

        var result = electeurService.list(bureauId, utilisateurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ElecteurDto.ElecteurRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ElecteurDto.ElecteurCreatePB dto) {

        var result = electeurService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{electeurId}")
    public ResponseEntity<ApiResponse<ElecteurDto.ElecteurRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electeurId,
            @Valid @RequestBody ElecteurDto.ElecteurUpdatePB dto) {

        var result = electeurService.update(dto, electeurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{electeurId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electeurId) {

        electeurService.delete(electeurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "L'électeur est supprimé avec succès."));
    }
}