package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.user.dto.MediaLinksDTO;
import in.lattice.baatcheet.user.dto.NoteDTO;
import in.lattice.baatcheet.user.dto.PromptDTO;
import in.lattice.baatcheet.user.dto.TagDTO;
import in.lattice.baatcheet.user.dto.noteDTO.NoteCountDTO;
import in.lattice.baatcheet.user.dto.noteDTO.ReflectionMetricsDTO;
import in.lattice.baatcheet.user.dto.noteDTO.StoryReflectionDTO;
import in.lattice.baatcheet.user.dto.noteDTO.SubmissionDTO;
import in.lattice.baatcheet.user.entity.NotePrompts;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.entity.UserNotes;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.enums.QuestionModuleEnum;
import in.lattice.baatcheet.user.enums.QuestionTypeEnum;
import in.lattice.baatcheet.user.repository.*;
import in.lattice.baatcheet.user.repository.account.UserStoryInteractionRepository;
import in.lattice.baatcheet.user.service.NoteService;
import in.lattice.baatcheet.user.utils.UserUtility;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NoteServiceImpl implements NoteService {
    private final TagsRepository tagsRepository;
    private final UserStoryInteractionRepository interactionRepository;
    private final UserNotesRepository notesRepository;
    private final NotePromptsRepository notePromptsRepository;
    private final UserUtility utility;
    private final UserRepository userRepository;
    private final QuestionMasterRepository questionMasterRepository;
    private final JwtUtil jwtUtils;
    private final CookieManager cookieManager;
    @Autowired
    public NoteServiceImpl(TagsRepository tagsRepository, UserStoryInteractionRepository interactionRepository, CookieManager cookieManager, JwtUtil jwtUtils, QuestionMasterRepository questionMasterRepository
    , UserRepository userRepository, UserUtility utility, NotePromptsRepository notePromptsRepository, UserNotesRepository notesRepository){
        this.tagsRepository = tagsRepository;
        this.interactionRepository = interactionRepository;
        this.cookieManager = cookieManager;
        this.jwtUtils = jwtUtils;
        this.questionMasterRepository = questionMasterRepository;
        this.userRepository = userRepository;
        this.utility = utility;
        this.notePromptsRepository = notePromptsRepository;
        this.notesRepository = notesRepository;
    }
    private static final Logger logger = LoggerFactory.getLogger(NoteServiceImpl.class);
    private UserNotes createOrUpdateNote(int noteId, int userId, String draftText, List<MediaLinksDTO> mediaLinks) {
        try {
            UserNotes userNotes = new UserNotes();
            UserNotes userNotes1 = null;
            if (noteId <= 0) {
                // creating a new note
                userNotes.setCreatedOn(LocalDateTime.now()); // Set current timestamp
            } else {
                // updating an existing one
                userNotes1 = notesRepository.findById(noteId)
                        .orElseThrow(() -> new InvalidInputException("Invalid note Id :" + noteId));
                userNotes.setNoteId(noteId);
            }
            userNotes.setUserId(userId);
            if (LanguageEnum.ENGLISH.ordinal() == userRepository.getUserLanguage(userId)) {
                userNotes.setDraftText(draftText);
                userNotes.setMediaLink(utility.convertMediaLinkToString(mediaLinks));
                if (userNotes1 != null) {
                    userNotes.setDraftTextHi(userNotes1.getDraftTextHi());
                    userNotes.setMediaLinkHi(userNotes1.getMediaLinkHi());
                }
            } else {
                userNotes.setDraftTextHi(draftText);
                userNotes.setMediaLinkHi(utility.convertMediaLinkToString(mediaLinks));
                if (userNotes1 != null) {
                    userNotes.setMediaLink(userNotes1.getMediaLink());
                    userNotes.setDraftText(userNotes1.getDraftText());
                }
            }
            userNotes.setUpdatedOn(LocalDateTime.now()); // Set current timestamp
            return notesRepository.save(userNotes);
        }catch (Exception e){
            logger.error("Error occurred while creating or updating notes", e);
            return new UserNotes();
        }
    }

    @Override
    public PromptDTO createUpdateNoteOrPrompt(PromptDTO notePromptDTO, HttpServletRequest request) {
        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitors cannot access this feature.");
        }
        // check if it is a draft note i.e. questionOrderNo = 0
        int isNotePromptTypeDraft = notePromptDTO.getQuestionOrder();
        if (isNotePromptTypeDraft <= 0) {
            // check if draft note present
            UserEntity userEntity = userRepository.findById(notePromptDTO.getUserId())
                    .orElseThrow(() -> new EntityNotFoundException("UserEntity not found with id: " + notePromptDTO.getUserId()));
            UserNotes userNotes = notesRepository.findByUserId(userEntity.getUserId());
            int noteId = -1;
            if(userNotes != null) {
                // when there is a note for this user
                noteId = userNotes.getNoteId();
            }
            UserNotes userNote = createOrUpdateNote(noteId, userEntity.getUserId(),notePromptDTO.getAnswerText(),
                        notePromptDTO.getMediaLink());
            notePromptDTO.setAnswerText(findBaseNoteForMyNotes(userNote));
            notePromptDTO.setPlaceholderText(utility.findPlaceHolderText(userEntity.getUserId(),QuestionModuleEnum.MY_NOTES_BASE_NOTE.ordinal()));
            notePromptDTO.setNoteId(userNote.getNoteId());
            notePromptDTO.setCreatedOn(userNote.getCreatedOn());
            notePromptDTO.setUpdatedOn(userNote.getUpdatedOn());
            return notePromptDTO;
        } else {
            // Not a draft note, then it can be pre-defined or custom prompt
            NotePrompts notePrompt = new NotePrompts();
            if(notePromptDTO.getPromptId() > 0) {
                // update the note prompt
                notePrompt.setPromptId(notePromptDTO.getPromptId());
            } else {
                // if the note prompt is created then add createdOn time
                notePrompt.setCreatedOn(LocalDateTime.now());
            }
            // rest flow is like create a new note prompt
            UserNotes userNotes = notesRepository.findByUserId(notePromptDTO.getUserId());
            if(userNotes == null) {
                userNotes = new UserNotes();
            }
            userNotes.setUserId(notePromptDTO.getUserId());
            userNotes.setCreatedOn(LocalDateTime.now());
            userNotes.setUpdatedOn(LocalDateTime.now());
            UserNotes saveduserNotes = notesRepository.save(userNotes);
            notePrompt.setUserNotes(saveduserNotes);

            if(notePromptDTO.getQuestionId() > 0) {
                // For pre-defined questions
                QuestionMaster questionMaster = questionMasterRepository.findById(notePromptDTO.getQuestionId())
                                .orElseThrow(() -> new EntityNotFoundException("The question id is incorrect"));
                notePrompt.setQuestionMaster(questionMaster);
            } else {
                // for custom questions
                notePrompt.setQuestionMaster(null);
            }

            notePrompt.setQuestionOrder(notePromptDTO.getQuestionOrder());
            notePrompt.setAnswerText(notePromptDTO.getAnswerText());
            notePrompt.setMediaLink(utility.convertMediaLinkToString(notePromptDTO.getMediaLink()));
            notePrompt.setUpdatedOn(LocalDateTime.now());

            notePrompt.setQuestionText(notePromptDTO.getQuestionText());
            notePrompt.setQuestionModule(QuestionModuleEnum.MY_NOTES);
            notePrompt.setQuestionType(QuestionTypeEnum.FREE_TEXT);

            return getSubmissionPromptDTO(notePromptsRepository.save(notePrompt));
        }
    }
    private PromptDTO getSubmissionPromptDTO(NotePrompts notePrompts) {
        PromptDTO promptDTO = new PromptDTO();
        promptDTO.setPromptId(notePrompts.getPromptId());
        promptDTO.setNoteId(notePrompts.getUserNotes().getNoteId());

        promptDTO.setQuestionId(notePrompts.getQuestionMaster() != null ?
            notePrompts.getQuestionMaster().getQuestionId() : -1); // for custom questions
        promptDTO.setQuestionText(fetchQuestionText(notePrompts, notePrompts.getUserNotes().getUserId()));
        promptDTO.setQuestionText(fetchPlaceholderText(notePrompts, notePrompts.getUserNotes().getUserId()));
        promptDTO.setQuestionModule(notePrompts.getQuestionModule());
        promptDTO.setQuestionType(notePrompts.getQuestionType());

        promptDTO.setQuestionOrder(notePrompts.getQuestionOrder());
        promptDTO.setAnswerText(notePrompts.getAnswerText());
        promptDTO.setMediaLink(utility.convertToMediaLinkJSON(notePrompts.getMediaLink()));
        promptDTO.setCreatedOn(notePrompts.getCreatedOn());
        promptDTO.setUpdatedOn(notePrompts.getUpdatedOn());

        promptDTO.setUserId(notePrompts.getUserNotes().getUserId());
        return promptDTO;
    }

    @Override
    public NoteDTO getUserNotes(int userId) {
        UserNotes userNotes = notesRepository.findByUserId(userId);
        if(userNotes == null) {
            NoteDTO noteDTO = new NoteDTO();
            noteDTO.setUserId(userId);
            noteDTO.setQuestionMasterDTOList(utility.getUnansweredPredefinedQuestions(
                    QuestionModuleEnum.MY_NOTES.ordinal(), userId, LanguageEnum.ENGLISH.ordinal()));
            noteDTO.setMediaLink(new ArrayList<>());
            noteDTO.setPlaceHolderText(utility.findPlaceHolderText(userId,QuestionModuleEnum.MY_NOTES_BASE_NOTE.ordinal()));
            //save draft note
            UserNotes userNotes1 = new UserNotes();
            userNotes1.setUserId(userId);
            userNotes1.setCreatedOn(LocalDateTime.now());
            notesRepository.save(userNotes1);
            return noteDTO;
        } else {
            // using 0 in get Notes
            return mapUserNotesToDTO(userNotes);
        }
    }
    @Override
    public ResponseEntity<Map<String, String>> deleteNotePromptById(int promptId) {
        getNotePromptOrThrow(promptId);
        Map<String, String> response = new HashMap<>();
        notePromptsRepository.deleteByPromptId(promptId);
        response.put("message", "Prompt deleted successfully");
        return ResponseEntity.ok().body(response);

    }
    private NotePrompts getNotePromptOrThrow(int promptId) {
        return notePromptsRepository.findById(promptId).orElseThrow(()-> new EntityNotFoundException("Prompt not found"));
    }
    public NoteDTO mapUserNotesToDTO(UserNotes userNotes) {

        return NoteDTO.builder()
                .noteId(userNotes.getNoteId())
                .userId(userNotes.getUserId())
                .answerText(findBaseNoteForMyNotes(userNotes))
                .mediaLink(utility.convertToMediaLinkJSON(findMediaLinkForMyNotes(userNotes)))
                .updatedOn(userNotes.getUpdatedOn())
                .placeHolderText(utility.findPlaceHolderText(userNotes.getUserId(),QuestionModuleEnum.MY_NOTES_BASE_NOTE.ordinal()))
                .prompts(mapPromptsToDTO(userNotes.getNotePrompts()))
                .questionMasterDTOList(utility.getUnansweredPredefinedQuestions(
                        QuestionModuleEnum.MY_NOTES.ordinal(), userNotes.getUserId(), LanguageEnum.ENGLISH.ordinal()))
                .build();
    }


    private List<PromptDTO> mapPromptsToDTO(List<NotePrompts> notePromptsList) {
        return notePromptsList.stream()
                .map(notePrompts -> PromptDTO.builder()
                        .promptId(notePrompts.getPromptId())
                        .questionId(notePrompts.getQuestionMaster() != null ?
                                notePrompts.getQuestionMaster().getQuestionId() : -1) // 0 for custom questions
                        .questionText(fetchQuestionText(notePrompts, notePrompts.getUserNotes().getUserId()))
                        .placeholderText(fetchPlaceholderText(notePrompts, notePrompts.getUserNotes().getUserId()))
                        .questionOrder(notePrompts.getQuestionOrder())
                        .answerText(notePrompts.getAnswerText())
                        .mediaLink(utility.convertToMediaLinkJSON(notePrompts.getMediaLink()))
                        .updatedOn(notePrompts.getUpdatedOn())
                        .noteId(notePrompts.getUserNotes().getNoteId())
                        .userId(notePrompts.getUserNotes().getUserId())
                        .questionType(notePrompts.getQuestionType())
                        .questionModule(notePrompts.getQuestionModule())
                        .build())
                .toList();
    }

    private String fetchQuestionText(NotePrompts notePrompts, int userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User does not exist"));
        if (notePrompts.getQuestionMaster() != null) {
            return user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                    notePrompts.getQuestionMaster().getQuestionTextHi() :
                    notePrompts.getQuestionMaster().getQuestionTextEn();
        } else {
            return notePrompts.getQuestionText();
        }
    }

    private String fetchPlaceholderText(NotePrompts notePrompts, int userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User does not exist"));
        if (notePrompts.getQuestionMaster() != null) {
            return user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                    notePrompts.getQuestionMaster().getPlaceholderTextHi() :
                    notePrompts.getQuestionMaster().getPlaceholderTextEn();
        } else {
            return null;
        }
    }

    @Override
    public ReflectionMetricsDTO getReflectionMetrics(String token){
        ReflectionMetricsDTO reflectionMetricsDTO = new ReflectionMetricsDTO();
        int userID = Integer.parseInt(jwtUtils.extractUserId(token));
        UserNotes note = notesRepository.getNotes(userID);
        if (note==null){
            //save draft note
            UserNotes userNotes1 = new UserNotes();
            userNotes1.setUserId(userID);
            userNotes1.setMediaLink("");
            note = notesRepository.save(userNotes1);
        }
        Integer count = notesRepository.noteCount(note.getNoteId());
        Timestamp updatedOn = notesRepository.getUpdatedOn(note.getNoteId());
        List<Integer> storyId = notesRepository.getStoryId(userID);
        List<StoryReflectionDTO> storyReflectionsList = new ArrayList<>();
        int userLanguage = userRepository.getUserLanguage(userID).intValue();
        for (Integer storyID : storyId){
            String storyTitle = notesRepository.fetchRegionalTitle(storyID, userLanguage);
            if (storyTitle == null || storyTitle.isBlank()) {
                storyTitle = notesRepository.storyTitle(storyID);
            }
            Integer reflectionCount = notesRepository.getReflectionCount(userID, storyID);
            Timestamp reflectionUpdateTime = notesRepository.getReflectionUpdateTime(userID, storyID);

            Object[] detailedStoryDTO = interactionRepository.getStories(storyID).stream().findFirst()
                    .orElseThrow(() -> new RuntimeException("Detailed story not found for ID " + storyId));

            storyReflectionsList.add(
                    StoryReflectionDTO.builder()
                            .storyId(storyID)
                            .storyTitle(storyTitle)
                            .reflectionCount(reflectionCount)
                            .updatedOn(reflectionUpdateTime)
                            .keywords((String) detailedStoryDTO[2])
                            .authorName((String) detailedStoryDTO[3])
                            .authorAvatar((String) detailedStoryDTO[4])
                            .authorGenderName(((Byte) detailedStoryDTO[5]).intValue())
                            .authorAge((Short) detailedStoryDTO[6])
                            .authorCountryId((Integer) detailedStoryDTO[7])
                            .readTime((Integer) detailedStoryDTO[8])
                            .authorLocationName((String) detailedStoryDTO[9])
                            .tags(getTags(userLanguage, storyID))
                            .build()
            );
        }
        List<SubmissionDTO> submissions = new ArrayList<>();
        List<Object[]> submissionObjects = notesRepository.submission(userID);
        for (Object[] submissionObject : submissionObjects) {
            int submissionId = (int) submissionObject[0];
            String submissionTitle = (String) submissionObject[1];
            Timestamp submissionUpdatedOn = (Timestamp) submissionObject[2];
            SubmissionDTO submissionListDTO = SubmissionDTO.builder()
                    .submissionId(submissionId)
                    .submissionTitle(submissionTitle)
                    .submittedOn(submissionUpdatedOn)
                    .build();
            submissions.add(submissionListDTO);
        }
        reflectionMetricsDTO.setSubmissions(submissions);
        reflectionMetricsDTO.setStoryReflections(storyReflectionsList);
        reflectionMetricsDTO.setNotes(
                NoteCountDTO.builder()
                        .noteCount(count)
                        .updatedOn(updatedOn)
                        .build()
        );
        return reflectionMetricsDTO;
    }

    private List<TagDTO> getTags(Integer userLanguage, Integer storyId) {
        List<Object[]> tagList = interactionRepository.getTagsOfStories(storyId);
        return tagList.stream()
                .map(tag -> TagDTO.builder()
                        .tagId((Integer) tag[0])
                        .tagName(userLanguage.equals(LanguageEnum.HINDI.ordinal()) ?
                                tagsRepository.getTagNameInHindi((Integer) tag[0]) :
                                tagsRepository.getTagNameInEnglish((Integer) tag[0]))
                        .build())
                .toList();
    }

    private String findBaseNoteForMyNotes(UserNotes userNotes){
        Byte language = userRepository.getUserLanguage(userNotes.getUserId());
        if (LanguageEnum.ENGLISH.ordinal()==language)
            return userNotes.getDraftText();
        else
            return userNotes.getDraftTextHi();
    }
    private String findMediaLinkForMyNotes(UserNotes userNotes){
        Byte language = userRepository.getUserLanguage(userNotes.getUserId());
        if (LanguageEnum.ENGLISH.ordinal()==language)
            return userNotes.getMediaLink();
        else
            return userNotes.getMediaLinkHi();
    }
}
