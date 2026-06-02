package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.BureauCentralDto;
import civix.election.application.services.crud.BureauCentralService;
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
@RequestMapping("/api/bureaux-centraux")
@Tag(name = "Bureaux centraux")
public class BureauCentralController {

    private final BureauCentralService bureauCentralService;

    public BureauCentralController(BureauCentralService bureauCentralService) {
        this.bureauCentralService = bureauCentralService;
    }

    @GetMapping("/{bureauCentralId}")
    public ResponseEntity<ApiResponse<BureauCentralDto.BureauCentralRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauCentralId) {

        var result = bureauCentralService.get(bureauCentralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BureauCentralDto.BureauCentralRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer collegeId) {

        var result = bureauCentralService.list(collegeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BureauCentralDto.BureauCentralRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody BureauCentralDto.BureauCentralCreatePB dto) {

        var result = bureauCentralService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{bureauCentralId}")
    public ResponseEntity<ApiResponse<BureauCentralDto.BureauCentralRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauCentralId,
            @Valid @RequestBody BureauCentralDto.BureauCentralUpdatePB dto) {

        var result = bureauCentralService.update(dto, bureauCentralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{bureauCentralId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer bureauCentralId) {

        bureauCentralService.delete(bureauCentralId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le bureau central est supprimé avec succès."));
    }
}