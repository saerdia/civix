package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.MembreBvDto;
import civix.election.application.services.crud.MembreBvService;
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
@RequestMapping("/api/membres-bv")
@Tag(name = "Membres bureau de vote")
public class MembreBvController {

    private final MembreBvService membreBvService;

    public MembreBvController(MembreBvService membreBvService) {
        this.membreBvService = membreBvService;
    }

    @GetMapping("/{membreBvId}")
    public ResponseEntity<ApiResponse<MembreBvDto.MembreBvRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBvId) {

        var result = membreBvService.get(membreBvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MembreBvDto.MembreBvRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer bureauId,
            @RequestParam(required = false) Integer utilisateurId) {

        var result = membreBvService.list(bureauId, utilisateurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MembreBvDto.MembreBvRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody MembreBvDto.MembreBvCreatePB dto) {

        var result = membreBvService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{membreBvId}")
    public ResponseEntity<ApiResponse<MembreBvDto.MembreBvRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBvId,
            @Valid @RequestBody MembreBvDto.MembreBvUpdatePB dto) {

        var result = membreBvService.update(dto, membreBvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{membreBvId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBvId) {

        membreBvService.delete(membreBvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le membre du bureau de vote est supprimé avec succès."));
    }
}