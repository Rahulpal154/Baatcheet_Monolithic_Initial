package in.lattice.baatcheet.user.controller;

import in.lattice.baatcheet.common.MyStoryDto;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.exception.DuplicateEntryException;
import in.lattice.baatcheet.exception.UserNotFoundException;
import in.lattice.baatcheet.user.dto.*;
import in.lattice.baatcheet.user.dto.noteDTO.ReflectionMetricsDTO;
import in.lattice.baatcheet.user.entity.ReportDTO;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.StoryBasedReflections;
import in.lattice.baatcheet.user.service.impl.*;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.InputStreamResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static in.lattice.baatcheet.constants.ErrorMessage.MESSAGE_VAR;
@RestController
@RequestMapping("/reflections")
@CrossOrigin
public class ReflectionController {
    private final NoteServiceImpl noteService;
    private final ReflectionsServiceImpl reflectionsService;
    private final TellStoryServiceImpl storyService;
    private final QuestionMasterServiceImpl questionMasterService;
    private final ObservationRegistry observationRegistry;
    public ReflectionController(NoteServiceImpl noteService, TellStoryServiceImpl storyService,
                                QuestionMasterServiceImpl questionMasterService, ReflectionsServiceImpl reflectionsService,
                                ObservationRegistry observationRegistry){
        this.noteService = noteService;
        this.storyService = storyService;
        this.questionMasterService = questionMasterService;
        this.reflectionsService = reflectionsService;
        this.observationRegistry = observationRegistry;
    }
    /**  QUESTION MASTER  **/

    @PostMapping("/questions")
    public ResponseEntity<QuestionMaster> createQuestionMaster(@RequestBody QuestionMaster questionMaster) {
        Observation observation = Observation.createNotStarted("AddQuestions", observationRegistry);
        return observation.observe(() -> {
            QuestionMaster createdQuestionMaster = questionMasterService.createQuestionMaster(questionMaster);
            return ResponseEntity.ok(createdQuestionMaster);
        });
    }

