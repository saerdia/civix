package civix.identity.application.security;

import civix.core.exception.BusinessException;
import civix.core.model.dto.ApiResponse;
import civix.core.model.dto.SessionDto;
import civix.core.utils.HttpUtils;
import civix.identity.application.services.SessionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class BearerAuthenticationFilter extends OncePerRequestFilter {

    private final SessionService sessionService;
    private final ObjectMapper objectMapper;

    public BearerAuthenticationFilter(SessionService sessionService, ObjectMapper objectMapper) {
        this.sessionService = sessionService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/swagger-ui")
                || path.startsWith("/api-docs")
                || path.startsWith("/api/accounts/activation")
                || path.equals("/api/accounts/registration/add-me")
                || path.equals("/api/authentication/login")
                || path.startsWith("/api/passwords");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String rawToken = HttpUtils.extractBearerToken(authorizationHeader);
            SessionDto.SessionReadRB sessionReadRB = sessionService.validateSession(rawToken);

            UsernamePasswordAuthenticationToken authentication
                    = new UsernamePasswordAuthenticationToken(
                            sessionReadRB,
                            null,
                            Collections.emptyList()
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (BusinessException e) {
            SecurityContextHolder.clearContext();
            writeErrorResponse(
                    response,
                    e.getCodeValue(),
                    e.getMessage(),
                    String.valueOf(e.getCode())
            );

        } catch (NoSuchAlgorithmException e) {
            SecurityContextHolder.clearContext();
            writeErrorResponse(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur interne de sécurité",
                    "INTERNAL_SERVER_ERROR"
            );

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            writeErrorResponse(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Session invalide ou expirée",
                    "UNAUTHORIZED"
            );
        }
    }

    private void writeErrorResponse(
            HttpServletResponse response,
            int status,
            String message,
            String code
    ) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                objectMapper.writeValueAsString(ApiResponse.error(message, code))
        );
    }
}