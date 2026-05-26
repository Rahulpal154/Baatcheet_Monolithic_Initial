package in.lattice.baatcheet.story.controller;

import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.story.addingstories.TFIDFProcessor;
import in.lattice.baatcheet.story.dto.*;
import in.lattice.baatcheet.story.enums.StoryStatus;
import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.story.service.CardService;
import in.lattice.baatcheet.story.service.StoryService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stories")
@CrossOrigin
public class StoryController {

    private final StoryService storyService;
    private final CardService cardService;
    private final ObservationRegistry observationRegistry;
    private final TFIDFProcessor tfidfProcessor;
    public StoryController(StoryService storyService, CardService cardService, ObservationRegistry observationRegistry,
                           TFIDFProcessor tfidfProcessor){
        this.storyService = storyService;
        this.cardService = cardService;
        this.observationRegistry = observationRegistry;
        this.tfidfProcessor = tfidfProcessor;
    }

    @PostMapping
    @Operation(summary = "create story meta data")
    public ResponseEntity<StoryMetaDTO> createStoryMeta(@RequestHeader("Authorization") String token, @Valid @RequestBody StoryMetaDTO storyMetaDTO){
        Observation observation = Observation.createNotStarted("CreateStoryMeta", observationRegistry);
        return observation.observe(() -> {
            StoryMetaDTO storyMetaDTO1 = storyService.createStoryMeta(storyMetaDTO, token);
            if (storyMetaDTO1 != null)
                return ResponseEntity.status(HttpStatus.CREATED).body(storyMetaDTO1);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        });
        
    }
    //update story meta
    @PutMapping("/{storyId}")
    @Operation(summary = "update story meta data")
    public ResponseEntity<StoryMetaDTO> updateStoryMeta(@RequestHeader("Authorization") String token, @Valid @RequestBody StoryMetaDTO storyMetaDTO, @PathVariable int storyId){
        Observation observation = Observation.createNotStarted("UpdateStoryMeta", observationRegistry);
        return observation.observe(() -> {
            StoryMetaDTO storyMetaDTO1 = storyService.updateStoryMeta(storyMetaDTO, storyId, token);
            return ResponseEntity.status(HttpStatus.OK).body(storyMetaDTO1);
        });
    }
    @GetMapping
    @Operation(summary = "Get story list")
    public ResponseEntity<List<StoryListDTO>> getStoryList(@RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String token){
        Observation observation = Observation.createNotStarted("GetStoryList", observationRegistry);
        return observation.observe(() -> {
            List<StoryListDTO> storyList = storyService.getStoryList(token);
            return ResponseEntity.status(HttpStatus.OK).body(storyList);
        });
    }

    @GetMapping("/meta")
    @Operation(summary = "Get story meta list")
    public ResponseEntity<List<StoryMetaDTO>> getStoryMetaList(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token){
        Observation observation = Observation.createNotStarted("GetStoryMetaList", observationRegistry);
        return observation.observe(() -> {
            List<StoryMetaDTO> storyMetaList = storyService.getStoryMetaList(token);
            return ResponseEntity.status(HttpStatus.OK).body(storyMetaList);
        });
    }

    @DeleteMapping("/{storyId}")
    @Operation(summary = "Delete story meta by id")
    public ResponseEntity<StoryMetaDTO> deleteStoryMeta(@RequestHeader("Authorization") String token, @PathVariable int storyId){
        Observation observation = Observation.createNotStarted("DeleteStoryMetaById", observationRegistry);
        return observation.observe(() -> {
            StoryMetaDTO story = storyService.deleteStoryMeta(storyId, token);
            return ResponseEntity.status(HttpStatus.OK).body(story);
        });
    }

    @GetMapping("/{storyId}")
    @Operation(summary = "Get story meta data")
    public ResponseEntity<StoryMetaDTO> getStoryMeta(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token, @PathVariable int storyId){
        Observation observation = Observation.createNotStarted("GetStoryMetaById", observationRegistry);
        return observation.observe(() -> {
            StoryMetaDTO storyMetaDTO = storyService.getStoryMetaById(storyId, token);
            return ResponseEntity.status(HttpStatus.OK).body(storyMetaDTO);
        });
    }
    ResponseEntity<ApiResponse> storyStatusUpdate;
    @PutMapping("/status/{storyId}/{status}")
    @Operation(summary = "Update story status with DRAFT,PENDING etc.")
    public ResponseEntity<ApiResponse> updateStatus(@PathVariable int storyId, @PathVariable("status")StoryStatus storyStatus, @RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("UpdateStoryStatus", observationRegistry);
        return observation.observe(() -> {
            storyStatusUpdate = storyService.updateStatusOfStory(storyId, storyStatus, token);
            tfidfProcessor.processStoryTFIDF();
            return storyStatusUpdate;
        });

    }

