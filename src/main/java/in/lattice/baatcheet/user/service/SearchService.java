package in.lattice.baatcheet.user.service;
import in.lattice.baatcheet.user.dto.PaginatedStoryResultDTO;

import java.util.List;
public interface SearchService {
    List<String> getMatchingTags(String query);
    PaginatedStoryResultDTO getMatchingStory(String query, String token, int pageIndex);
}
