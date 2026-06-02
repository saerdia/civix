package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.election.application.dto.FormationDto;
import civix.election.application.services.crud.FormationService;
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
@RequestMapping("/api/formations")
@Tag(name = "Formations")
public class FormationController {

    private final FormationService formationService;

    public FormationController(FormationService formationService) {
        this.formationService = formationService;
    }

    @GetMapping("/{formationId}")
    public ResponseEntity<ApiResponse<FormationDto.FormationRB>> get(
            @PathVariable Integer formationId) {

        var result = formationService.get(formationId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FormationDto.FormationRB>>> list() {
        var result = formationService.list();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FormationDto.FormationRB>> create(
            @Valid @RequestBody FormationDto.FormationCreatePB dto) {

        var result = formationService.create(dto);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{formationId}")
    public ResponseEntity<ApiResponse<FormationDto.FormationRB>> update(
            @PathVariable Integer formationId,
            @Valid @RequestBody FormationDto.FormationUpdatePB dto) {

        var result = formationService.update(dto, formationId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{formationId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @PathVariable Integer formationId) {

        formationService.delete(formationId);
        return ResponseEntity.ok(ApiResponse.ok(null, "La formation est supprimée avec succès."));
    }
}