    @PutMapping("/readtime/{storyId}/{readTime}")
    @Operation(summary = "update readtime of a story")
    public ResponseEntity<String> updateReadTime(@PathVariable int storyId, @PathVariable int readTime){
        Observation observation = Observation.createNotStarted("UpdateReadTime", observationRegistry);
        return observation.observe(() -> storyService.updateReadTimeOfStory(storyId, readTime));
    }

    @PostMapping("/react/{sectionId}/{reactionType}")
    @Operation(summary = "react to a story section")
    public ResponseEntity<Object> reactToStory(
            @PathVariable int sectionId,@PathVariable int reactionType, HttpServletRequest request, @RequestHeader("Authorization") String token){
        Observation observation = Observation.createNotStarted("ReactOnStorySection", observationRegistry);
        return observation.observe(() -> {
            try {
                UserReactionDTO reaction = storyService.addUserReaction(sectionId, reactionType, request, token);
                return ResponseEntity.status(HttpStatus.CREATED).body(reaction);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorMessage.VISITOR_CANNOT_ACCESS_THIS_FEATURE);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    @PutMapping("/react/{sectionId}/{reactionType}")
    @Operation(summary = "update user reaction for a section")
    public ResponseEntity<Object> updateUserReaction(
            @PathVariable int sectionId,@PathVariable int reactionType, HttpServletRequest request, @RequestHeader("Authorization") String token){
        Observation observation = Observation.createNotStarted("UpdateReaction", observationRegistry);
        return observation.observe(() -> {
            try {
                UserReactionDTO reaction = storyService.updateUserReaction(sectionId, reactionType, request, token);
                return ResponseEntity.status(HttpStatus.OK).body(reaction);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorMessage.VISITOR_CANNOT_ACCESS_THIS_FEATURE);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    //to get all the saved stories by a user
    @GetMapping("/saved")
    @Operation(summary = "Get saved stories of a user")
    public ResponseEntity<Object> getSavedStories(@RequestHeader("Authorization") String token, HttpServletRequest request)
    {
        Observation observation = Observation.createNotStarted("GetSavedStory", observationRegistry);
        return observation.observe(() -> {
            try {
                List<StoryCardDTO> storyCardList = cardService.getSavedStories(token, request);
                return ResponseEntity.status(HttpStatus.OK).body(storyCardList);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorMessage.VISITOR_CANNOT_ACCESS_THIS_FEATURE);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    @GetMapping("/react/{reactionType}")
    @Operation(summary = "Get reacted sections by reactionType")
    public ResponseEntity<Object> getReactedSectionsByReactionType(@RequestHeader("Authorization") String token ,@PathVariable int reactionType, HttpServletRequest request){
        Observation observation = Observation.createNotStarted("GetReactedSection", observationRegistry);
        return observation.observe(() -> {
            try {
                List<SectionDTO> sections = cardService.getReactedSectionsByReactionType(reactionType, token, request);
                return ResponseEntity.status(HttpStatus.OK).body(sections);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorMessage.VISITOR_CANNOT_ACCESS_THIS_FEATURE);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    @DeleteMapping("/react/{sectionId}")
    @Operation(summary = "Delete user reaction from a section")
    public ResponseEntity<?> deleteUserReaction(@RequestHeader("Authorization") String token,@PathVariable int sectionId, HttpServletRequest request){
        Observation observation = Observation.createNotStarted("DeleteReaction", observationRegistry);
        return observation.observe(() -> {
            try {
                return storyService.deleteUserReaction(sectionId, token, request);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorMessage.VISITOR_CANNOT_ACCESS_THIS_FEATURE);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    @GetMapping("/featured")
    public ResponseEntity<List<FeaturedStoryDto>> getFeaturedStory(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token){
        Observation observation = Observation.createNotStarted("GetFeaturedStory", observationRegistry);
        return observation.observe(() -> storyService.getFeaturedStoryList(token));
    }

    @PatchMapping("/featured")
    public ResponseEntity<Map<String, String>> updateFeaturedSequenceOfStory(@RequestBody List<FeaturedStoryDto> featuredStoryDto){
        Observation observation = Observation.createNotStarted("UpdateFeaturedStory", observationRegistry);
        return observation.observe(() -> storyService.updateFeaturedSequenceOfStory(featuredStoryDto));
    }

    @GetMapping("/next")
    public ResponseEntity<?> getNextStoriesList(@RequestHeader(value = "Authorization", required = false) String token, @RequestParam int currentStoryId, HttpServletRequest request, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("GetNextStoryList", observationRegistry);
        return observation.observe(() -> {
            try {
                int offset = 0;
                return cardService.getNextStoryList(currentStoryId, offset, token, request, visitorId);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }


}
