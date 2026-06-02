package civix.identity.application.security;

import civix.core.model.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public RestAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {
        //System.out.println(new ObjectMapper().writeValueAsString(response));
        Object messageAttr = request.getAttribute("auth_error_message");
        Object codeAttr = request.getAttribute("auth_error_code");

        String message = messageAttr != null
                ? messageAttr.toString()
                : "Authentification requise.";

        Object code = codeAttr != null
                ? codeAttr
                : "UNAUTHORIZED";

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        var body = ApiResponse.error(message, code.toString());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}