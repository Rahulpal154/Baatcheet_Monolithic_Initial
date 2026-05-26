package in.lattice.baatcheet.user.service.account;
import in.lattice.baatcheet.user.dto.accountDTO.AccountDTO;
public interface UserStoryInteractionService {
    void markStoryAsReadByUser(int storyId, String token, Integer visitorId);
    AccountDTO getUserAccountStoryDetails(String token);
    int getReadCountForStory(int userId);
    Integer getTotalReflectionCount(int userId);
    int totalReactCount(int userId);
}
