package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.MembreBcvDto;
import civix.election.application.services.crud.MembreBcvService;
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
@RequestMapping("/api/membres-bcv")
@Tag(name = "Membres bureau central")
public class MembreBcvController {

    private final MembreBcvService membreBcvService;

    public MembreBcvController(MembreBcvService membreBcvService) {
        this.membreBcvService = membreBcvService;
    }

    @GetMapping("/{membreBcvId}")
    public ResponseEntity<ApiResponse<MembreBcvDto.MembreBcvRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBcvId) {

        var result = membreBcvService.get(membreBcvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MembreBcvDto.MembreBcvRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer bureauCentralId,
            @RequestParam(required = false) Integer utilisateurId) {

        var result = membreBcvService.list(bureauCentralId, utilisateurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MembreBcvDto.MembreBcvRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody MembreBcvDto.MembreBcvCreatePB dto) {

        var result = membreBcvService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{membreBcvId}")
    public ResponseEntity<ApiResponse<MembreBcvDto.MembreBcvRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBcvId,
            @Valid @RequestBody MembreBcvDto.MembreBcvUpdatePB dto) {

        var result = membreBcvService.update(dto, membreBcvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{membreBcvId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer membreBcvId) {

        membreBcvService.delete(membreBcvId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le membre du bureau central est supprimé avec succès."));
    }
}