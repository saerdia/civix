///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/RestController.java to edit this template
// */
//package civix.election.presentation.controllers;
//
//import civix.core.model.dto.ApiResponse;
//import civix.core.model.dto.SessionDto;
//import civix.core.model.dto.UtilisateurDto;
//import civix.core.model.entities.Utilisateur;
//import civix.election.application.dto.OrganisationDto;
//import civix.election.application.services.OrganisationService;
//import civix.election.application.services.UtilisateurService;
//import civix.election.presentation.web.annotation.CurrentSession;
//import io.swagger.v3.oas.annotations.security.SecurityRequirement;
//import jakarta.validation.Valid;
//import java.util.List;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.bind.annotation.RequestMapping;
//
///**
// *
// * @author A1047782
// */
//@RestController
//@RequestMapping("/api/organisations")
//@SecurityRequirement(name = "bearerAuth")
//public class OrganisationRestController {
//
//    private final OrganisationService organisationService;
//    private final UtilisateurService utilisateurService;
//
//    public OrganisationRestController(OrganisationService organisationService, UtilisateurService utilisateurService) {
//        this.organisationService = organisationService;
//        this.utilisateurService = utilisateurService;
//    }
//
//    @GetMapping("mine")
//    public ResponseEntity<ApiResponse<OrganisationDto.OrganisationRB>> get(
//            @CurrentSession SessionDto.SessionReadRB session) {
//        var result = organisationService.get(session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @PostMapping
//    public ResponseEntity<ApiResponse<OrganisationDto.OrganisationRB>> create(
//            @CurrentSession SessionDto.SessionReadRB session, 
//            @Valid @RequestBody OrganisationDto.OrganisationCreatePB organisationCreatePB) {
//        var result = organisationService.create(organisationCreatePB, session.utilisateur().id());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//
//    @PutMapping("/mine")
//    public ResponseEntity<ApiResponse<OrganisationDto.OrganisationRB>> update(
//            @CurrentSession SessionDto.SessionReadRB session,
//            @Valid @RequestBody OrganisationDto.OrganisationUpdatePB organisationUpdatePB) {
//        var result = organisationService.update(organisationUpdatePB, session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//    
//    @GetMapping("/mine/utilisateurs")
//    public ResponseEntity<ApiResponse<List<UtilisateurDto.UtilisateurReadRB>>> listeLtilisateurs(
//            @CurrentSession SessionDto.SessionReadRB session) {
//        var result = utilisateurService.getUtilisateurs(session.utilisateur());
//        return ResponseEntity.ok(ApiResponse.ok(result));
//    }
//}
