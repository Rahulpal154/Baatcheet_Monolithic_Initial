package in.lattice.baatcheet.user.controller;

import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.DuplicateEntryException;
import in.lattice.baatcheet.exception.ErrorResponse;
import in.lattice.baatcheet.exception.StoryNotFoundException;
import in.lattice.baatcheet.exception.UserNotFoundException;
import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;
import in.lattice.baatcheet.story.service.SearchService;
import in.lattice.baatcheet.user.dto.*;
import in.lattice.baatcheet.user.dto.accountDTO.AccountDTO;
import in.lattice.baatcheet.user.entity.SavedStoryEntity;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.service.SavedStoryService;
import in.lattice.baatcheet.user.service.TellStoryService;
import in.lattice.baatcheet.user.service.UserService;
import in.lattice.baatcheet.user.service.account.UserStoryInteractionService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final UserService userService;
    private final SavedStoryService savedStoryService;
    private final SearchService dataAccessService;
    private final UserStoryInteractionService interactionService;
    private final TellStoryService storyService;
    private final ObservationRegistry observationRegistry;
    public UserController(SearchService dataAccessService, SavedStoryService savedStoryService,
                          UserService userService, UserStoryInteractionService interactionService, TellStoryService storyService,
                          ObservationRegistry observationRegistry){
        this.dataAccessService = dataAccessService;
        this.savedStoryService = savedStoryService;
        this.userService = userService;
        this.interactionService = interactionService;
        this.storyService =storyService;
        this.observationRegistry = observationRegistry;
    }
    private static final Logger userControllerLogger = LoggerFactory.getLogger(UserController.class);

    @PostMapping("/register")
    public ResponseEntity<Object> createUser(@RequestBody UserEntity userEntity) {
        Observation observation = Observation.createNotStarted("AddUser", observationRegistry);
        return observation.observe(() -> {
            try {
                UserResponseDto responseDto = userService.saveUser(userEntity);
                return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
            } catch (DuplicateEntryException e) {
                ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            } catch (UserNotFoundException e) {
                String error = e.getMessage();
                // Handle UserNotFoundException and return a not found response
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        });
    }

    @GetMapping
    public ResponseEntity<Object> getAllUsers() {
        Observation observation = Observation.createNotStarted("FetchUsers", observationRegistry);
        return observation.observe(() -> {
            List<UserDTO> userEntity = null;
            try {
                userEntity = userService.getAllUsers();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return ResponseEntity.status(HttpStatus.OK).body(userEntity);
        });
    }
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable("userId") Integer userId) throws Exception {
        Observation observation = Observation.createNotStarted("FetchUser", observationRegistry);
        return observation.observe(() -> {
            UserDTO userDTO = null;
            try {
                userDTO = userService.getUserById(userId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return ResponseEntity.status(HttpStatus.OK).body(userDTO);
        });
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Object> updateUser(@RequestHeader("Authorization") String token,
                                        @PathVariable("userId") int userId, @RequestBody UserEntity userEntity) {
        Observation observation = Observation.createNotStarted("UpdateUser", observationRegistry);
        return observation.observe(() -> {
            try {
                UserEntity userEntity1 = userService.updateUser(userEntity, userId, token);
                return ResponseEntity.status(HttpStatus.OK).body(userEntity1);
            } catch (DuplicateEntryException e) {
                String error = e.getMessage();
                // Handle the exception and return a custom error response
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            } catch (Exception e) {
                String error = e.getMessage();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        });
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable("userId") int userId) {
        Observation observation = Observation.createNotStarted("DeleteUser", observationRegistry);
        return observation.observe(() -> {
            Map<String, String> response = new HashMap<>();
            try {
                response = new HashMap<>();
                boolean isDeleted = userService.deleteUser(userId);
                if (isDeleted) {
                    response.put(ErrorMessage.MESSAGE_VAR, "User deleted successfully");
                }
                return ResponseEntity.ok().body(response);
            } catch (Exception e) {
                response.put(ErrorMessage.MESSAGE_VAR, "Internal server error, please try after some time!");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        });
    }

    @PostMapping("/login")
    public ExistingUserDTO checkExistingUser(@RequestBody UserLoginRequestDto requestDto, HttpServletResponse response) throws Exception {
        Observation observation = Observation.createNotStarted("Login", observationRegistry);
        return observation.observe(() -> {
            try {
                return userService.checkExistingUser(requestDto, response);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @PatchMapping("/language")
    public ResponseEntity<Map<String, String>> updateLanguage(@RequestBody UserEntity userEntity) {
        Observation observation = Observation.createNotStarted("UpdateLanguage", observationRegistry);
        return observation.observe(() -> userService.updateLanguage(userEntity.getUserId(), userEntity.getLanguageEnum()));
    }

    @PostMapping("/bookmark/{storyId}")
    public ResponseEntity<Object> associateStoryWithUser(@RequestHeader("Authorization") String token,
                                                         @PathVariable Integer storyId, HttpServletRequest request) {
        Observation observation = Observation.createNotStarted("BookmarkStory", observationRegistry);
        return observation.observe(() -> {
            try {
                SavedStoryEntity savedStory = savedStoryService.associateStoryWithUser(storyId, token, request);
                return ResponseEntity.status(HttpStatus.CREATED).body(savedStory);
            } catch (DuplicateEntryException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Error: The specified story is already associated with the user.");
            } catch (StoryNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Error: Story not found.");
            } catch (UserNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Error: User not found.");
            } catch (ResponseStatusException e) {
                userControllerLogger.error("Response status exception: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(e.getMessage());
            }
        });
    }

    @DeleteMapping("/bookmark/{userId}/{storyId}")
    public ResponseEntity<Map<String, String>> deleteSavedStories(
            @PathVariable Integer userId,
            @PathVariable Integer storyId) {
        Observation observation = Observation.createNotStarted("DeleteBookmark", observationRegistry);
        return observation.observe(() -> {
            Map<String, String> response = new HashMap<>();
            boolean isDeleted = savedStoryService.deleteSavedStories(userId, storyId);
            if (isDeleted) {
                response.put(ErrorMessage.MESSAGE_VAR, "Story unsaved");
            }
            return ResponseEntity.ok().body(response);
        });
    }

    @GetMapping("/search")
    public ResponseEntity<Object> search(@RequestHeader(value = "Authorization", required = false) String token, @RequestParam String query, @RequestParam int pageIndex, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
            PaginatedStoryResultDTO matchingStories = dataAccessService.getMatchingStory(query, token, pageIndex, visitorId);
            return ResponseEntity.status(HttpStatus.OK).body(matchingStories);
    }

    @PostMapping("/mark-as-read/{storyId}")
    public void markStoryAsReadByUser(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int storyId, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("MarkAsReadStory", observationRegistry);
        observation.observe(() -> interactionService.markStoryAsReadByUser(storyId, token, visitorId));
    }

    @GetMapping("/metrics")
    public ResponseEntity<Object> accountDetails(@RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("UserDetails", observationRegistry);
        return observation.observe(() -> {
            try {
                AccountDTO accountDTO = interactionService.getUserAccountStoryDetails(token);
                return ResponseEntity.status(HttpStatus.OK).body(accountDTO);
            } catch (EntityNotFoundException e) {
                Map<String, String> response = new HashMap<>();
                response.put(ErrorMessage.MESSAGE_VAR, "User not exist");
                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
        });
    }

    @DeleteMapping("/resetInteraction/{userId}")
    public ResponseEntity<Map<String, String>> resetUserInteractionHandler(@PathVariable("userId") int userId) {
        Observation observation = Observation.createNotStarted("ResetUserInteraction", observationRegistry);
        return observation.observe(() -> {
            Map<String, String> response = new HashMap<>();
            try {
                response = new HashMap<>();
                boolean isReset = userService.resetUserInteraction(userId);
                if (isReset) {
                    response.put(ErrorMessage.MESSAGE_VAR, "User interaction reset successfully");
                }
            } catch (Exception e) {
                response.put(ErrorMessage.MESSAGE_VAR, "User does not exist");
            }
            return ResponseEntity.ok().body(response);
        });
    }

    @DeleteMapping("/clearReflectionAndNotes/{userId}")
    public ResponseEntity<Map<String, String>> clearReflectionAndNotesHandler(@PathVariable("userId") int userId) {
        Observation observation = Observation.createNotStarted("ClearReflections", observationRegistry);
        return observation.observe(() -> {
            Map<String, String> response = new HashMap<>();
            try {
                response = new HashMap<>();
                boolean isReset = userService.clearReflectionAndNotes(userId);
                if (isReset) {
                    response.put(ErrorMessage.MESSAGE_VAR, "User reflection and notes cleared successfully");
                }
            } catch (Exception e) {
                response.put(ErrorMessage.MESSAGE_VAR, "User does not exist");
            }
            return ResponseEntity.ok().body(response);
        });
    }
    @GetMapping("/submission/{submissionId}")
    public SubmissionDTO getSubmissionById(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int submissionId, HttpServletRequest request) {
        Observation observation = Observation.createNotStarted("FetchSubmissionForUser", observationRegistry);
        return observation.observe(() -> storyService.getSubmissionByIdForUser(submissionId, token, request));
    }

}