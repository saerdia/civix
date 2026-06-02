package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.DeplouillementDto;
import civix.election.application.services.crud.DeplouillementService;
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
@RequestMapping("/api/deplouillements")
@Tag(name = "Dépouillements")
public class DeplouillementController {

    private final DeplouillementService deplouillementService;

    public DeplouillementController(DeplouillementService deplouillementService) {
        this.deplouillementService = deplouillementService;
    }

    @GetMapping("/{deplouillementId}")
    public ResponseEntity<ApiResponse<DeplouillementDto.DeplouillementRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer deplouillementId) {

        var result = deplouillementService.get(deplouillementId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DeplouillementDto.DeplouillementRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer urneId) {

        var result = deplouillementService.list(urneId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<DeplouillementDto.DeplouillementRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody DeplouillementDto.DeplouillementCreatePB dto) {
//
//        var result = deplouillementService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @PutMapping("/{deplouillementId}")
//    public ResponseEntity<ApiResponse<DeplouillementDto.DeplouillementRB>> update(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer deplouillementId,
//            @Valid @RequestBody DeplouillementDto.DeplouillementUpdatePB dto) {
//
//        var result = deplouillementService.update(dto, deplouillementId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @DeleteMapping("/{deplouillementId}")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer deplouillementId) {
//
//        deplouillementService.delete(deplouillementId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(null, "Le dépouillement est supprimé avec succès."));
//    }
}