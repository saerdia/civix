package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.BureauDto;
import civix.election.application.services.crud.BureauService;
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
@RequestMapping("/api/bureaux")
@Tag(name = "Bureaux")
public class BureauController {

    private final BureauService bureauService;

    public BureauController(BureauService bureauService) {
        this.bureauService = bureauService;
    }

    @GetMapping("/{bureauId}")
    public ResponseEntity<ApiResponse<BureauDto.BureauRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauId) {

        var result = bureauService.get(bureauId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BureauDto.BureauRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer collegeId,
            @RequestParam(required = false) Integer bureauCentralId) {

        var result = bureauService.list(collegeId, bureauCentralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BureauDto.BureauRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody BureauDto.BureauCreatePB dto) {

        var result = bureauService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{bureauId}")
    public ResponseEntity<ApiResponse<BureauDto.BureauRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauId,
            @Valid @RequestBody BureauDto.BureauUpdatePB dto) {

        var result = bureauService.update(dto, bureauId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{bureauId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauId) {

        bureauService.delete(bureauId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le bureau est supprimé avec succès."));
    }
}