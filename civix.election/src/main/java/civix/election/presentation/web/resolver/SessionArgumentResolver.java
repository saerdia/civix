/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.presentation.web.resolver;

import civix.core.model.dto.SessionDto;
import civix.election.presentation.web.annotation.CurrentSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 *
 * @author A1047782
 */
/**
 * ArgumentResolver pour injecter automatiquement la session dans les paramètres
 * des méthodes annotées avec @CurrentSession.
 */
@Component
public class SessionArgumentResolver implements HandlerMethodArgumentResolver {

    private static final String CURRENT_SESSION_ATTR = "CURRENT_SESSION";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // Vérifie si le paramètre est annoté @CurrentSession et de type SessionReadRB
        return parameter.hasParameterAnnotation(CurrentSession.class)
                && SessionDto.SessionReadRB.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            org.springframework.web.bind.support.WebDataBinderFactory binderFactory) throws Exception {

        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new IllegalStateException("Impossible de récupérer HttpServletRequest");
        }

        // Récupère la session depuis l'attribut mis par le BearerAuthFilter
        SessionDto.SessionReadRB session = (SessionDto.SessionReadRB) request.getAttribute(CURRENT_SESSION_ATTR);

        if (session == null) {
            // Si la session est absente, on peut lever une exception ou retourner null selon le besoin
            throw new IllegalStateException("Session invalide ou expirée. Veuillez vous reconnecter.");
        }

        return session;
    }
}
