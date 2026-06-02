package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.services.crud.ElectionService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/elections")
@Tag(name = "Élections")
public class ElectionController {

    private final ElectionService electionService;

    public ElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    @GetMapping("/{electionId}")
    public ResponseEntity<ApiResponse<ElectionDto.ElectionRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electionId) {

        var result = electionService.get(electionId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ElectionDto.ElectionRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session) {

        var result = electionService.list(session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ElectionDto.ElectionRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ElectionDto.ElectionCreatePB dto) {

        var result = electionService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{electionId}")
    public ResponseEntity<ApiResponse<ElectionDto.ElectionRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electionId,
            @Valid @RequestBody ElectionDto.ElectionUpdatePB dto) {

        var result = electionService.update(dto, electionId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{electionId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electionId) {

        electionService.delete(electionId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "L'élection est supprimée avec succès."));
    }
}