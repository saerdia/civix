///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/RestController.java to edit this template
// */
//package civix.election.presentation.controllers;
//
//import civix.core.model.dto.ApiResponse;
//import civix.core.model.dto.SessionDto;
//import civix.election.application.dto.BureauCentralDto;
//import civix.election.application.dto.BureauDto;
//import civix.election.application.dto.CollegeDto;
//import civix.election.application.dto.ElectionDto;
//import civix.election.application.dto.TypeElectionDto;
//import civix.election.application.feign_clients.IdentityFeingClient;
//import civix.election.application.services.BureauCentralService;
//import civix.election.application.services.BureauService;
//import civix.election.application.services.CollegeService;
//import civix.election.application.services.ElectionService;
//import civix.election.application.services.TypeElectionService;
//import io.swagger.v3.oas.annotations.security.SecurityRequirement;
//import jakarta.validation.Valid;
//import jakarta.validation.constraints.NotNull;
//import java.util.List;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestHeader;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
///**
// *
// * @author A1047782
// */
//@RestController
//@RequestMapping("/election")
//public class TypeElectionRestController {
//
//    @Autowired
//    private ElectionService electionService;
//
//    @Autowired
//    private TypeElectionService typeElectionService;
//
//    @Autowired
//    private CollegeService collegeService;
//
//    @Autowired
//    private BureauCentralService bureauCentralService;
//
//    @Autowired
//    private BureauService bureauService;
//
//    @Autowired
//    private IdentityFeingClient identityFeingClient;
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/generic/list")
//    public ResponseEntity<ApiResponse<List<ElectionDto.ElectionRB>>> electionList(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody ElectionDto.ElectionSearchPB electionSearchPB) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var updatedRB = electionService.electionListAll(electionSearchPB, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(updatedRB));
//    }
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/generic/create")
//    public ResponseEntity<ApiResponse<ElectionDto.ElectionRB>> electionCreate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody ElectionDto.ElectionCreatePB electionCreatePB) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var createdRB = electionService.electionCreate(electionCreatePB, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(createdRB, "Opération terminée avec succès"));
//    }
//
////    @SecurityRequirement(name = "bearerAuth")
////    @PostMapping(path = "/generic/update")
////    public ResponseEntity<ApiResponse<ElectionDto.ElectionRB>> electionUpdate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody ElectionDto.ElectionUpdatePB electionCreatePB) throws Exception {
////        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
////        var updatedRB = electionService.electionUpdate(electionCreatePB, sessionReadRB.utilisateur());
////        return ResponseEntity.ok(ApiResponse.ok(updatedRB, "Opération terminée avec succès"));
////    }
////    
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/create")
//    public ResponseEntity<ApiResponse<CollegeDto.CollegeRB>> collegeCreate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody CollegeDto.CollegeCreatePB collegeCreatePB) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var createdRB = collegeService.collegeCreate(collegeCreatePB, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(createdRB, "Opération terminée avec succès"));
//    }
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/list")
//    public ResponseEntity<ApiResponse<List<CollegeDto.CollegeRB>>> collegeList(@RequestHeader("Authorization") String authorizationHeader, @RequestParam("electionId") int electionId) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var listRB = collegeService.collegeListByElection(electionId, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(listRB));
//    }
//
////    @SecurityRequirement(name = "bearerAuth")
////    @PostMapping(path = "/college/update")
////    public ResponseEntity<ApiResponse<CollegeDto.CollegeRB>> collegeUpdate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody CollegeDto.CollegeUpdatePB collegeCreatePB) throws Exception {
////        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
////        var updatedRB = collegeService.collegeUpdate(collegeCreatePB, sessionReadRB.utilisateur());
////        return ResponseEntity.ok(ApiResponse.ok(updatedRB, "Opération terminée avec succès"));
////    }
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/bureauCentral/create")
//    public ResponseEntity<ApiResponse<BureauCentralDto.BureauCentralRB>> bureauCentralCreate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody BureauCentralDto.BureauCentralCreatePB bureauCentralCreatePB) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var createdRB = bureauCentralService.bureauCentralCreate(bureauCentralCreatePB, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(createdRB, "Opération terminée avec succès"));
//    }
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/bureauCentral/list")
//    public ResponseEntity<ApiResponse<List<BureauCentralDto.BureauCentralRB>>> bureauCentralList(@RequestHeader("Authorization") String authorizationHeader, @RequestParam("collegeId") int collegeId) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var listRB = bureauCentralService.bureauCentralList(collegeId, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(listRB));
//    }
//    
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/bureauCentral/bureau/list")
//    public ResponseEntity<ApiResponse<List<BureauDto.BureauRB>>> bureauListByBureauCentral(@RequestHeader("Authorization") String authorizationHeader, @RequestParam("bureauCentralId") Integer bureauCentralId) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var listRB = bureauService.bureauListByBureauCentral(bureauCentralId, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(listRB));
//    }
//
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/bureau/create")
//    public ResponseEntity<ApiResponse<BureauDto.BureauRB>> bureauCreate(@RequestHeader("Authorization") String authorizationHeader, @Valid @RequestBody BureauDto.BureauCreatePB bureauCreatePB) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var createdRB = bureauService.bureauCreate(bureauCreatePB, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(createdRB, "Opération terminée avec succès"));
//    }
//
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping(path = "/college/bureau/list")
//    public ResponseEntity<ApiResponse<List<BureauDto.BureauRB>>> bureauListByCollege(@RequestHeader("Authorization") String authorizationHeader, @RequestParam("collegeId") Integer collegeId) throws Exception {
//        SessionDto.SessionReadRB sessionReadRB = identityFeingClient.validSession(authorizationHeader).getBody().getData();
//        var listRB = bureauService.bureauListByCollege(collegeId, sessionReadRB.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(listRB));
//    }
//
//    @PostMapping(path = "type/create")
//    public ResponseEntity<ApiResponse<TypeElectionDto.TypeElectionRB>> createTypeElection(@Valid @RequestBody TypeElectionDto.TypeElectionCreatePB typeElectionCreatePB) throws Exception {
//        var createdRB = typeElectionService.typeElectionCreate(typeElectionCreatePB);
//        return ResponseEntity.ok(ApiResponse.ok(createdRB, "Opération terminée avec succès"));
//    }
//
//    @PostMapping(path = "type/list")
//    public ResponseEntity<ApiResponse<List<TypeElectionDto.TypeElectionRB>>> listTypeElection() throws Exception {
//        var list = typeElectionService.typeElectionList();
//        return ResponseEntity.ok(ApiResponse.ok(list));
//    }
//}
