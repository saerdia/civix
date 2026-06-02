package civix.election.application.dto;

public class VoteDto {

    public record VoteCreatePB(
            Integer urneId,
            byte[] encryptedBallot,
            byte[] zkProof,
            byte[] hashIntegrity,
            byte[] ballotHash) {
    }

    public record VoteRB(
            Integer id,
            Integer urneId,
            byte[] encryptedBallot,
            byte[] zkProof,
            byte[] hashIntegrity,
            byte[] ballotHash) {
    }
}