package civix.election.application.services.check;

import civix.election.application.dto.ElectionDto;
import java.util.List;

public abstract class AbstractElectionCheckService {

    protected void addCheck(
            List<ElectionDto.CheckRB> checks,
            String code,
            String label,
            boolean ok,
            String detail
    ) {
        checks.add(new ElectionDto.CheckRB(code, label, ok, detail));
    }

    protected void addIssue(
            List<ElectionDto.IssueRB> issues,
            String severity,
            String code,
            String message,
            String scope,
            Integer entityId
    ) {
        issues.add(new ElectionDto.IssueRB(severity, code, message, scope, entityId));
    }
}