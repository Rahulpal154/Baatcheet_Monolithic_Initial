package in.lattice.baatcheet.story.controller;

import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.story.addingstories.TFIDFProcessor;
import in.lattice.baatcheet.story.dto.HomeStoryList;
import in.lattice.baatcheet.story.dto.SavedAndReactedDTO;
import in.lattice.baatcheet.story.dto.StoryCardDTO;
import in.lattice.baatcheet.story.dto.filter.FilterDTO;
import in.lattice.baatcheet.story.dto.filter.FilterPayloadDTO;
import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;
import in.lattice.baatcheet.story.service.impl.SearchServiceImpl;
import in.lattice.baatcheet.story.service.impl.filter.FilterServiceImpl;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import in.lattice.baatcheet.story.service.impl.CardServiceImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static in.lattice.baatcheet.constants.ErrorMessage.MESSAGE_VAR;
@RestController
@RequestMapping("/homepage")
@CrossOrigin
public class HomeController {

    private final CardServiceImpl cardService;
    private final ObservationRegistry observationRegistry;
    private final FilterServiceImpl filterService;
    private final SearchServiceImpl searchService;
    private final TFIDFProcessor tfidfProcessor;
    public HomeController(CardServiceImpl cardService, FilterServiceImpl filterService, SearchServiceImpl searchService,
                          ObservationRegistry observationRegistry, TFIDFProcessor tfidfProcessor){
        this.cardService = cardService;
        this.filterService = filterService;
        this.searchService = searchService;
        this.observationRegistry = observationRegistry;
        this.tfidfProcessor = tfidfProcessor;
    }

    @GetMapping("/{pageIndex}")
    @Operation(summary = "Get homepage details")
    public ResponseEntity<?> getHomePageStories(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token, @PathVariable int pageIndex, HttpServletRequest request, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("HomePage", observationRegistry);
        return observation.observe(() -> {
            try {
                HomeStoryList homeStoryList = cardService.getHomeStoryCardList(token, pageIndex, request, visitorId);
//                tfidfProcessor.processStoryTFIDF();
                return ResponseEntity.status(HttpStatus.OK).body(homeStoryList);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
            }
        });
    }
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<?> getStoriesByTagId(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int tagId, @RequestParam(name = "visitorId", required = false) Integer visitorId){
        Observation observation = Observation.start("StoriesByTagId", observationRegistry);
        return observation.observe(() -> {
            try {
                List<StoryCardDTO> homeStoryList = cardService.getStoriesByTagId(tagId, token, visitorId);
                return ResponseEntity.status(HttpStatus.OK).body(homeStoryList);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }


    //to get all the saved and reacted sections by a user
    @GetMapping("/saved")
    @Operation(summary = "Get saved and reacted sections of a user")
    public ResponseEntity<SavedAndReactedDTO> getSavedStoriesAndReactedSections(@RequestHeader("Authorization") String token, HttpServletRequest request)
    {
        Observation observation = Observation.createNotStarted("GetSaveAndReact", observationRegistry);
        return observation.observe(() -> {
            SavedAndReactedDTO savedStoriesAndReactedSections = cardService.getSavedStoriesAndReactedSections(token, request);
            return ResponseEntity.status(HttpStatus.OK).body(savedStoriesAndReactedSections);
        });
    }
    @PostMapping("/{pageIndex}")
    @Operation(summary = "Get filtered stories")
    public ResponseEntity<?> getFilterStory(@RequestHeader(value = "Authorization", required = false) String token, @RequestBody FilterPayloadDTO filterPayload, @PathVariable int pageIndex,HttpServletRequest request, @RequestParam(name = "visitorId", required = false) Integer visitorId){
        Observation observation = Observation.createNotStarted("Filter", observationRegistry);
        return observation.observe(() -> {
            try {
                ResponseEntity<FilterDTO> responseEntity = filterService.getFilteredStory(token, filterPayload, pageIndex, request, visitorId);
                Map<String, String> response = new HashMap<>();
                if (responseEntity != null) {
                    Optional<FilterDTO> body = Optional.ofNullable(responseEntity.getBody());
                    if (body.isPresent()) {
                        if (responseEntity.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                            response.put(MESSAGE_VAR, "No result found");
                            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                        } else if (responseEntity.getStatusCode().equals(HttpStatus.NO_CONTENT)) {
                            response.put(MESSAGE_VAR, "No result found");
                            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
                        }
                    } else {
                        response.put(MESSAGE_VAR, "Error occurred while processing the request");
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                    }
                } else {
                    response.put(MESSAGE_VAR, "Error occurred while processing the request");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
                return responseEntity;
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }
    @GetMapping("/search")
    public ResponseEntity<Object> search(@RequestHeader(value = "Authorization", required = false) String token, @RequestParam(name = "query", required = false) String query, @RequestParam(defaultValue = "0") int pageIndex, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Map<String, Object> response = new HashMap<>();
        Observation observation = Observation.createNotStarted("Search", observationRegistry);
        return observation.observe(() -> {
            try {
                if (token == null && visitorId == null) {
                    response.put(MESSAGE_VAR, "token and visitorId both cannot be null");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                PaginatedStoryResultDTO matchingStories = searchService.getMatchingStory(query, token, pageIndex, visitorId);
                if (query == null || query.trim().isEmpty()) {
                    response.put(MESSAGE_VAR, "Invalid query");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
                if (matchingStories.getSearchResult().isEmpty()) {
                    response.put(MESSAGE_VAR, "Invalid page index or no result found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                return ResponseEntity.status(HttpStatus.OK).body(matchingStories);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }
}
