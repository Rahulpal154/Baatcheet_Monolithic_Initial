package in.lattice.baatcheet.user.controller;
import in.lattice.baatcheet.common.MyStoryDto;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.user.service.MyStoryService;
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
@RequestMapping("/my-story")
@CrossOrigin
public class MyStoryController {
    private final MyStoryService myStoryService;
    private final ObservationRegistry observationRegistry;
    public MyStoryController(MyStoryService myStoryService, ObservationRegistry observationRegistry){
        this.myStoryService = myStoryService;
        this.observationRegistry = observationRegistry;
    }
    @PostMapping
    @Operation(summary = "Create story")
    public ResponseEntity<Object> createStory(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token, @RequestBody MyStoryDto storyDto, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("AddSubmission", observationRegistry);
        return observation.observe(() -> {
            try {
                return myStoryService.createStory(token, storyDto, visitorId);
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                Map<Object, String> map = new HashMap<>();
                map.put(ErrorMessage.MESSAGE_VAR, e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
            }
        });
    }
    @PutMapping
    @Operation(summary = "Get author detail for my story page")
    public ResponseEntity<Object> updateStory(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String token, @RequestBody MyStoryDto storyDto, @RequestParam(name = "submissionId") Integer submissionId) {
        Observation observation = Observation.createNotStarted("UpdateSubmission", observationRegistry);
        return observation.observe(() -> {
            try {
                return myStoryService.updateStory(token, submissionId, storyDto);
            } catch (Exception e) {
                Map<Object, String> map = new HashMap<>();
                map.put(ErrorMessage.MESSAGE_VAR, e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
            }
        });
    }
}
