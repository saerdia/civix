package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ListeDto;
import civix.election.application.services.crud.ListeService;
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
@RequestMapping("/api/listes")
@Tag(name = "Listes")
public class ListeController {

    private final ListeService listeService;

    public ListeController(ListeService listeService) {
        this.listeService = listeService;
    }

    @GetMapping("/{listeId}")
    public ResponseEntity<ApiResponse<ListeDto.ListeRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer listeId) {

        var result = listeService.get(listeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ListeDto.ListeRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer scrutinId) {

        var result = listeService.list(scrutinId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ListeDto.ListeRB>> create(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ListeDto.ListeCreatePB dto) {

        var result = listeService.create(dto, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{listeId}")
    public ResponseEntity<ApiResponse<ListeDto.ListeRB>> update(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer listeId,
            @Valid @RequestBody ListeDto.ListeUpdatePB dto) {

        var result = listeService.update(dto, listeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{listeId}")
    public ResponseEntity<ApiResponse<String>> delete(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer listeId) {

        listeService.delete(listeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(null, "La liste est supprimée avec succès."));
    }
}