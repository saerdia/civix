package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.CandidatDto;
import civix.election.application.services.crud.CandidatService;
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
@RequestMapping("/api/candidats")
@Tag(name = "Candidats")
public class CandidatController {

    private final CandidatService candidatService;

    public CandidatController(CandidatService candidatService) {
        this.candidatService = candidatService;
    }

    @GetMapping("/{candidatId}")
    public ResponseEntity<ApiResponse<CandidatDto.CandidatRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer candidatId) {

        var result = candidatService.get(candidatId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidatDto.CandidatRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer listeId,
            @RequestParam(required = false) Integer posteId) {

        var result = candidatService.list(listeId, posteId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CandidatDto.CandidatRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody CandidatDto.CandidatCreatePB dto) {

        var result = candidatService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{candidatId}")
    public ResponseEntity<ApiResponse<CandidatDto.CandidatRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer candidatId,
            @Valid @RequestBody CandidatDto.CandidatUpdatePB dto) {

        var result = candidatService.update(dto, candidatId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{candidatId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer candidatId) {

        candidatService.delete(candidatId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le candidat est supprimé avec succès."));
    }
}