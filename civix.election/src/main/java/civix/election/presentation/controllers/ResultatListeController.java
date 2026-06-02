package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ResultatListeDto;
import civix.election.application.services.crud.ResultatListeService;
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
@RequestMapping("/api/resultats-listes")
@Tag(name = "Résultats des listes")
public class ResultatListeController {

    private final ResultatListeService resultatListeService;

    public ResultatListeController(ResultatListeService resultatListeService) {
        this.resultatListeService = resultatListeService;
    }

    @GetMapping("/{resultatListeId}")
    public ResponseEntity<ApiResponse<ResultatListeDto.ResultatListeRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer resultatListeId) {

        var result = resultatListeService.get(resultatListeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ResultatListeDto.ResultatListeRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer deplouillementId,
            @RequestParam(required = false) Integer listeId) {

        var result = resultatListeService.list(deplouillementId, listeId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<ResultatListeDto.ResultatListeRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody ResultatListeDto.ResultatListeCreatePB dto) {
//
//        var result = resultatListeService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @PutMapping("/{resultatListeId}")
//    public ResponseEntity<ApiResponse<ResultatListeDto.ResultatListeRB>> update(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer resultatListeId,
//            @Valid @RequestBody ResultatListeDto.ResultatListeUpdatePB dto) {
//
//        var result = resultatListeService.update(dto, resultatListeId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @DeleteMapping("/{resultatListeId}")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer resultatListeId) {
//
//        resultatListeService.delete(resultatListeId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(null, "Le résultat de liste est supprimé avec succès."));
//    }
}