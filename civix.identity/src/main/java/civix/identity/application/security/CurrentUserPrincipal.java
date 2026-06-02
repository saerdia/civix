package civix.identity.application.security;

import java.io.Serializable;

public record CurrentUserPrincipal(
        Integer userId,
        Integer sessionId,
        String email,
        String role,
        Integer organisationId) implements Serializable {

}
