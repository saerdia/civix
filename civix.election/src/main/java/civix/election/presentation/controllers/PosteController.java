package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.PosteDto;
import civix.election.application.services.crud.PosteService;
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
@RequestMapping("/api/postes")
@Tag(name = "Postes")
public class PosteController {

    private final PosteService posteService;

    public PosteController(PosteService posteService) {
        this.posteService = posteService;
    }

    @GetMapping("/{posteId}")
    public ResponseEntity<ApiResponse<PosteDto.PosteRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer posteId) {

        var result = posteService.get(posteId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PosteDto.PosteRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer scrutinId) {

        var result = posteService.list(scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PosteDto.PosteRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody PosteDto.PosteCreatePB dto) {

        var result = posteService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{posteId}")
    public ResponseEntity<ApiResponse<PosteDto.PosteRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer posteId,
            @Valid @RequestBody PosteDto.PosteUpdatePB dto) {

        var result = posteService.update(dto, posteId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{posteId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer posteId) {

        posteService.delete(posteId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "Le poste est supprimé avec succès."));
    }
}