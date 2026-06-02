package civix.election.application.lifecycle.support;

import civix.core.exception.BusinessException;
import civix.core.exception.ErrorCodes;

public final class LifecycleGuard {

    private LifecycleGuard() {
    }

    public static void require(boolean condition, String code, String message) {
        if (!condition) {
            throw new BusinessException(400, code, message);
        }
    }

    public static <S extends Enum<S>> void requireState(
            S actual,
            S expected,
            String entityName,
            String action
    ) {
        if (actual != expected) {
            throw new BusinessException(
                    400,
                    ErrorCodes.INVALID_STATUS_TRANSITION,
                    String.format(
                            "Transition invalide sur %s : l'action '%s' exige l'état '%s' mais l'état actuel est '%s'.",
                            entityName, action, expected, actual
                    )
            );
        }
    }
}