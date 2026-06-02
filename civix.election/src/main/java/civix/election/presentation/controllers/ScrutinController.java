package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ScrutinDto;
import civix.election.application.services.crud.ScrutinService;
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
@RequestMapping("/api/scrutins")
@Tag(name = "Scrutins")
public class ScrutinController {

    private final ScrutinService scrutinService;

    public ScrutinController(ScrutinService scrutinService) {
        this.scrutinService = scrutinService;
    }

    @GetMapping("/{scrutinId}")
    public ResponseEntity<ApiResponse<ScrutinDto.ScrutinRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer scrutinId) {

        var result = scrutinService.get(scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScrutinDto.ScrutinRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer collegeId) {

        var result = scrutinService.list(collegeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScrutinDto.ScrutinRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ScrutinDto.ScrutinCreatePB dto) {

        var result = scrutinService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{scrutinId}")
    public ResponseEntity<ApiResponse<ScrutinDto.ScrutinRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer scrutinId,
            @Valid @RequestBody ScrutinDto.ScrutinUpdatePB dto) {

        var result = scrutinService.update(dto, scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{scrutinId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer scrutinId) {

        scrutinService.delete(scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le scrutin est supprimé avec succès."));
    }
}