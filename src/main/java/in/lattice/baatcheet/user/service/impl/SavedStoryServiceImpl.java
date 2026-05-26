package in.lattice.baatcheet.user.service.impl;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.user.entity.SavedStoryEntity;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.exception.DuplicateEntryException;
import in.lattice.baatcheet.user.repository.SavedStoryRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.user.service.SavedStoryService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static in.lattice.baatcheet.constants.ErrorMessage.USER_NOT_FOUND_ERROR;
@Service
public class SavedStoryServiceImpl implements SavedStoryService {
    private final SavedStoryRepository savedStoryRepository;
    private final UserRepository userRepository;
    private final CookieManager cookieManager;
    private final JwtUtil jwtUtil;
    @Autowired
    public SavedStoryServiceImpl(SavedStoryRepository savedStoryRepository,
                            UserRepository userRepository,
                            CookieManager cookieManager, JwtUtil jwtUtil) {
        this.savedStoryRepository = savedStoryRepository;
        this.userRepository = userRepository;
        this.cookieManager = cookieManager;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public SavedStoryEntity associateStoryWithUser(Integer storyId, String token, HttpServletRequest request) {
        String userType = cookieManager.getUserTypeFromCookie(request);
        int userId = Integer.parseInt(jwtUtil.extractUserId(token));
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitors cannot access this feature.");
        }
        SavedStoryEntity savedStory = new SavedStoryEntity();
        Optional<SavedStoryEntity> existingSavedStory = savedStoryRepository.findByUserIdAndStoryId(userId, storyId);
        if (existingSavedStory.isPresent()) {
            throw new DuplicateEntryException("Duplicate entry: Story with ID " + storyId + " is already associated with a user.");
        }
        UserEntity userEntity =getUserOrThrow(userId);
        savedStory.setUserId(userEntity.getUserId());
        savedStory.setStoryId(storyId);
        return savedStoryRepository.save(savedStory);
    }
    private UserEntity getUserOrThrow(int userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
    }
    @Override
    public boolean deleteSavedStories(Integer userId, Integer storyId) {
        Optional<SavedStoryEntity> optionalSavedStoryEntity = savedStoryRepository.findByUserIdAndStoryId(userId, storyId);
        if (optionalSavedStoryEntity.isPresent()) {
            savedStoryRepository.delete(optionalSavedStoryEntity.get());
            return true;
        }
        return false;
    }
}