    /**
     * Get questions list for a specific module
     */
    @GetMapping("/questions/{module}")
    public ResponseEntity<Object> getQuestionMaster(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int module, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("FetchQuestionsByModule", observationRegistry);
        return observation.observe(() -> {
            try {
                List<QuestionResponseDTO> responseDTO = questionMasterService.getQuestionMaster(token, module, visitorId);
                return ResponseEntity.ok(responseDTO);
            } catch (in.lattice.baatcheet.exception.EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }



    /** LANDING PAGE **/
    @GetMapping("/landingPage/{userId}")
    public ResponseEntity<Object> getReflectionLandingPageData(@PathVariable int userId) {
        return ResponseEntity.ok("");
    }

    /**  MY NOTES  **/

    @PostMapping("/notes")
    public ResponseEntity<Object> createUpdateNoteOrPrompt(@RequestBody PromptDTO notePromptsDTO,HttpServletRequest request) {
        try {
            PromptDTO addNotePrompts = noteService.createUpdateNoteOrPrompt(notePromptsDTO, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(addNotePrompts);
        } catch (DuplicateEntryException | DataIntegrityViolationException e) {
            String errorMessage = e.getMessage();
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorMessage);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (ResponseStatusException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Visitors cannot access this feature.");
        }
    }

    @GetMapping("/notes/{userId}")
    public ResponseEntity<NoteDTO> getUserNotes(@PathVariable int userId) {
            NoteDTO responseDTO = noteService.getUserNotes(userId);
            return ResponseEntity.ok(responseDTO);
    }
    @DeleteMapping("/notes/{promptId}")
    public ResponseEntity<Map<String, String>> deleteNotePrompt(@PathVariable int promptId) {
        return noteService.deleteNotePromptById(promptId);
    }
    @PostMapping("/options")
    public QuestionOptionDTO createUser(@RequestBody QuestionOptionDTO questionOption) {
        Observation observation = Observation.createNotStarted("AddOptions", observationRegistry);
        return observation.observe(() -> storyService.createOption(questionOption));
    }
    @GetMapping("/options")
    public List<QuestionOptionDTO> getAllOptions() {
        Observation observation = Observation.createNotStarted("FetchOptions", observationRegistry);
        return observation.observe(this.storyService::getAllOptions);
    }
    @GetMapping("/metrics")
    public ReflectionMetricsDTO getMetrics(@RequestHeader("Authorization") String token){
        Observation observation = Observation.createNotStarted("ReflectionMetrics", observationRegistry);
        return observation.observe(() -> this.noteService.getReflectionMetrics(token));
    }

    /**  SUBMISSIONS  **/

    @GetMapping("/author/{authorId}")
    public ResponseEntity<AuthorDTO> getAuthorById(@RequestHeader("Authorization") String token, @PathVariable int authorId) {
        try {
            AuthorDTO authorDTO = storyService.getAuthorById(authorId, token);
            return new ResponseEntity<>(authorDTO, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Update Basic story details in Tell My Story
     * @param token
     * @param userSubmission
     * @param submissionId
     * @return SubmissionDTO
     */
    @PutMapping("/submissions/details/{submissionId}")
    public ResponseEntity<Object> addBasicDetails(@RequestHeader(value = "Authorization", required = false) String token
            , @RequestBody UserSubmissionDTO userSubmission, @PathVariable int submissionId, HttpServletRequest request) {
        try {
            SubmissionDTO addSubmission = storyService.addBasicDetails(userSubmission,submissionId,token, request);
            return ResponseEntity.status(HttpStatus.OK).body(addSubmission);
        } catch (DuplicateEntryException | DataIntegrityViolationException e) {
            String errorMessage = e.getMessage();
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorMessage);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: User not found.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    @GetMapping("/submissions/{submissionId}")
    public SubmissionDTO getSubmissionById(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int submissionId, HttpServletRequest request) {
        return storyService.getSubmissionById(submissionId, token, request);
    }

    /**
     * Gets the User Note and Copy it to Tell My Story
     * @param token
     * @param noteId
     * @return SubmissionDTO
     */
    @PostMapping("/copy/notes/{noteId}")
    public ResponseEntity<Object> copyMyNotesToUserSubmission(@RequestHeader("Authorization") String token, @PathVariable int noteId) {

        NoteDTO noteDTO = noteService.getUserNotes(noteId);
        SubmissionDTO tellMyStory= storyService.copyMyNotesToUserSubmission(token,noteDTO);
        if (tellMyStory!=null)
            return ResponseEntity.status(HttpStatus.OK).body(tellMyStory);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User Submission not found."));
    }
    @PostMapping("/submissions")
    public ResponseEntity<Object> createSubmission(@RequestHeader(value = "Authorization", required = false) String token,
                                                   HttpServletRequest request, @RequestBody(required = false) MyStoryDto myStoryDto, @RequestParam(name = "visitorId", required = false) Integer visitorId){
        SubmissionDTO submissionDTO = storyService.createUserSubmission(token,request, myStoryDto, visitorId);
        try {
            if (submissionDTO != null) {
                return ResponseEntity.status(HttpStatus.CREATED).body(submissionDTO);
            }else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse("User submission already exist"));
            }
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    /**
     * Fetch draft Submissions of a user if not exists create one
     * @param token
     * @return SubmissionDTO
     */
    @GetMapping("/submissions")
    public ResponseEntity<Object> getSubmissionByUserId(@RequestHeader(value = "Authorization", required = false) String token, HttpServletRequest request, @RequestParam(name = "visitorId", required = false) Integer visitorId){
        Observation observation = Observation.createNotStarted("FetchSubmissions", observationRegistry);
        return observation.observe(() -> {
            try {
                SubmissionDTO submissionDTO = storyService.getSubmissionByUserId(token, request, visitorId);
                if (submissionDTO != null)
                    return ResponseEntity.status(HttpStatus.OK).body(submissionDTO);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("User submission not found."));
            } catch (EntityNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }


    @PostMapping("/submissions/{submissionId}/submit")
    public ResponseEntity<Object> submitStory(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int submissionId, HttpServletRequest request){
        Observation observation = Observation.createNotStarted("SubmitSubmission", observationRegistry);
        return observation.observe(() -> storyService.submitStory(token, submissionId, request));
    }
    @PostMapping("/submissions/{submissionId}/draft")
    public ResponseEntity<Object> draftStory(@RequestHeader(value = "Authorization", required = false) String token, @PathVariable int submissionId, HttpServletRequest request){
        Observation observation = Observation.createNotStarted("DraftSubmission", observationRegistry);
        return observation.observe(() -> storyService.draftStory(token, submissionId, request));
    }

    @PutMapping("/submissions/reorder")
    public ResponseEntity<List<SubmissionPromptDTO>> reorderSubmissionPrompts(@RequestBody List<SubmissionPromptDTO> prompts){
        List<SubmissionPromptDTO> submissionPrompts = storyService.reorderSubmissionPrompts(prompts);
        return ResponseEntity.status(HttpStatus.OK).body(submissionPrompts);
    }

    @GetMapping("/submissions/all")
    public List<SubmissionDTO> getAllSubmission(@RequestHeader(value = "Authorization", required = false) String token) {
        Observation observation = Observation.createNotStarted("FetchAllSubmissions", observationRegistry);
        return observation.observe(() -> this.storyService.getAllSubmission(token));
    }
    @PostMapping("/submissions/feedbacks")
    public FeedbackDTO addFeedback(@RequestBody FeedbackDTO feedback, @RequestParam int submissionId, @RequestHeader(value = "Authorization", required = false) String token, @RequestParam(name = "visitorId", required = false) Integer visitorId) {
        Observation observation = Observation.createNotStarted("AddSubmissionFeedback", observationRegistry);
        return observation.observe(() -> this.storyService.addFeedback(feedback, submissionId, token, visitorId));
    }

    @GetMapping("/submissions/prompts")
    public ResponseEntity<List<SubmissionPromptDTO>> getAllPrompts() {
        return this.storyService.getAllPrompts();
    }
    @DeleteMapping("/submissions/prompts/{promptId}")
    public ResponseEntity<ApiResponse> deletePrompt(@PathVariable int promptId) {
        storyService.deletePromptById(promptId);
        return ResponseEntity.ok(new ApiResponse("Prompt deleted successfully"));
    }

    /**  STORY REFLECTIONS  **/

    @PostMapping(value = "/story-reflections/{storyId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> addStoryReflections(@RequestHeader("Authorization") String token, @RequestBody ReflectionDTO reflections,
                                            @PathVariable int storyId, HttpServletRequest request) {
        Observation observation = Observation.createNotStarted("AddReflections", observationRegistry);
        return observation.observe(() -> {
            try {
                ReflectionDTO reflectionDTO = reflectionsService.addReflections(reflections, storyId, token, request);
                return ResponseEntity.status(HttpStatus.CREATED).body(reflectionDTO);
            } catch (ResponseStatusException e) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Visitors cannot access this feature.");
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
            }
        });
    }
    @GetMapping("/story-reflections/{userId}/{storyId}")
    public List<ReflectionDTO> getStoryReflectionAllPrompts(@RequestHeader("Authorization") String token,
                                             @PathVariable int userId, @PathVariable int storyId) {
        Observation observation = Observation.createNotStarted("ReflectionByUserId", observationRegistry);
        return observation.observe(() -> this.reflectionsService.getReflections(userId, storyId, token));
    }
    @GetMapping("/story-reflections/{id}")
    public StoryBasedReflections getStoryReflection(@PathVariable int id){
        Observation observation = Observation.createNotStarted("FetchReflection", observationRegistry);
        return observation.observe(() -> reflectionsService.findById(id));
    }
    @GetMapping("/submission/exist")
    public ResponseEntity<?> checkExistenceOfSubmission(@RequestHeader("Authorization") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            return storyService.checkExistenceOfSubmission(token);
        }catch (Exception e){
            response.put(MESSAGE_VAR, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
    }

    @DeleteMapping("/submission/override")
    public ResponseEntity<Object> overrideSubmissionPrompt(@RequestHeader("Authorization") String token){
        Map<String, Object> response = new HashMap<>();
        try {
            storyService.deleteSubmissionPrompt(token);
            response.put(MESSAGE_VAR, "Prompt overridden successfully!!!");
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }catch (Exception e){
            response.put(MESSAGE_VAR, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    /**  DOWNLOAD STORY  **/
    @PostMapping(value = "/download/submissionStory",
            produces = "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    public ResponseEntity<InputStreamResource> generateWordDocOfSubmissionStory(@RequestHeader(value = "Authorization", required = false) String token,
                                                                                HttpServletRequest request,
                                                                                @RequestBody ReportDTO baseUrl, @RequestParam(name = "visitorId", required = false) Integer visitorId, @RequestParam(name = "userId", required = false) Integer userId) throws IOException {
        Observation observation = Observation.createNotStarted("DownloadSubmission", observationRegistry);
        return observation.observe(() -> {
            SubmissionDTO submissionDTO = null;
            if (token == null || token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new InputStreamResource(new ByteArrayInputStream(new byte[0])));
            }
            if (baseUrl.getSubmissionIdString() != null) {
                submissionDTO = storyService.fetchSubmissionByUserId(token, Integer.parseInt(baseUrl.getSubmissionIdString()), request, userId, visitorId);
            } else {
                submissionDTO = storyService.getSubmissionByUserId(token, request, visitorId);
            }
            //Custom file name
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd_MMM_yyyy"));
            String fileName = "IOTT_" + submissionDTO.getSubmissionId() + "_" + date + ".docx";
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "inline; filename=" + fileName);
            //Service to generate word document
            ByteArrayInputStream bis = null;
            try {
                bis = storyService.generateWordDocument(submissionDTO, baseUrl);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return ResponseEntity.ok().headers(headers).body(new InputStreamResource(bis));
        });
    }
}
