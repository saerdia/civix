package civix.identity.presentation.web.resolver;

import civix.core.exception.BusinessException;
import civix.core.model.dto.SessionDto;
import civix.identity.presentation.web.annotation.CurrentSession;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.context.request.NativeWebRequest;

@Component
public class CurrentSessionArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentSession.class)
                && SessionDto.SessionReadRB.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            org.springframework.web.bind.support.WebDataBinderFactory binderFactory
    ) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "UNAUTHORIZED", "Session invalide ou expirée.");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof SessionDto.SessionReadRB session)) {
            throw new BusinessException(401, "UNAUTHORIZED", "Session invalide ou expirée.");
        }

        return session;
    }
}