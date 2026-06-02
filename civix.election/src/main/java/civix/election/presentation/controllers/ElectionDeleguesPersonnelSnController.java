package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.ElectionDto;
import civix.election.application.services.ElectionConfigurationStatusService;
import civix.election.application.services.ElectionDeleguesPersonnelSnInitializationService;
import civix.election.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/elections/delegues-personnel/sn")
@Tag(name = "Élections délégués personel Sénégal")
public class ElectionDeleguesPersonnelSnController {

    private final ElectionDeleguesPersonnelSnInitializationService initializationService;
    private final ElectionConfigurationStatusService electionConfigurationStatusService;

    public ElectionDeleguesPersonnelSnController(ElectionDeleguesPersonnelSnInitializationService initializationService, ElectionConfigurationStatusService electionConfigurationStatusService) {
        this.initializationService = initializationService;
        this.electionConfigurationStatusService = electionConfigurationStatusService;
    }

    

    @PostMapping("/initialize")
    public ResponseEntity<ApiResponse<ElectionDto.DeleguesPersonnelSnInitializeRB>> initialize(
            @CurrentSession SessionDto.SessionReadRB session,
            @Valid @RequestBody ElectionDto.DeleguesPersonnelSnInitializePB payload) {
        var result = initializationService.initialize(payload, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
    

    @PostMapping("/{electionId}/check-status")
    public ResponseEntity<ApiResponse<ElectionDto.ElectionConfigurationStatusRB>> check(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer electionId) {
        var result = electionConfigurationStatusService.getStatus(electionId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
