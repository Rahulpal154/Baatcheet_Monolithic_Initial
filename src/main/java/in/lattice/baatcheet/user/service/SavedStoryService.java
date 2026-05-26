package in.lattice.baatcheet.user.service;
import in.lattice.baatcheet.user.entity.SavedStoryEntity;
import jakarta.servlet.http.HttpServletRequest;
public interface SavedStoryService {
    SavedStoryEntity associateStoryWithUser(Integer storyId, String token, HttpServletRequest request);
    boolean deleteSavedStories(Integer userId, Integer storyId);
}
