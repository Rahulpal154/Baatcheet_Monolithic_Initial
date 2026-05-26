package in.lattice.baatcheet.story.controller;

import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDTO;
import in.lattice.baatcheet.story.dto.StoryDetailUpload;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDetailsDTO;
import in.lattice.baatcheet.story.dto.user.UserStoryDTO;
import in.lattice.baatcheet.story.entity.StoryDetails;
import in.lattice.baatcheet.story.enums.RegionalLanguage;
import in.lattice.baatcheet.story.service.StoryService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/story-details")
@CrossOrigin
public class StoryDetailsController {
    private final StoryService storyService;
    private final ObservationRegistry observationRegistry;
    public StoryDetailsController(StoryService storyService, ObservationRegistry observationRegistry){
        this.storyService = storyService;
        this.observationRegistry = observationRegistry;
    }
    @PostMapping("/{storyId}")
    @Operation(summary = "Upload story details api")
    public ResponseEntity<StoryDetails> addStoryDetails(@RequestBody StoryDetailUpload storyDetailUpload, @PathVariable int storyId, @RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("AddStoryDetails", observationRegistry);
        return observation.observe(() -> storyService.addStoryDetails(storyDetailUpload, storyId));
    }

    @PutMapping("/{storyId}/{storyDetailsId}")
    @Operation(summary = "update story details api")
    public ResponseEntity<StoryDetails> updateStoryDetails(@RequestBody StoryDetailUpload storyDetailUpload, @PathVariable int storyId ,@PathVariable int storyDetailsId, @RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("UpdateStoryDetails", observationRegistry);
        return observation.observe(() -> storyService.updateStoryDetails(storyDetailUpload, storyId, storyDetailsId));
    }


    @GetMapping("/{storyId}")
    @Operation(summary = "Get story details for Admin")
    public ResponseEntity<Object> getStoryDetailsForAdmin(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int storyId, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("FetchStoryForAdmin", observationRegistry);
        return observation.observe(() -> {
            try {
                AdminStoryDTO adminStoryDto = storyService.getStoryDetailsForAdmin(storyId, token, visitorId);
                return ResponseEntity.status(HttpStatus.OK).body(adminStoryDto);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception r) {
                Map<String, String> response = new HashMap<>();
                response.put("message", r.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        });
    }

    @GetMapping("/info/{storyId}")
    @Operation(summary = "Get story details for user")
    public ResponseEntity<?> getStoryDetailsForUser(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token, @PathVariable int storyId, @RequestParam(name = "visitorId", required = false) Integer visitorId){
        Observation observation = Observation.createNotStarted("FetchStoryDetails", observationRegistry);
        return observation.observe(() -> {
            try {
                UserStoryDTO userStoryDTO = storyService.getStoryDetailsForUser(storyId, token, visitorId);
                return ResponseEntity.status(HttpStatus.OK).body(userStoryDTO);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }

    @PutMapping("other/{storyDetailsId}")
    @Operation(summary = "add story details for other language")
    public ResponseEntity<AdminStoryDetailsDTO> addStoryDetailsForOtherLanguage(@PathVariable int storyDetailsId, @RequestParam RegionalLanguage language){
        Observation observation = Observation.createNotStarted("AddStoryInOtherLanguage", observationRegistry);
        return observation.observe(() -> {
            AdminStoryDetailsDTO storyDetails = storyService.addStoryDetailsForOtherLanguage(storyDetailsId, language);
            return ResponseEntity.status(HttpStatus.OK).body(storyDetails);
        });
    }

    @DeleteMapping("/{storyDetailsId}")
    @Operation(summary = "delete story details api")
    public ResponseEntity<StoryDetails> deleteStoryDetails(@PathVariable int storyDetailsId){
        Observation observation = Observation.createNotStarted("DeleteStoryDetail", observationRegistry);
        return observation.observe(() -> {
            StoryDetails storyDetails = storyService.deleteStoryDetails(storyDetailsId);
            return ResponseEntity.status(HttpStatus.OK).body(storyDetails);
        });
    }
}
