package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.RegleElectoralDto;
import civix.election.application.services.crud.RegleElectoralService;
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
@RequestMapping("/api/regles-electorales")
@Tag(name = "Règles électorales")
public class RegleElectoralController {

    private final RegleElectoralService regleElectoralService;

    public RegleElectoralController(RegleElectoralService regleElectoralService) {
        this.regleElectoralService = regleElectoralService;
    }

    @GetMapping("/{regleElectoralId}")
    public ResponseEntity<ApiResponse<RegleElectoralDto.RegleElectoralRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer regleElectoralId) {

        var result = regleElectoralService.get(regleElectoralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RegleElectoralDto.RegleElectoralRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer tourId) {

        var result = regleElectoralService.list(tourId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RegleElectoralDto.RegleElectoralRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody RegleElectoralDto.RegleElectoralCreatePB dto) {

        var result = regleElectoralService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{regleElectoralId}")
    public ResponseEntity<ApiResponse<RegleElectoralDto.RegleElectoralRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer regleElectoralId,
            @Valid @RequestBody RegleElectoralDto.RegleElectoralUpdatePB dto) {

        var result = regleElectoralService.update(dto, regleElectoralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{regleElectoralId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer regleElectoralId) {

        regleElectoralService.delete(regleElectoralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "La règle électorale est supprimée avec succès."));
    }
}