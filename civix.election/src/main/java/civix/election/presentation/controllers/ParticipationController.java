package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ParticipationDto;
import civix.election.application.services.crud.ParticipationService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/participations")
@Tag(name = "Participations")
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @GetMapping("/{participationId}")
    public ResponseEntity<ApiResponse<ParticipationDto.ParticipationRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer participationId) {

        var result = participationService.get(participationId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ParticipationDto.ParticipationRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer tourId,
            @RequestParam(required = false) Integer listeId) {

        var result = participationService.list(tourId, listeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ParticipationDto.ParticipationRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ParticipationDto.ParticipationCreatePB dto) {

        var result = participationService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{participationId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer participationId) {

        participationService.delete(participationId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "La participation est supprimée avec succès."));
    }
}