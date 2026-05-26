package in.lattice.baatcheet.user.controller;

import in.lattice.baatcheet.user.dto.SubmissionAdminDTO;
import in.lattice.baatcheet.user.dto.SubmissionDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AdminUserDetailDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AuthorDetailDTO;
import in.lattice.baatcheet.user.dto.admin.UserListDTO;
import in.lattice.baatcheet.user.dto.response.UsersFeedbackResponseDto;
import in.lattice.baatcheet.user.entity.UserSubmission;
import in.lattice.baatcheet.user.service.TellStoryService;
import in.lattice.baatcheet.user.service.UserService;
import in.lattice.baatcheet.user.service.UsersFeedbackService;
import in.lattice.baatcheet.user.service.account.AuthorDetailService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {
    private final AuthorDetailService authorService;
    private final TellStoryService storyService;
    private final UserService userService;
    private final UsersFeedbackService usersFeedbackService;
    private final ObservationRegistry observationRegistry;
    public AdminController(UserService userService, TellStoryService storyService, AuthorDetailService authorService,
                           UsersFeedbackService usersFeedbackService, ObservationRegistry observationRegistry){
        this.authorService =authorService;
        this.userService = userService;
        this.storyService = storyService;
        this.usersFeedbackService = usersFeedbackService;
        this.observationRegistry = observationRegistry;
    }

    @GetMapping("/users/{userId}/stories")
    public ResponseEntity<Object> getUserDetail(@PathVariable int userId){
        Observation observation = Observation.createNotStarted("FetchUserDetailForAdmin", observationRegistry);
        return observation.observe(() -> {
            try {
                AdminUserDetailDTO userDetailDTO = authorService.userDetail(userId);
                return ResponseEntity.ok().body(userDetailDTO);
            } catch (EntityNotFoundException e) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "User not exist");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        });
    }
    @GetMapping("/authors/{authorId}/metrics")
    public AuthorDetailDTO getAuthorDetail(@RequestHeader("Authorization") String token, @PathVariable int authorId){
        Observation observation = Observation.createNotStarted("FetchAuthorDetail", observationRegistry);
        return observation.observe(() -> {
            return authorService.authorDetail(authorId, token);
        });
    }
    @GetMapping("/submission/{submissionId}")
    public SubmissionDTO getSubmissionById(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int submissionId, HttpServletRequest request) {
        Observation observation = Observation.createNotStarted("FetchSubmission", observationRegistry);
        return observation.observe(() -> storyService.getSubmissionById(submissionId, token, request));
    }
    @PatchMapping("/{submissionId}/status")
    public ResponseEntity<String> updateSubmissionStatus(
            @PathVariable int submissionId,
            @RequestBody UserSubmission updateStatusRequest) {
        Observation observation = Observation.createNotStarted("UpdateSubmissionStatus", observationRegistry);
        return observation.observe(() -> {
            try {
                storyService.updateStatus(submissionId, updateStatusRequest.getStatus());
                return new ResponseEntity<>("Status updated successfully", HttpStatus.OK);
            } catch (EntityNotFoundException e) {
                return new ResponseEntity<>("Submission not found", HttpStatus.NOT_FOUND);
            } catch (Exception e) {
                return new ResponseEntity<>("Failed to update status", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        });
    }
    @GetMapping("/submission")
    public List<SubmissionAdminDTO> getAllSubmissionForAdmin(@RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("FetchAllSubmission", observationRegistry);
        return observation.observe(() -> this.storyService.getAllSubmissionForAdmin(token));
    }
    @GetMapping("/users")
    public List<UserListDTO> getAllUsers() {
        Observation observation = Observation.createNotStarted("FetchUserList", observationRegistry);
        return observation.observe(() -> {
            List<UserListDTO> userEntity1;
            try {
                userEntity1 = authorService.getUserList();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return ResponseEntity.status(HttpStatus.OK).body(userEntity1).getBody();
        });
    }

    @PatchMapping("/participantStatus/{userId}")
    public ResponseEntity<Map<String, String>> updateUserParticipantStatusHandler(@PathVariable int userId,
                                                                           @RequestParam("isParticipant") boolean isParticipant){
        Observation observation = Observation.createNotStarted("UpdateUserParticipantStatus", observationRegistry);
        return observation.observe(() -> userService.updateUserParticipantStatus(userId, isParticipant));
    }

    //https://github.com/LatticeInnovations/baatcheet-main/issues/752
    @GetMapping(value = "/allFeedback")
    public ResponseEntity<List<UsersFeedbackResponseDto>> getAllUsersFeedback(){
        Observation observation = Observation.createNotStarted("FetchAllFeedback", observationRegistry);
        return observation.observe(usersFeedbackService::allUsersFeedbackList);
    }

    @GetMapping(value = "/allFeedback/{userId}")
    public ResponseEntity<List<UsersFeedbackResponseDto>> getFeedbackByUserId(@PathVariable int userId){
        Observation observation = Observation.createNotStarted("FetchUserSpecificFeedback", observationRegistry);
        return observation.observe(() -> usersFeedbackService.feedbackByUserIdList(userId));
    }

    @GetMapping("/downloadReport")
    public ResponseEntity<byte[]> downloadExcel() {
        Observation observation = Observation.createNotStarted("DownloadUserData", observationRegistry);
        return observation.observe(userService::downloadAllUserData);
    }

}