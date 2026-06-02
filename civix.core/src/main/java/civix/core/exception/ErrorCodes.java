package civix.core.exception;

public final class ErrorCodes {

    private ErrorCodes() {
    }

    public static final String INVALID_STATUS_TRANSITION = "INVALID_STATUS_TRANSITION";
    public static final String ENTITY_NOT_FOUND = "ENTITY_NOT_FOUND";
    public static final String PARENT_STATUS_INCOMPATIBLE = "PARENT_STATUS_INCOMPATIBLE";
    public static final String CHILD_STATUS_INCOMPATIBLE = "CHILD_STATUS_INCOMPATIBLE";
    public static final String CONFIGURATION_INCOMPLETE = "CONFIGURATION_INCOMPLETE";
    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String ELECTION_NOT_ACTIVABLE = "ELECTION_NOT_ACTIVABLE";
    public static final String SCRUTIN_NOT_ACTIVABLE = "SCRUTIN_NOT_ACTIVABLE";
    public static final String TOUR_NOT_ACTIVABLE = "TOUR_NOT_ACTIVABLE";
    public static final String URNE_NOT_OPENABLE = "URNE_NOT_OPENABLE";
    public static final String DEPLOUILLEMENT_NOT_STARTABLE = "DEPLOUILLEMENT_NOT_STARTABLE";
    public static final String OPERATION_NOT_ALLOWED = "OPERATION_NOT_ALLOWED";
    public static final String JUSTIFICATION_REQUIRED = "JUSTIFICATION_REQUIRED";
    public static final String INTEGRITY_CHECK_FAILED = "INTEGRITY_CHECK_FAILED";
    public static final String RESULTS_NOT_VALIDATED = "RESULTS_NOT_VALIDATED";
}
