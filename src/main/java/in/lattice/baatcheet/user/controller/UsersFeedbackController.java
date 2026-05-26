package in.lattice.baatcheet.user.controller;

import in.lattice.baatcheet.user.dto.request.UsersFeedbackDto;
import in.lattice.baatcheet.user.dto.response.UsersFeedbackResponseDto;
import in.lattice.baatcheet.user.entity.UsersFeedback;
import in.lattice.baatcheet.user.service.UsersFeedbackService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
@CrossOrigin
public class UsersFeedbackController {

    private final UsersFeedbackService usersFeedbackService;
    private final ObservationRegistry observationRegistry;
    public UsersFeedbackController(UsersFeedbackService usersFeedbackService, ObservationRegistry observationRegistry){
        this.usersFeedbackService = usersFeedbackService;
        this.observationRegistry = observationRegistry;
    }

    @PostMapping
    public ResponseEntity<UsersFeedbackDto> createUserFeedback(@RequestBody UsersFeedback usersFeedbackDto){
        Observation observation = Observation.createNotStarted("AddUserFeedback", observationRegistry);
        return observation.observe(() -> usersFeedbackService.createFeedback(usersFeedbackDto));
    }

    @GetMapping
    public ResponseEntity<List<UsersFeedbackResponseDto>> getAllUsersFeedback(@RequestParam(defaultValue = "10") int pageLimit,
                                                                              @RequestParam(defaultValue = "0") int offset,
                                                                              @RequestParam(required = false) String searchKeyword){
        Observation observation = Observation.createNotStarted("GetAllUserFeedbacks", observationRegistry);
        return observation.observe(() -> usersFeedbackService.getAllUsersFeedbackList(pageLimit, offset, searchKeyword));
    }

    @GetMapping(value = "/{userId}")
    public ResponseEntity<List<UsersFeedbackResponseDto>> getFeedbackByUserId(@PathVariable int userId,
                                                                   @RequestParam(required = false) String searchKeyword,
                                                                   @RequestParam(defaultValue = "10") int pageLimit,
                                                                   @RequestParam(defaultValue = "0") int offset){
        Observation observation = Observation.createNotStarted("FetchFeedbackByUserId", observationRegistry);
        return observation.observe(() -> usersFeedbackService.getFeedbackByUserIdList(userId, pageLimit, offset, searchKeyword));
    }


}
