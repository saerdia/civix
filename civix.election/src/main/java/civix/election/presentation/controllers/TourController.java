package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.TourDto;
import civix.election.application.services.crud.TourService;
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
@RequestMapping("/api/tours")
@Tag(name = "Tours")
public class TourController {

    private final TourService tourService;

    public TourController(TourService tourService) {
        this.tourService = tourService;
    }

    @GetMapping("/{tourId}")
    public ResponseEntity<ApiResponse<TourDto.TourRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer tourId) {

        var result = tourService.get(tourId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TourDto.TourRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer scrutinId) {

        var result = tourService.list(scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TourDto.TourRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody TourDto.TourCreatePB dto) {

        var result = tourService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{tourId}")
    public ResponseEntity<ApiResponse<TourDto.TourRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer tourId,
            @Valid @RequestBody TourDto.TourUpdatePB dto) {

        var result = tourService.update(dto, tourId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{tourId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer tourId) {

        tourService.delete(tourId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le tour est supprimé avec succès."));
    }
}