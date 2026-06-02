package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.FormationListeDto;
import civix.election.application.services.crud.FormationListeService;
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
@RequestMapping("/api/formations-listes")
@Tag(name = "Affiliation de liste")
public class FormationListeController {

    private final FormationListeService formationListeService;

    public FormationListeController(FormationListeService formationListeService) {
        this.formationListeService = formationListeService;
    }

    @GetMapping("/{formationListeId}")
    public ResponseEntity<ApiResponse<FormationListeDto.FormationListeRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer formationListeId) {

        var result = formationListeService.get(formationListeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FormationListeDto.FormationListeRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer listeId,
            @RequestParam(required = false) Integer formationId) {

        var result = formationListeService.list(listeId, formationId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FormationListeDto.FormationListeRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody FormationListeDto.FormationListeCreatePB dto) {

        var result = formationListeService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{formationListeId}")
    public ResponseEntity<ApiResponse<FormationListeDto.FormationListeRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer formationListeId,
            @Valid @RequestBody FormationListeDto.FormationListeUpdatePB dto) {

        var result = formationListeService.update(dto, formationListeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{formationListeId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer formationListeId) {

        formationListeService.delete(formationListeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le rattachement formation-liste est supprimé avec succès."));
    }
}