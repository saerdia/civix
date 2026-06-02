package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.EmargementDto;
import civix.election.application.services.crud.EmargementService;
import civix.election.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/emargements")
@Tag(name = "Émargements")
public class EmargementController {

    private final EmargementService emargementService;

    public EmargementController(EmargementService emargementService) {
        this.emargementService = emargementService;
    }

    @GetMapping("/{emargementId}")
    public ResponseEntity<ApiResponse<EmargementDto.EmargementRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer emargementId) {

        var result = emargementService.get(emargementId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmargementDto.EmargementRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer tourId,
            @RequestParam(required = false) Integer electeurId) {

        var result = emargementService.list(tourId, electeurId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<EmargementDto.EmargementRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody EmargementDto.EmargementCreatePB dto) {
//
//        var result = emargementService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @DeleteMapping("/{emargementId}")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer emargementId) {
//
//        emargementService.delete(emargementId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(null, "L'émargement est supprimé avec succès."));
//    }
}