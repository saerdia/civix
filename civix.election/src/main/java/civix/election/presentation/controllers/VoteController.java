package civix.election.presentation.controllers;

import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.election.application.dto.VoteDto;
import civix.election.application.services.crud.VoteService;
import civix.election.presentation.web.annotation.CurrentSession;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/votes")
@Tag(name = "Votes")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @GetMapping("/{voteId}")
    public ResponseEntity<ApiResponse<VoteDto.VoteRB>> get(
            @CurrentSession SessionDto.SessionReadRB session,
            @PathVariable Integer voteId) {

        var result = voteService.get(voteId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VoteDto.VoteRB>>> list(
            @CurrentSession SessionDto.SessionReadRB session,
            @RequestParam Integer urneId) {

        var result = voteService.list(urneId, session.utilisateur());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

//    @PostMapping
//    public ResponseEntity<ApiResponse<VoteDto.VoteRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @RequestBody VoteDto.VoteCreatePB dto) {
//
//        var result = voteService.create(dto, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
}