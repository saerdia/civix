package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ResultatCandidatDto;
import civix.election.application.services.crud.ResultatCandidatService;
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
@RequestMapping("/api/resultats-candidats")
@Tag(name = "Résultats candidats")
public class ResultatCandidatController {

    private final ResultatCandidatService resultatCandidatService;

    public ResultatCandidatController(ResultatCandidatService resultatCandidatService) {
        this.resultatCandidatService = resultatCandidatService;
    }

    @GetMapping("/{resultatCandidatId}")
    public ResponseEntity<ApiResponse<ResultatCandidatDto.ResultatCandidatRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer resultatCandidatId) {

        var result = resultatCandidatService.get(resultatCandidatId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ResultatCandidatDto.ResultatCandidatRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam(required = false) Integer deplouillementId,
            @RequestParam(required = false) Integer candidatId) {

        var result = resultatCandidatService.list(deplouillementId, candidatId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<ResultatCandidatDto.ResultatCandidatRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody ResultatCandidatDto.ResultatCandidatCreatePB dto) {
//
//        var result = resultatCandidatService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @PutMapping("/{resultatCandidatId}")
//    public ResponseEntity<ApiResponse<ResultatCandidatDto.ResultatCandidatRB>> update(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer resultatCandidatId,
//            @Valid @RequestBody ResultatCandidatDto.ResultatCandidatUpdatePB dto) {
//
//        var result = resultatCandidatService.update(dto, resultatCandidatId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @DeleteMapping("/{resultatCandidatId}")
//    public ResponseEntity<ApiResponse<String>> delete(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @PathVariable Integer resultatCandidatId) {
//
//        resultatCandidatService.delete(resultatCandidatId, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(null, "Le résultat de candidat est supprimé avec succès."));
//    }
}