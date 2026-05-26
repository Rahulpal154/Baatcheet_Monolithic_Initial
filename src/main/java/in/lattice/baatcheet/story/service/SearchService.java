package in.lattice.baatcheet.story.service;

import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;

import java.util.List;
public interface SearchService {
    PaginatedStoryResultDTO getMatchingStory(String query, String token, int pageIndex, Integer visitorId);
}
