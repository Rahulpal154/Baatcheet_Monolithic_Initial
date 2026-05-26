package in.lattice.baatcheet.story.service;

import in.lattice.baatcheet.story.dto.*;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDTO;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDetailsDTO;
import in.lattice.baatcheet.story.dto.user.UserStoryDTO;
import in.lattice.baatcheet.story.entity.StoryDetails;
import in.lattice.baatcheet.story.enums.RegionalLanguage;
import in.lattice.baatcheet.story.enums.StoryStatus;
import in.lattice.baatcheet.exception.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface StoryService {
    List<StoryListDTO> getStoryList(String token);

    StoryMetaDTO createStoryMeta(StoryMetaDTO storyMetaDTO, String token);

    StoryMetaDTO getStoryMetaById(int storyId, String token);

    AdminStoryDTO getStoryDetailsForAdmin(int storyId, String token, Integer visitorId);

    ResponseEntity<StoryDetails> addStoryDetails(StoryDetailUpload storyDetails, int storyId);
    UserStoryDTO getStoryDetailsForUser(int storyId, String token, Integer visitorId);

    StoryMetaDTO updateStoryMeta(StoryMetaDTO storyMetaDTO, int storyId, String token);

    ResponseEntity<ApiResponse> updateStatusOfStory(int storyId, StoryStatus storyStatus, String token);

    ResponseEntity<String> updateReadTimeOfStory(int storyId, int readTime);

    AdminStoryDetailsDTO addStoryDetailsForOtherLanguage(int storyDetailsId, RegionalLanguage language);

    ResponseEntity<StoryDetails> updateStoryDetails(StoryDetailUpload storyDetailUpload, int storyId,int storyDetailsId);

    UserReactionDTO addUserReaction(int sectionId, int reactionType, HttpServletRequest request, String token);

    StoryDetails deleteStoryDetails(int storyDetailsId);
    ResponseEntity<Map<String, String>> deleteUserReaction(int sectionId, String token, HttpServletRequest request);

    UserReactionDTO updateUserReaction(int sectionId, int reactionType, HttpServletRequest request, String token);

    StoryMetaDTO deleteStoryMeta(int storyId, String token);

    List<StoryMetaDTO> getStoryMetaList(String token);

    ResponseEntity<List<FeaturedStoryDto>> getFeaturedStoryList(String token);

    ResponseEntity<Map<String, String>> updateFeaturedSequenceOfStory(List<FeaturedStoryDto> featuredStoryDto);

}
