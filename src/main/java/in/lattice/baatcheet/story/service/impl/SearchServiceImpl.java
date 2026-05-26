package in.lattice.baatcheet.story.service.impl;
import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;
import in.lattice.baatcheet.story.fuzzysearch.FuzzySearch;
import in.lattice.baatcheet.story.service.SearchService;
import in.lattice.baatcheet.story.tfidfsearch.TagTfIdfSearch;
import org.springframework.stereotype.Service;
@Service
public class SearchServiceImpl implements SearchService {
    private final TagTfIdfSearch tagTfIdfSearch;
    public SearchServiceImpl(TagTfIdfSearch tagTfIdfSearch){
        this.tagTfIdfSearch = tagTfIdfSearch;
    }

    @Override
    public PaginatedStoryResultDTO getMatchingStory(String query, String token, int pageIndex, Integer visitorId) {
        return tagTfIdfSearch.getMatchingStory(query,token,pageIndex, visitorId);
    }
}