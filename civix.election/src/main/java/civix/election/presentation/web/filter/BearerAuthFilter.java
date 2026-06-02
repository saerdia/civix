/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.presentation.web.filter;

import civix.election.application.services.crud.SessionValidationService;
import feign.FeignException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 *
 * @author A1047782
 */
/**
 * Filtre de sécurité Bearer Auth. Récupère la session depuis le token et la met
 * dans la requête. Ignore Swagger/OpenAPI pour le dev.
 */
@Component
public class BearerAuthFilter extends OncePerRequestFilter {

    private final SessionValidationService sessionValidationService;
    public static final String CURRENT_SESSION_ATTR = "CURRENT_SESSION";

    public BearerAuthFilter(SessionValidationService sessionValidationService) {
        this.sessionValidationService = sessionValidationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.startsWith("/swagger-ui") || path.startsWith("/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Récupérer le header Authorization pour les autres endpoints
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Authorization header missing or invalid");
            return;
        }

        try {
            var session = sessionValidationService.validate(header);
            request.setAttribute(CURRENT_SESSION_ATTR, session);
        } catch (NoSuchAlgorithmException ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Erreur lors de la validation du token : " + ex.getMessage());
            Logger.getLogger(BearerAuthFilter.class.getName()).log(Level.SEVERE, null, ex);
            return;
        } catch (FeignException  ex) {
            String responseBody = ex.contentUTF8();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(responseBody);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
