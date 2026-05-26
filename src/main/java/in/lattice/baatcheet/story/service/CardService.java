package in.lattice.baatcheet.story.service;

import in.lattice.baatcheet.story.dto.HomeStoryList;
import in.lattice.baatcheet.story.dto.SavedAndReactedDTO;
import in.lattice.baatcheet.story.dto.SectionDTO;
import in.lattice.baatcheet.story.dto.StoryCardDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface CardService {

    HomeStoryList getHomeStoryCardList(String token,int pageIndex, HttpServletRequest request, Integer visitorId);
    List<StoryCardDTO> getStoryCardListWithPagination(int offset, int pageSize, String token);

    SavedAndReactedDTO getSavedStoriesAndReactedSections(String token, HttpServletRequest request);

    List<StoryCardDTO> getSavedStories(String token, HttpServletRequest request);

    List<SectionDTO> getReactedSectionsByReactionType(int reactionType, String token, HttpServletRequest request);
    List<StoryCardDTO> getStoriesByTagId(int tagId, String token, Integer visitorId);
    ResponseEntity<List<StoryCardDTO>> getNextStoryList(int currentStoryId, int offset, String token, HttpServletRequest request, Integer visitorId);
}
