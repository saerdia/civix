package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.UrneDto;
import civix.election.application.services.crud.UrneService;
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
@RequestMapping("/api/urnes")
@Tag(name = "Urnes")
public class UrneController {

    private final UrneService urneService;

    public UrneController(UrneService urneService) {
        this.urneService = urneService;
    }

    @GetMapping("/{urneId}")
    public ResponseEntity<ApiResponse<UrneDto.UrneRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer urneId) {

        var result = urneService.get(urneId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UrneDto.UrneRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer tourId,
            @RequestParam(required = false) Integer bureauId) {

        var result = urneService.list(tourId, bureauId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<UrneDto.UrneRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody UrneDto.UrneCreatePB dto) {
//
//        var result = urneService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }

//    @PutMapping("/{urneId}")
//    public ResponseEntity<ApiResponse<UrneDto.UrneRB>> update(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer urneId,
//            @Valid @RequestBody UrneDto.UrneUpdatePB dto) {
//
//        var result = urneService.update(dto, urneId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }

//    @DeleteMapping("/{urneId}")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer urneId) {
//
//        urneService.delete(urneId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(null, "L'urne est supprimée avec succès."));
//    }
}