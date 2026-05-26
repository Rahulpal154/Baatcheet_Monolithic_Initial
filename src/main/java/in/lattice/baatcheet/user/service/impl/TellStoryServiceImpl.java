package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.enums.AuthorType;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.common.MyStoryDto;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.constants.ConstantWords;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.story.service.NotificationService;
import in.lattice.baatcheet.user.dto.*;
import in.lattice.baatcheet.user.entity.*;
import in.lattice.baatcheet.user.enums.*;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.user.repository.*;
import in.lattice.baatcheet.user.service.TellStoryService;
import in.lattice.baatcheet.user.utils.UserUtility;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHyperlink;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static in.lattice.baatcheet.constants.ErrorMessage.NOTE_EXIST;
import static in.lattice.baatcheet.constants.ErrorMessage.VISITOR_NOT_FOUND_EXCEPTION;

@Service
public class TellStoryServiceImpl implements TellStoryService {
    private final QuestionOptionRepository qoRepository;
    private final SubmissionPromptRepository spRepository;
    private final SubmissionFeedbackRepository feedbackRepository;
    private final UserSubmissionRepository usRepository;
    private final QuestionMasterRepository qmRepository;
    private final UserRepository userRepository;
    private final AuthorsRepository authorsRepository;
    private final SavedStoryRepository locationRepository;
    private final UserUtility utility;
    private final JwtUtil jwtUtils;
    private final CookieManager cookieManager;
    private final VisitorRepository visitorRepository;
    private final NotificationService notificationService;
    public TellStoryServiceImpl(UserUtility utility, QuestionMasterRepository qmRepository, SavedStoryRepository locationRepository,
                                AuthorsRepository authorsRepository, UserRepository userRepository, UserSubmissionRepository usRepository,
                                SubmissionFeedbackRepository feedbackRepository, SubmissionPromptRepository spRepository, QuestionOptionRepository
                                        qoRepository, JwtUtil jwtUtils, CookieManager cookieManager, VisitorRepository visitorRepository,
                                NotificationService notificationService) {
        this.qoRepository = qoRepository;
        this.spRepository = spRepository;
        this.feedbackRepository = feedbackRepository;
        this.usRepository = usRepository;
        this.qmRepository = qmRepository;
        this.userRepository = userRepository;
        this.authorsRepository = authorsRepository;
        this.locationRepository = locationRepository;
        this.utility = utility;
        this.jwtUtils = jwtUtils;
        this.cookieManager = cookieManager;
        this.visitorRepository = visitorRepository;
        this.notificationService = notificationService;
    }
    @Override
    public QuestionOptionDTO createOption(QuestionOptionDTO questionOption) {
        QuestionOption questionOption1 = new QuestionOption();
        QuestionMaster questionMaster = qmRepository.findById(questionOption.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("QuestionMaster not found with id: " + questionOption.getQuestionId()));
        questionOption1.setQuestionMaster(questionMaster);
        questionOption1.setOptionText(questionOption.getOptionText());
        return getQuestionOptionDTO(qoRepository.save(questionOption1));
    }
    public QuestionOptionDTO getQuestionOptionDTO(QuestionOption questionOption1) {
        QuestionOptionDTO responseDTO = new QuestionOptionDTO();
        responseDTO.setOptionId(questionOption1.getOptionId());
        responseDTO.setQuestionId(questionOption1.getQuestionMaster().getQuestionId());
        responseDTO.setOptionText(questionOption1.getOptionText());
        return responseDTO;
    }
    @Override
    public List<QuestionOptionDTO> getAllOptions() {
        List<QuestionOption> questionOptions = qoRepository.findAll();
        List<QuestionOptionDTO> responseDTOs = new ArrayList<>();
        for (QuestionOption questionOption : questionOptions) {
            QuestionOptionDTO responseDTO = getQuestionOptionDTO(questionOption);
            responseDTOs.add(responseDTO);
        }
        return responseDTOs;
    }
    @Transactional
    public Author updateAuthor(UserSubmissionDTO userSubmission, HttpServletRequest request) {
        boolean isVisitor = VisitorEnum.VISITOR.toString().equals(cookieManager.getUserTypeFromCookie(request));
        Author newAuthor = new Author();
        newAuthor.setUsersId(isVisitor ? null : userSubmission.getUserId());
        newAuthor.setAuthorName(userSubmission.getAuthor().getAuthorName());
        newAuthor.setAuthorAvatar(userSubmission.getAuthor().getAuthorAvatar());
        newAuthor.setAuthorAge(userSubmission.getAuthor().getAuthorAge());
        newAuthor.setUserMobile(userSubmission.getAuthor().getUserMobile());
        newAuthor.setEmail(userSubmission.getAuthor().getEmail());
        newAuthor.setLocationId(userSubmission.getAuthor().getLocationId());
        if (userSubmission.getAuthor().getLocationId() != 0) {
            List<String> location = locationRepository.getLocation(userSubmission.getAuthor().getLocationId());
            String[] elementsArray = location.stream().flatMap(e -> Arrays.stream(e.split(","))).toArray(String[]::new);
            int totalCount = elementsArray.length;
            if (totalCount == 3) {
                newAuthor.setAuthorCityId(Integer.parseInt(elementsArray[0]));
                newAuthor.setAuthorStateId(Integer.parseInt(elementsArray[1]));
                newAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[2]));
            }
            if (totalCount == 2) {
                newAuthor.setAuthorStateId(Integer.parseInt(elementsArray[0]));
                newAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[1]));
            }
            if (totalCount == 1) {
                newAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[0]));
            }
        }
        if (userSubmission.getAuthor().getLocationId() == 0) {
            newAuthor.setAuthorCountryId(1);
        }
        newAuthor.setAuthorGenderId(userSubmission.getAuthor().getAuthorGenderId());
        newAuthor.setAuthorGenderName(userSubmission.getAuthor().getAuthorGenderName());
        newAuthor.setAuthorType(isVisitor ? AuthorType.VISITOR : AuthorType.SUBMISSION_AUTHOR);
        newAuthor.setLocationName(userSubmission.getAuthor().getLocationName());
        newAuthor.setCreatedOn(LocalDateTime.now());
        newAuthor.setUpdatedOn(LocalDateTime.now());
        return authorsRepository.save(newAuthor);
    }
    private AuthorDTO getAuthorDTO(Author submissionAuthor1) {
        AuthorDTO responseDTO = new AuthorDTO();
        responseDTO.setAuthorId(submissionAuthor1.getAuthorId());
        if (submissionAuthor1.getUsersId() != null) {
            responseDTO.setUserId(submissionAuthor1.getUsersId());
        }else{
            responseDTO.setVisitorId(submissionAuthor1.getVisitorId());
        }
        responseDTO.setAuthorName(submissionAuthor1.getAuthorName());
        responseDTO.setAuthorAvatar(submissionAuthor1.getAuthorAvatar());
        responseDTO.setAuthorAge(submissionAuthor1.getAuthorAge());
        if (submissionAuthor1.getUserMobile() != null)
            responseDTO.setUserMobile(submissionAuthor1.getUserMobile());
        else
            responseDTO.setUserMobile(null);
        responseDTO.setAuthorGenderName(submissionAuthor1.getAuthorGenderName());
        responseDTO.setAuthorCountryId(submissionAuthor1.getAuthorCountryId() != null ? submissionAuthor1.getAuthorCountryId() : 1);
        if (submissionAuthor1.getAuthorStateId() != null)
            responseDTO.setAuthorStateId(submissionAuthor1.getAuthorStateId());
        if (submissionAuthor1.getAuthorCityId() != null)
            responseDTO.setAuthorCityId(submissionAuthor1.getAuthorCityId());
        if (submissionAuthor1.getLocationId() != null)
            responseDTO.setLocationId(submissionAuthor1.getLocationId());
        responseDTO.setLocationName(submissionAuthor1.getLocationName());
        responseDTO.setAuthorGenderId(submissionAuthor1.getAuthorGenderId() != null ? submissionAuthor1.getAuthorGenderId().ordinal() : null);
        responseDTO.setAuthorsType(submissionAuthor1.getAuthorType());
        responseDTO.setEmail(submissionAuthor1.getEmail());
        responseDTO.setCreatedOn(submissionAuthor1.getCreatedOn());
        responseDTO.setUpdatedOn(submissionAuthor1.getUpdatedOn());
        return responseDTO;
    }
    @Override
    public AuthorDTO getAuthorById(int authorId, String token) {
        Author submissionAuthor = authorsRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author does not exist"));
        return getAuthorDTO(submissionAuthor);
    }
    public SubmissionAdminDTO getSubmissionForAdmin(UserSubmission userSubmission) {
        SubmissionAdminDTO responseDTO = new SubmissionAdminDTO();
        responseDTO.setSubmissionId(userSubmission.getSubmissionId());
        responseDTO.setStoryTitle(userSubmission.getStoryTitle());
        responseDTO.setStoryDescription(userSubmission.getStoryDescription());
        responseDTO.setUserId(userSubmission.getUserEntity() != null ? userSubmission.getUserEntity().getUserId() : null);
        AuthorDTO authorDTO = getAuthorDTO(userSubmission.getAuthor());
        responseDTO.setAuthor(authorDTO);
        responseDTO.setStoryImage(userSubmission.getStoryImage());
        responseDTO.setStatus(userSubmission.getStatus());
        responseDTO.setCreatedOn(userSubmission.getUpdatedOn() != null ? userSubmission.getUpdatedOn() : null);
        return responseDTO;
    }
    public SubmissionDTO getSubmissionDtoForUser(String token, Integer visitorId) {
        AuthorDTO authorDTO = new AuthorDTO();
        SubmissionDTO responseDTO = new SubmissionDTO();
        responseDTO.setSubmissionId(null);
        if(token != null) {
            UserEntity userEntity = userRepository.findById(Integer.parseInt(jwtUtils.extractUserId(token))).orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_NOT_FOUND_ERROR+Integer.parseInt(jwtUtils.extractUserId(token))));
            responseDTO.setEmailLogin(userEntity != null && userEntity.isEmailLogin());
            if (userEntity != null) {
                responseDTO.setUserId(userEntity.getUserId());
            }
            assert userEntity != null;
            authorDTO.setAuthorAvatar(userEntity.getUserAvatar());
            authorDTO.setAuthorName(userEntity.getUserName());
            authorDTO.setEmail(userEntity.getUserEmail());
            authorDTO.setUserMobile(userEntity.getUserMobile() != null ? userEntity.getUserMobile() : null);
            authorDTO.setLocationName(userEntity.getLocationName());
            authorDTO.setLocationId(userEntity.getLocationId());
            authorDTO.setAuthorGenderId(userEntity.getUserGenderId().ordinal());
            authorDTO.setAuthorAge(userEntity.getUserAge());
            responseDTO.setAuthor(authorDTO);
            // Fetch the user ID from the submission
            Integer userId = Integer.parseInt(jwtUtils.extractUserId(token));
            List<QuestionMasterDTO> questionList = new ArrayList<>();
            // Add questions for the valid userId
            List<QuestionMaster> questions = new ArrayList<>(qmRepository.findAllUnansweredPredefinedQuestionForSubmission(
                    QuestionModuleEnum.MY_STORY.ordinal(), userId));
            for (QuestionMaster questionMaster : questions) {
                String questionText;
                String placeholderText;
                if (userEntity.getLanguageEnum().equals(LanguageEnum.ENGLISH)) {
                    questionText = questionMaster.getQuestionTextEn();
                    placeholderText = questionMaster.getPlaceholderTextEn();
                } else {
                    // User is not null and language is not Hindi
                    questionText = questionMaster.getQuestionTextHi();
                    placeholderText = questionMaster.getPlaceholderTextHi();
                }
                questionList.add(QuestionMasterDTO.builder()
                        .questionId(questionMaster.getQuestionId())
                        .questionModule(questionMaster.getQuestionModule().ordinal())
                        .questionType(questionMaster.getQuestionType().ordinal())
                        .questionText(questionText)
                        .placeholderText(placeholderText)
                        .build());
            }
            responseDTO.setQuestionMasterList(questionList);
        }else {

            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));

            List<QuestionMasterDTO> questionList = new ArrayList<>();
            List<QuestionMaster> questions = new ArrayList<>(qmRepository.findAllUnansweredPredefinedQuestionForSubmission(
                    QuestionModuleEnum.MY_STORY.ordinal(), null));
            for (QuestionMaster questionMaster : questions) {
                String questionText;
                String placeholderText;
                if (visitor.getLanguageEnum().equals(LanguageEnum.ENGLISH)) {
                    questionText = questionMaster.getQuestionTextEn();
                    placeholderText = questionMaster.getPlaceholderTextEn();
                } else {
                    // User is not null and language is not Hindi
                    questionText = questionMaster.getQuestionTextHi();
                    placeholderText = questionMaster.getPlaceholderTextHi();
                }
                questionList.add(QuestionMasterDTO.builder()
                        .questionId(questionMaster.getQuestionId())
                        .questionModule(questionMaster.getQuestionModule().ordinal())
                        .questionType(questionMaster.getQuestionType().ordinal())
                        .questionText(questionText)
                        .placeholderText(placeholderText)
                        .build());
            }
            responseDTO.setQuestionMasterList(questionList);
        }
        return responseDTO;
    }
    public SubmissionDTO getSubmissionDTO(UserSubmission userSubmission) {
        AuthorDTO authorDTO = null;
        SubmissionDTO responseDTO = new SubmissionDTO();
        responseDTO.setSubmissionId(userSubmission.getSubmissionId());
        responseDTO.setStoryTitle(userSubmission.getStoryTitle());
        responseDTO.setStoryDescription(userSubmission.getStoryDescription());
        if (userSubmission.getStoryType() != null) {
            responseDTO.setStoryType(userSubmission.getStoryType().ordinal());
        } else {
            responseDTO.setStoryType(null);
        }
        responseDTO.setEmailLogin(userSubmission.getUserEntity() != null && userSubmission.getUserEntity().isEmailLogin());
        if(userSubmission.getUserEntity() != null) {
            if (userSubmission.getUserEntity().getLanguageEnum().equals(LanguageEnum.ENGLISH)) {
                responseDTO.setAnswerText(userSubmission.getDraftText());
                responseDTO.setMediaLink(utility.convertToMediaLinkJSON(userSubmission.getMediaLink()));
            } else {
                responseDTO.setAnswerText(userSubmission.getDraftTextHi());
                responseDTO.setMediaLink(utility.convertToMediaLinkJSON(userSubmission.getMediaLinkHi()));
            }
            responseDTO.setUserId(userSubmission.getUserEntity().getUserId());
        }else{
            responseDTO.setAnswerText("");
            responseDTO.setMediaLink(utility.convertToMediaLinkJSON(userSubmission.getMediaLink()));
            responseDTO.setUserId(null);

        }
        if(userSubmission.getAuthor() != null) {
            authorDTO = getAuthorDTO(userSubmission.getAuthor());
        }
        responseDTO.setAuthor(authorDTO);
        responseDTO.setStoryImage(userSubmission.getStoryImage());
        responseDTO.setStatus(userSubmission.getStatus());
        responseDTO.setCreatedOn(userSubmission.getCreatedOn());
        responseDTO.setUpdatedOn(userSubmission.getUpdatedOn());
        responseDTO.setVisitorId(userSubmission.getVisitorId());
        responseDTO.setSubmissionPrompts(getSubmissionPrompts(userSubmission.getSubmissionId()));
        // Fetch the user ID from the submission
        Integer userId = spRepository.userId(userSubmission.getSubmissionId());
        List<QuestionMasterDTO> questionList = new ArrayList<>();
        boolean isUserIdNull = userId == null;
        UserEntity user = null;

        if (!isUserIdNull) {
            // If userId is not null, retrieve the UserEntity
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_DOES_NOT_EXIST));
        }
        List<QuestionMaster> questions = new ArrayList<>();
        if (!isUserIdNull) {
            // Add questions for the valid userId
            questions.addAll(qmRepository.findAllUnansweredPredefinedQuestionForSubmission(
                    QuestionModuleEnum.MY_STORY.ordinal(), userId));
        } else {
            // If userId is null, handle with default or visitor-related questions if applicable
            questions.addAll(qmRepository.findAllUnansweredPredefinedQuestionForSubmission(
                    QuestionModuleEnum.MY_STORY.ordinal(), null));
        }
        for (QuestionMaster questionMaster : questions) {
            String questionText;
            String placeholderText;

            if (isUserIdNull || (user != null && user.getLanguageEnum().equals(LanguageEnum.ENGLISH))) {
                questionText = questionMaster.getQuestionTextEn();
                placeholderText = questionMaster.getPlaceholderTextEn();
            } else {
                // User is not null and language is not Hindi
                questionText = questionMaster.getQuestionTextHi();
                placeholderText = questionMaster.getPlaceholderTextHi();
            }

            questionList.add(QuestionMasterDTO.builder()
                    .questionId(questionMaster.getQuestionId())
                    .questionModule(questionMaster.getQuestionModule().ordinal())
                    .questionType(questionMaster.getQuestionType().ordinal())
                    .questionText(questionText)
                    .placeholderText(placeholderText)
                    .build());
        }
        responseDTO.setQuestionMasterList(questionList);
        return responseDTO;
    }
    @Override
    @Transactional
    public SubmissionDTO addBasicDetails(UserSubmissionDTO userSubmissionDTO, int submissionId, String token, HttpServletRequest request) {
        if (token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
            Optional<Author> existingAuthor = Optional.ofNullable(authorsRepository.getAuthor(userSubmissionDTO.getUserId()));
            Author recentlyCreatedAuthor = authorsRepository.getRecentlyCreatedAuthor(userSubmissionDTO.getUserId());
            Author submissionAuthor;
            if (existingAuthor.isEmpty()) {
                submissionAuthor = updateAuthor(userSubmissionDTO, request);
                userSubmissionDTO.setAuthor(submissionAuthor);
            } else {
                short age = recentlyCreatedAuthor.getAuthorAge();
                short otherAge = userSubmissionDTO.getAuthor().getAuthorAge();
                if (!Objects.equals(recentlyCreatedAuthor.getAuthorName(), userSubmissionDTO.getAuthor().getAuthorName()) ||
                        !recentlyCreatedAuthor.getEmail().equals(userSubmissionDTO.getAuthor().getEmail()) ||
                        age != otherAge ||
                        !Objects.equals(recentlyCreatedAuthor.getUserMobile(), userSubmissionDTO.getAuthor().getUserMobile()) ||
                        !Objects.equals(recentlyCreatedAuthor.getAuthorAvatar(), userSubmissionDTO.getAuthor().getAuthorAvatar()) ||
                        recentlyCreatedAuthor.getAuthorGenderId().ordinal() != userSubmissionDTO.getAuthor().getAuthorGenderId().ordinal()) {
                    // Create a new author and link it with the submission
                    submissionAuthor = updateAuthor(userSubmissionDTO, request);
                    userSubmissionDTO.setAuthor(submissionAuthor);
                } else {
                    userSubmissionDTO.setAuthor(recentlyCreatedAuthor);
                }
            }
            UserSubmission savedSubmission = usRepository.save(mapUserSubmissionDTOToEntity(userSubmissionDTO, submissionId, request));
            return getSubmissionDTO(savedSubmission);
        }else {
            if(VisitorEnum.VISITOR.toString().equals(cookieManager.getUserTypeFromCookie(request))){
                Author submissionAuthor = updateAuthor(userSubmissionDTO,request);
                userSubmissionDTO.setAuthor(submissionAuthor);
                UserSubmission savedSubmission = usRepository.save(mapUserSubmissionDTOToEntity(userSubmissionDTO, submissionId, request));
                return getSubmissionDTO(savedSubmission);
            }
            return null;
        }
    }
    public UserSubmission mapUserSubmissionDTOToEntity(UserSubmissionDTO userSubmissionDTO, int submissionId, HttpServletRequest request) {
        boolean isVisitor = VisitorEnum.VISITOR.toString().equals(cookieManager.getUserTypeFromCookie(request));
        UserSubmission userSubmission = usRepository.findById(submissionId).orElseThrow(() -> new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR+submissionId));
        userSubmission.setSubmissionId(submissionId);
        userSubmission.setStoryTitle(userSubmissionDTO.getStoryTitle());
        userSubmission.setStoryDescription(userSubmissionDTO.getStoryDescription());
        userSubmission.setStoryImage(userSubmissionDTO.getStoryImage());
        userSubmission.setStatus(SubmissionStatus.DRAFT);
        Author submissionAuthor = new Author();
        submissionAuthor.setAuthorId(userSubmissionDTO.getAuthor().getAuthorId());
        submissionAuthor.setUsersId(isVisitor ? null : userSubmissionDTO.getUserId());
        submissionAuthor.setAuthorName(userSubmissionDTO.getAuthor().getAuthorName());
        submissionAuthor.setAuthorAge(userSubmissionDTO.getAuthor().getAuthorAge());
        submissionAuthor.setEmail(userSubmissionDTO.getAuthor().getEmail());
        submissionAuthor.setLocationName(userSubmissionDTO.getAuthor().getLocationName());
        submissionAuthor.setLocationId(userSubmissionDTO.getAuthor().getLocationId());
        submissionAuthor.setAuthorGenderId(userSubmissionDTO.getAuthor().getAuthorGenderId());
        submissionAuthor.setAuthorGenderName(userSubmissionDTO.getAuthor().getAuthorGenderName());
        if (userSubmissionDTO.getAuthor().getLocationId() != 0) {
            List<String> location = locationRepository.getLocation(userSubmissionDTO.getAuthor().getLocationId());
            String[] elementsArray = location.stream().flatMap(e -> Arrays.stream(e.split(","))).toArray(String[]::new);
            int totalCount = elementsArray.length;
            if (totalCount == 3) {
                submissionAuthor.setAuthorCityId(Integer.parseInt(elementsArray[0]));
                submissionAuthor.setAuthorStateId(Integer.parseInt(elementsArray[1]));
                submissionAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[2]));
            }
            if (totalCount == 2) {
                submissionAuthor.setAuthorStateId(Integer.parseInt(elementsArray[0]));
                submissionAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[1]));
            }
            if (totalCount == 1) {
                submissionAuthor.setAuthorCountryId(Integer.parseInt(elementsArray[0]));
            }
        }
        if (userSubmissionDTO.getAuthor().getLocationId() == 0) {
            submissionAuthor.setAuthorCountryId(1);
        }
        submissionAuthor.setUserMobile(userSubmissionDTO.getAuthor().getUserMobile());
        submissionAuthor.setAuthorAvatar(userSubmissionDTO.getAuthor().getAuthorAvatar());
        submissionAuthor.setAuthorType(isVisitor ? AuthorType.VISITOR : AuthorType.SUBMISSION_AUTHOR);
        submissionAuthor.setCreatedOn(LocalDateTime.now());
        submissionAuthor.setUpdatedOn(LocalDateTime.now());
        userSubmission.setAuthor(submissionAuthor);
        return userSubmission;
    }
    public List<SubmissionPromptDTO> getSubmissionPrompts(int userSubmissionId) {
        List<SubmissionPrompts> submissionPromptsList = this.spRepository.findByUserSubmission_SubmissionId(userSubmissionId);
        List<SubmissionPromptDTO> dtos = new ArrayList<>();
        if (submissionPromptsList.isEmpty()) {
            return Collections.emptyList();
        }
        for (SubmissionPrompts submissionPrompts : submissionPromptsList) {
            if (submissionPrompts.getUserSubmission() != null) {
                SubmissionPromptDTO submissionPromptDTO = new SubmissionPromptDTO();
                submissionPromptDTO.setSpId(submissionPrompts.getSpId());
                UserSubmission userSubmission = submissionPrompts.getUserSubmission();
                submissionPromptDTO.setSubmissionId(userSubmission.getSubmissionId());
                submissionPromptDTO.setQuestionId(submissionPrompts.getQuestionMaster() != null ?
                        submissionPrompts.getQuestionMaster().getQuestionId() : -1);
                submissionPromptDTO.setQuestionText(fetchQuestionText(submissionPrompts, submissionPrompts.getUserSubmission().getAuthor().getUsersId()));
                submissionPromptDTO.setQuestionOrder(submissionPrompts.getQuestionOrder());
                submissionPromptDTO.setAnswerText(submissionPrompts.getAnswerText());
                submissionPromptDTO.setPlaceholderText(fetchPlaceHolderText(submissionPrompts, submissionPrompts.getUserSubmission().getAuthor().getUsersId()));
                submissionPromptDTO.setCreatedOn(submissionPrompts.getCreatedOn());
                submissionPromptDTO.setUpdatedOn(submissionPrompts.getUpdatedOn());
                submissionPromptDTO.setMediaLink(utility.convertToMediaLinkJSON(submissionPrompts.getMediaLink()));
                dtos.add(submissionPromptDTO);
            }
        }
        return dtos;
    }
    private String fetchQuestionText(SubmissionPrompts submissionPrompts, int userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_DOES_NOT_EXIST));
        if (submissionPrompts.getQuestionMaster() != null) {
            return user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                    submissionPrompts.getQuestionMaster().getQuestionTextHi() :
                    submissionPrompts.getQuestionMaster().getQuestionTextEn();
        } else {
            return submissionPrompts.getQuestionText();
        }
    }
    private String fetchPlaceHolderText(SubmissionPrompts submissionPrompts, int userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_DOES_NOT_EXIST));
        if (submissionPrompts.getQuestionMaster() != null) {
            return user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                    submissionPrompts.getQuestionMaster().getPlaceholderTextHi() :
                    submissionPrompts.getQuestionMaster().getPlaceholderTextEn();
        } else {
            return null;
        }
    }
    @Override
    public List<SubmissionAdminDTO> getAllSubmissionForAdmin(String token) {
        List<UserSubmission> userSubmissions = usRepository.findAll();
        List<SubmissionAdminDTO> responseDTOs = new ArrayList<>();
        for (UserSubmission userSubmission : userSubmissions) {
            if (!userSubmission.getStatus().equals(SubmissionStatus.DRAFT)) {
                SubmissionAdminDTO responseDTO = getSubmissionForAdmin(userSubmission);
                responseDTOs.add(responseDTO);
            }
        }
        return responseDTOs;
    }
    @Override
    public SubmissionAdminDTO getSubmissionByIdForAdmin(int submissionId, String token) {
        Optional<UserSubmission> userSubmissionOptional = usRepository.findById(submissionId);
        if (userSubmissionOptional.isPresent()) {
            UserSubmission userSubmission = userSubmissionOptional.get();
            return getSubmissionForAdmin(userSubmission);
        } else {
            // Handle case when submission with given ID is not found
            throw new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR + submissionId);
        }
    }
    @Override
    public List<SubmissionDTO> getAllSubmission(String token) {
        List<UserSubmission> userSubmissions = usRepository.findAll();
        List<SubmissionDTO> responseDTOs = new ArrayList<>();
        for (UserSubmission userSubmission : userSubmissions) {
            if (!userSubmission.getStatus().equals(SubmissionStatus.DRAFT)) {
                SubmissionDTO responseDTO = getSubmissionDTO(userSubmission);
                responseDTOs.add(responseDTO);
            }
        }
        return responseDTOs;
    }
    @Override
    public SubmissionDTO getSubmissionById(int submissionId, String token, HttpServletRequest request) {
        Optional<UserSubmission> userSubmissionOptional = usRepository.findById(submissionId);
        if (userSubmissionOptional.isPresent()) {
            UserSubmission userSubmission = userSubmissionOptional.get();
            return getSubmissionDTO(userSubmission);
        } else {
            // Handle case when submission with given ID is not found
            throw new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR + submissionId);
        }
    }
    @Override
    public FeedbackDTO addFeedback(FeedbackDTO feedback, int submissionId, String token, Integer visitorId) {
            SubmissionFeedback submissionFeedback = processFeedback(feedback, submissionId);
            feedback.setFeedbackId(submissionFeedback.getFeedbackId());
            feedback.setQuestionId(submissionFeedback.getQuestions().getQuestionId());
            feedback.setSubmissionId(submissionId);
            feedback.setCreatedOn(submissionFeedback.getCreatedOn());
            feedback.setUpdatedOn(submissionFeedback.getUpdatedOn());
            feedback.setAnswerText(submissionFeedback.getAnswerText());
            feedback.setMediaLink(utility.convertToMediaLinkJSON(submissionFeedback.getMediaLink()));

            if (token != null) {
                int userId = Integer.parseInt(jwtUtils.extractUserId(token));
                feedback.setUserId(userId);
                Byte userLanguage = userRepository.getUserLanguage(userId);
                if (userLanguage == 1) {
                    feedback.setQuestionText(submissionFeedback.getQuestions().getQuestionTextHi());
                } else {
                    feedback.setQuestionText(submissionFeedback.getQuestions().getQuestionTextEn());
                }
            } else {
                Visitor visitor = visitorRepository.findById(visitorId)
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));

                byte preferredLanguage = (byte) visitor.getLanguageEnum().ordinal();

                feedback.setUserId(null);
                if(preferredLanguage == 1){
                    feedback.setQuestionText(submissionFeedback.getQuestions().getQuestionTextHi());
                }else{
                    feedback.setQuestionText(submissionFeedback.getQuestions().getQuestionTextEn());
                }
            }
            return feedback;
    }

    private SubmissionFeedback processFeedback(FeedbackDTO feedback, int submissionId) {
        QuestionMaster questionMaster = qmRepository.findById(feedback.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id " + feedback.getQuestionId()));
        UserSubmission submission = usRepository.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id " + submissionId));

        Optional<SubmissionFeedback> existingFeedback = feedbackRepository.getExistingFeedback(feedback.getQuestionId(), submissionId);
        SubmissionFeedback submissionFeedback;

        if (existingFeedback.isPresent()) {
            SubmissionFeedback existingFeedbackEntry = existingFeedback.get();
            existingFeedbackEntry.setAnswerText(feedback.getAnswerText());
            existingFeedbackEntry.setMediaLink(utility.convertMediaLinkToString(feedback.getMediaLink()));
            existingFeedbackEntry.setUpdatedOn(LocalDateTime.now());
            submissionFeedback = feedbackRepository.save(existingFeedbackEntry);
        } else {
            SubmissionFeedback newFeedbackEntry = new SubmissionFeedback();
            newFeedbackEntry.setUserSubmission(submission);
            newFeedbackEntry.setQuestions(questionMaster);
            newFeedbackEntry.setAnswerText(feedback.getAnswerText());
            newFeedbackEntry.setMediaLink(utility.convertMediaLinkToString(feedback.getMediaLink()));
            newFeedbackEntry.setCreatedOn(LocalDateTime.now());
            newFeedbackEntry.setUpdatedOn(LocalDateTime.now());
            submissionFeedback = feedbackRepository.save(newFeedbackEntry);
        }

        return submissionFeedback;
    }
    @Override
    public void deletePromptById(int promptId) {
        spRepository.deleteById(promptId);
    }
    private SubmissionPromptDTO getSubmissionPromptDTO(SubmissionPrompts savedSubmissionPrompts) {
        SubmissionPromptDTO submissionPromptDTO = new SubmissionPromptDTO();
        submissionPromptDTO.setSpId(savedSubmissionPrompts.getSpId());
        submissionPromptDTO.setSubmissionId(savedSubmissionPrompts.getUserSubmission().getSubmissionId());
        submissionPromptDTO.setQuestionId(savedSubmissionPrompts.getQuestionMaster() != null ?
                savedSubmissionPrompts.getQuestionMaster().getQuestionId() : -1);
        submissionPromptDTO.setQuestionText(fetchQuestionText(savedSubmissionPrompts, savedSubmissionPrompts.getUserSubmission().getUserEntity().getUserId()));
        submissionPromptDTO.setQuestionOrder(savedSubmissionPrompts.getQuestionOrder());
        submissionPromptDTO.setPlaceholderText(fetchPlaceHolderText(savedSubmissionPrompts, savedSubmissionPrompts.getUserSubmission().getAuthor().getUsersId()));
        submissionPromptDTO.setAnswerText(savedSubmissionPrompts.getAnswerText());
        submissionPromptDTO.setMediaLink(savedSubmissionPrompts.getMediaLink() != null ?
                utility.convertToMediaLinkJSON(savedSubmissionPrompts.getMediaLink()) : null);
        submissionPromptDTO.setCreatedOn(savedSubmissionPrompts.getCreatedOn());
        submissionPromptDTO.setUpdatedOn(savedSubmissionPrompts.getUpdatedOn());
        return submissionPromptDTO;
    }
    @Override
    public ResponseEntity<List<SubmissionPromptDTO>> getAllPrompts() {
        List<SubmissionPrompts> submissionPromptsList = this.spRepository.findAll();
        List<SubmissionPromptDTO> dtos = new ArrayList<>();
        for (SubmissionPrompts submissionPrompts : submissionPromptsList) {
            if (submissionPrompts.getUserSubmission() != null) {
                SubmissionPromptDTO submissionPromptDTO = new SubmissionPromptDTO();
                submissionPromptDTO.setSpId(submissionPrompts.getSpId());
                UserSubmission userSubmission = submissionPrompts.getUserSubmission();
                submissionPromptDTO.setSubmissionId(userSubmission.getSubmissionId());
                submissionPromptDTO.setQuestionId(submissionPrompts.getQuestionMaster() != null ?
                        submissionPrompts.getQuestionMaster().getQuestionId() : -1);
                submissionPromptDTO.setQuestionText(fetchQuestionText(submissionPrompts, submissionPrompts.getUserSubmission().getUserEntity().getUserId()));
                submissionPromptDTO.setQuestionOrder(submissionPrompts.getQuestionOrder());
                submissionPromptDTO.setPlaceholderText(fetchPlaceHolderText(submissionPrompts, submissionPrompts.getUserSubmission().getAuthor().getUsersId()));
                submissionPromptDTO.setAnswerText(submissionPrompts.getAnswerText());
                submissionPromptDTO.setMediaLink(utility.convertToMediaLinkJSON(submissionPrompts.getMediaLink()));
                submissionPromptDTO.setCreatedOn(submissionPrompts.getCreatedOn());
                submissionPromptDTO.setUpdatedOn(submissionPrompts.getUpdatedOn());
                dtos.add(submissionPromptDTO);
            }
        }
        return ResponseEntity.status(HttpStatus.OK).body(dtos);
    }
    @Override
    @Transactional
    public void updateStatus(int submissionId, SubmissionStatus newStatus) {
        // Retrieve the submission by ID from the database
        UserSubmission submission = usRepository.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId));
        // Update the status field
        submission.setStatus(newStatus);
        // Save the updated submission
        usRepository.save(submission);
    }
    public String stripHtmlTags(String html) {
        if (html == null) {
            return null;
        }
        return html.replaceAll("<[^>]*>", "").trim();
    }
    public void addStoryDescriptionWithLink(XWPFParagraph detailsPara, String storyDescription) {
        // Create a run for the text
        XWPFRun detailsRun = detailsPara.createRun();

        // Extract URL using regex
        String urlRegex = "(https?://[\\w.-]+(?:/[\\w.-]*)*)";
        Pattern pattern = Pattern.compile(urlRegex);
        Matcher matcher = pattern.matcher(storyDescription);

        String textWithoutUrl = storyDescription;
        String url = null;

        // Find the URL and separate it from the text
        if (matcher.find()) {
            url = matcher.group(0);
            textWithoutUrl = storyDescription.replace(url, "").trim();
        }
        detailsRun.setColor(ConstantWords.COLOUR_CODE);
        detailsRun.setFontFamily(ConstantWords.CALIBRI);
        detailsRun.setFontSize(12);
        detailsRun.addBreak();
        // Set the text before the URL
        detailsRun.setText("Story description - " + textWithoutUrl + " ");

        // Create hyperlink if URL is found
        if (url != null) {
            XWPFHyperlinkRun hyperlinkRun = detailsPara.createHyperlinkRun(url);
            hyperlinkRun.setText(url);
            hyperlinkRun.setUnderline(UnderlinePatterns.SINGLE);
            hyperlinkRun.setFontFamily(ConstantWords.CALIBRI);
            hyperlinkRun.setColor("0000FF"); // Blue color for hyperlink
            hyperlinkRun.setBold(true);
        }
    }
    @Override
    public ByteArrayInputStream generateWordDocument(SubmissionDTO submissionDTO, ReportDTO baseUrl) throws IOException {
        //To Create a Word document
        try (XWPFDocument doc = new XWPFDocument()) {
            //Basic story details paragraph and its data
            XWPFParagraph detailsPara = doc.createParagraph();
            XWPFRun detailsParaRun1 = detailsPara.createRun();
            detailsParaRun1.setBold(true);
            detailsParaRun1.setFontFamily(ConstantWords.CALIBRI);
            detailsParaRun1.setFontSize(14);
            detailsParaRun1.setText("Basic story details");
            detailsParaRun1.addBreak();
            XWPFRun detailsParaRun2 = detailsPara.createRun();
            detailsParaRun2.setColor(ConstantWords.COLOUR_CODE);
            detailsParaRun2.setFontFamily(ConstantWords.CALIBRI);
            detailsParaRun2.setFontSize(12);
            detailsParaRun2.setText("Story title - " + (submissionDTO.getStoryTitle() != null ? submissionDTO.getStoryTitle() : "--"));
            detailsParaRun2.addBreak();
            XWPFParagraph storyDescriptionTitlePara = doc.createParagraph();
            XWPFRun storyDescriptionTitleRun = storyDescriptionTitlePara.createRun();
            storyDescriptionTitleRun.setText("Story Description - ");
            storyDescriptionTitleRun.setFontFamily(ConstantWords.CALIBRI);
            storyDescriptionTitleRun.setFontSize(12);

            // Create a new paragraph for the actual story description
            XWPFParagraph storyDescriptionPara = doc.createParagraph();
            String storyDescription = submissionDTO.getStoryDescription();
            processStoryDescription(storyDescriptionPara, storyDescription);

            XWPFParagraph authorNamePara = doc.createParagraph();
            XWPFRun authorNameRun = authorNamePara.createRun();
            authorNameRun.setColor(ConstantWords.COLOUR_CODE);
            authorNameRun.setFontFamily(ConstantWords.CALIBRI);
            authorNameRun.setFontSize(12);
            authorNameRun.setText("Name - " + submissionDTO.getAuthor().getAuthorName());
            XWPFParagraph detailsPara2 = doc.createParagraph();
            XWPFRun detailsParaRunLink = detailsPara2.createRun();
            detailsParaRunLink.setColor(ConstantWords.COLOUR_CODE);
            detailsParaRunLink.setFontFamily(ConstantWords.CALIBRI);
            detailsParaRunLink.setFontSize(12);
            if (submissionDTO.getStoryImage() != null) {
                XWPFHyperlinkRun hyperLinkRun = createHyperlinkRun(detailsPara2, baseUrl.getBaseUrl() + ConstantWords.MEDIA_FILE_PATH + submissionDTO.getStoryImage());
                detailsParaRunLink.setText("Featured image - ");
                hyperLinkRun.setText(submissionDTO.getStoryImage());
                hyperLinkRun.setColor(ConstantWords.LINK_COLOUR_CODE);
                hyperLinkRun.setUnderline(UnderlinePatterns.SINGLE);
                hyperLinkRun.setBold(true);
                hyperLinkRun.setFontFamily(ConstantWords.CALIBRI);
                hyperLinkRun.setFontSize(12);
                hyperLinkRun.addBreak();
            } else {
                detailsParaRunLink.setText("Featured image - --");
                detailsParaRunLink.addBreak();
            }
            XWPFRun detailsParaRunLink2 = detailsPara2.createRun();
            detailsParaRunLink2.setColor(ConstantWords.COLOUR_CODE);
            detailsParaRunLink2.setFontFamily(ConstantWords.CALIBRI);
            detailsParaRunLink2.setFontSize(12);
            if (submissionDTO.getAuthor().getAuthorAvatar() != null) {
                if (!Pattern.matches("\\d{1,2}", submissionDTO.getAuthor().getAuthorAvatar())) {
                    XWPFHyperlinkRun hyperLinkRun = createHyperlinkRun(detailsPara2, baseUrl.getBaseUrl() + ConstantWords.MEDIA_FILE_PATH + submissionDTO.getAuthor().getAuthorAvatar());
                    detailsParaRunLink2.setText("Avatar - ");
                    hyperLinkRun.setText(submissionDTO.getAuthor().getAuthorAvatar());
                    hyperLinkRun.setColor(ConstantWords.LINK_COLOUR_CODE);
                    hyperLinkRun.setUnderline(UnderlinePatterns.SINGLE);
                    hyperLinkRun.setBold(true);
                    hyperLinkRun.setFontFamily(ConstantWords.CALIBRI);
                    hyperLinkRun.setFontSize(12);
                    hyperLinkRun.addBreak();
                } else {
                    detailsParaRunLink2.setText("Avatar - " + submissionDTO.getAuthor().getAuthorAvatar());
                }
            } else {
                detailsParaRunLink2.setText("Avatar - --");
            }
            XWPFParagraph detailsPara3 = doc.createParagraph();
            XWPFRun detailsParaRun3 = detailsPara3.createRun();
            detailsParaRun3.setColor(ConstantWords.COLOUR_CODE);
            detailsParaRun3.setFontFamily(ConstantWords.CALIBRI);
            detailsParaRun3.setFontSize(12);
            detailsParaRun3.setText("Age - " + submissionDTO.getAuthor().getAuthorAge());
            detailsParaRun3.addBreak();
            detailsParaRun3.setText("Where do you live - " + (submissionDTO.getAuthor().getLocationName() != null ? submissionDTO.getAuthor().getLocationName() : "--"));
            detailsParaRun3.addBreak();
            detailsParaRun3.setText("Gender - " + GenderEnum.values()[submissionDTO.getAuthor().getAuthorGenderId()]);
            detailsParaRun3.addBreak();
            detailsParaRun3.setText("Phone number - " + (submissionDTO.getAuthor().getUserMobile() > 0 ? submissionDTO.getAuthor().getUserMobile() : "--"));
            detailsParaRun3.addBreak();
            //Tell my story paragraph with submission prompts and its contents
            XWPFParagraph tellMyStoryPara = doc.createParagraph();
            tellMyStoryPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun storyParaRun = tellMyStoryPara.createRun();
            storyParaRun.setBold(true);
            storyParaRun.setFontFamily(ConstantWords.CALIBRI);
            storyParaRun.setFontSize(19);
            storyParaRun.setText("Tell my story");
            storyParaRun.addBreak();
            //To gets the submission prompts according to question order
            List<SubmissionPromptDTO> prompts = Optional.ofNullable(submissionDTO.getSubmissionPrompts())
                    .orElseGet(ArrayList::new);
            prompts.sort(Comparator.comparingInt(SubmissionPromptDTO::getQuestionOrder));
            for (SubmissionPromptDTO prompt : prompts) {
                XWPFParagraph promptPara = doc.createParagraph();
                XWPFRun prompt1 = promptPara.createRun();
                prompt1.setBold(true);
                prompt1.setFontFamily(ConstantWords.CALIBRI);
                prompt1.setFontSize(13.5);
                prompt1.setText(prompt.getQuestionText());
                prompt1.addBreak();
                XWPFRun content = promptPara.createRun();
                content.setFontFamily(ConstantWords.CALIBRI);
                content.setFontSize(11.5);
                content.setText(prompt.getAnswerText());
                content.addBreak();
            }
            //Media upload link paragraph
            XWPFParagraph mediaPara = doc.createParagraph();
            XWPFRun mediaParaRun = mediaPara.createRun();
            mediaParaRun.setBold(true);
            mediaParaRun.setFontFamily(ConstantWords.CALIBRI);
            mediaParaRun.setFontSize(14);
            mediaParaRun.setText("Media upload");
            mediaParaRun.addBreak();
            if (submissionDTO.getMediaLink() != null && !submissionDTO.getMediaLink().isEmpty()) {
                for (MediaLinksDTO linksDTO : submissionDTO.getMediaLink()) {
                    XWPFHyperlinkRun hyperlinkrun = createHyperlinkRun(mediaPara, baseUrl.getBaseUrl() + ConstantWords.MEDIA_FILE_PATH + linksDTO.getLinkUrl());
                    hyperlinkrun.setText(linksDTO.getLinkText());
                    hyperlinkrun.setColor(ConstantWords.LINK_COLOUR_CODE);
                    hyperlinkrun.setUnderline(UnderlinePatterns.SINGLE);
                    hyperlinkrun.setBold(true);
                    hyperlinkrun.setFontFamily(ConstantWords.CALIBRI);
                    hyperlinkrun.setFontSize(12);
                    hyperlinkrun.addBreak();
                }
            }
            List<SubmissionPromptDTO> submissionPromptsList = Optional.ofNullable(submissionDTO.getSubmissionPrompts())
                    .orElseGet(ArrayList::new);
            for (SubmissionPromptDTO submissionPrompts : submissionPromptsList) {
                if (submissionPrompts.getMediaLink() != null && !submissionPrompts.getMediaLink().isEmpty()) {
                    for (MediaLinksDTO link : submissionPrompts.getMediaLink()) {
                        XWPFHyperlinkRun hyperlinkrun = createHyperlinkRun(mediaPara, baseUrl.getBaseUrl() + ConstantWords.MEDIA_FILE_PATH + link.getLinkUrl());
                        hyperlinkrun.setText(link.getLinkText());
                        hyperlinkrun.setColor(ConstantWords.LINK_COLOUR_CODE);
                        hyperlinkrun.setUnderline(UnderlinePatterns.SINGLE);
                        hyperlinkrun.setBold(true);
                        hyperlinkrun.setFontFamily(ConstantWords.CALIBRI);
                        hyperlinkrun.setFontSize(12);
                        hyperlinkrun.addBreak();
                    }
                }
            }
            String lastSavedTime = null;
            if (submissionDTO.getUpdatedOn() != null) {
                DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
                LocalDateTime dateTime = LocalDateTime.parse(submissionDTO.getUpdatedOn().toString(), inputFormatter);
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                lastSavedTime = dateTime.format(outputFormatter);
            }
            //Last saved submission story
            XWPFParagraph savedTime = doc.createParagraph();
            savedTime.setAlignment(ParagraphAlignment.RIGHT);
            XWPFRun timeRun = savedTime.createRun();
            timeRun.setBold(true);
            timeRun.setFontFamily(ConstantWords.CALIBRI);
            timeRun.setFontSize(11.5);
            timeRun.setText("Last saved at " + (lastSavedTime != null ? lastSavedTime : "---"));
            timeRun.addBreak();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            doc.write(b);
            return new ByteArrayInputStream(b.toByteArray());
        }
    }
    private void processStoryDescription(XWPFParagraph paragraph, String storyDescription) {
        String cleanedDescription = storyDescription.replace("<div>", "").replace("</div>", "").replace("<b>", "").replace("<i>", "")
                .replace("</i>", "").replace("<u>", "").replace("</u>", "").replace("</b>", "")
                .replace("<strike>", "").replace("</strike>", "").trim();
        String[] parts = cleanedDescription.split("<br>");
        String urlRegex = "(https?://[\\w-]+(\\.[\\w-]+)+(/\\S*)?)|(www\\.[\\w-]+(\\.[\\w-]+)+(/\\S*)?)|(https?://[\\w-]+(\\.[\\w-]+)+(/\\S*)?)";
        Pattern urlPattern = Pattern.compile(urlRegex);
        for (String part : parts) {
            // Process <a> tags to create hyperlinks
            Matcher linkMatcher = Pattern.compile("<a href=\"(.*?)\".*?>(.*?)</a>").matcher(part);
            while (linkMatcher.find()) {
                // Before link
                String textBeforeLink = part.substring(0, linkMatcher.start());
                if (!textBeforeLink.isEmpty()) {
                    XWPFRun runBeforeLink = paragraph.createRun();
                    runBeforeLink.setText(textBeforeLink);
                }

                // Hyperlink
                String linkUrl = linkMatcher.group(1);
                String linkText = linkMatcher.group(2);
                XWPFHyperlinkRun hyperlinkRun = paragraph.createHyperlinkRun(linkUrl);
                hyperlinkRun.setText(linkText);
                hyperlinkRun.setColor(ConstantWords.LINK_COLOUR_CODE);
                hyperlinkRun.setUnderline(UnderlinePatterns.SINGLE);
                hyperlinkRun.setBold(true);
                hyperlinkRun.setFontFamily(ConstantWords.CALIBRI);
                hyperlinkRun.setFontSize(12);

                // Update the part to remove processed text
                part = part.substring(linkMatcher.end());
                linkMatcher = Pattern.compile("<a href=\"(.*?)\".*?>(.*?)</a>").matcher(part);
            }
            Matcher urlMatcher = urlPattern.matcher(part);
            while (urlMatcher.find()) {
                // Before link
                String textBeforeUrl = part.substring(0, urlMatcher.start());
                if (!textBeforeUrl.isEmpty()) {
                    XWPFRun runBeforeUrl = paragraph.createRun();
                    runBeforeUrl.setFontFamily(ConstantWords.CALIBRI);
                    runBeforeUrl.setFontSize(12);
                    runBeforeUrl.setText(textBeforeUrl);
                }

                // Hyperlink
                String url = urlMatcher.group(0);
                XWPFHyperlinkRun hyperlinkRun = paragraph.createHyperlinkRun(url);
                hyperlinkRun.setText(url);
                hyperlinkRun.setColor(ConstantWords.LINK_COLOUR_CODE);
                hyperlinkRun.setUnderline(UnderlinePatterns.SINGLE);
                hyperlinkRun.setBold(true);
                hyperlinkRun.setFontFamily(ConstantWords.CALIBRI);
                hyperlinkRun.setFontSize(12);

                // Update the part to remove processed text
                part = part.substring(urlMatcher.end());
                urlMatcher = urlPattern.matcher(part);
            }

            // Remaining text after the last link
            if (!part.isEmpty()) {
                XWPFRun runAfterLink = paragraph.createRun();
                runAfterLink.setFontFamily(ConstantWords.CALIBRI);
                runAfterLink.setFontSize(12);
                runAfterLink.setText(part);
            }

            // Add line break for the new paragraph
            paragraph.createRun().addBreak();
        }
    }


    @Override
    @Transactional
    public SubmissionDTO copyMyNotesToUserSubmission(String token, NoteDTO noteDTO) {
        List<PromptDTO> notesAnsweredPrompts = noteDTO.getPrompts();
        UserSubmission userSubmission = usRepository.getDraftSubmissionByUserId(noteDTO.getUserId());
        if (userSubmission != null) {
            // add my notes prompts to submission prompts
            if (Boolean.FALSE.equals(userSubmission.getIsCopied())) {
                userSubmission.setIsCopied(true);
                userSubmission.setSubmissionPrompts(setSubmissionPromptsFromPromptDTO(userSubmission, notesAnsweredPrompts));
                userSubmission.setUpdatedOn(LocalDateTime.now());
                UserSubmission updatedSubmission = usRepository.save(userSubmission);
                return getSubmissionDTO(updatedSubmission);
            }
            return getSubmissionDTO(userSubmission);
        }
        return null;
    }
    private List<SubmissionPrompts> setSubmissionPromptsFromPromptDTO(UserSubmission userSubmission, List<PromptDTO> notesAnsweredPrompts) {
        List<SubmissionPrompts> submissionPrompts = userSubmission.getSubmissionPrompts();
        for (PromptDTO promptDTO : notesAnsweredPrompts) {
            SubmissionPrompts submissionPrompt = new SubmissionPrompts();
            submissionPrompt.setUserSubmission(userSubmission);
            QuestionMaster questionMaster = qmRepository.findById(promptDTO.getQuestionId()).orElse(null);
            submissionPrompt.setQuestionMaster(questionMaster);
            submissionPrompt.setQuestionText(promptDTO.getQuestionText());
            submissionPrompt.setQuestionOrder(promptDTO.getQuestionOrder());
            submissionPrompt.setAnswerText(promptDTO.getAnswerText());
            submissionPrompt.setMediaLink(utility.convertMediaLinkToString(promptDTO.getMediaLink()));
            SubmissionPrompts saved = spRepository.save(submissionPrompt);
            submissionPrompts.add(saved);
        }
        return submissionPrompts;
    }
    @Override
    public SubmissionDTO getSubmissionByUserId(String token, HttpServletRequest request, Integer visitorId) {
        if(token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
            UserSubmission userSubmission = usRepository.getDraftSubmissionByUserId(Integer.parseInt(jwtUtils.extractUserId(token)));
            if (userSubmission != null) {
                return getSubmissionDTO(userSubmission);
            }
            if(visitorId != null){
                return getSubmissionDtoForUser(token, visitorId);
            }
            else{
                return getSubmissionDtoForUser(token, null);
            }
        }else{
            return getSubmissionDtoForUser(null, visitorId);
        }
    }
    @Override
    public SubmissionDTO fetchSubmissionByUserId(String token, int submissionId, HttpServletRequest request, Integer userId, Integer visitorId) {
            UserSubmission userSubmission;
            if (token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
                if(userId != null){
                    userSubmission = usRepository.findSubmissionByUserIdAndSubmissionId(userId, submissionId);
                }else if(visitorId != null){
                    userSubmission = usRepository.findSubmissionByVisitorIdAndSubmissionId(visitorId, submissionId);
                } else {
                    userId = Integer.parseInt(jwtUtils.extractUserId(token));
                    userSubmission = usRepository.findSubmissionByUserIdAndSubmissionId(userId, submissionId);
                }
                if (userSubmission != null) {
                    return getSubmissionDTO(userSubmission);
                }
            }
            return null;
    }
    @Override
    public ResponseEntity<Object> submitStory(String token, int submissionId, HttpServletRequest request) {
        String submissionType = "";
        String recipient = "";
        long recipientMobile=0;
        try {
            Optional<UserSubmission> submission = usRepository.findById(submissionId);
            if (submission.isPresent()) {
                if (submission.get().getAuthor() == null) {
                    throw new EntityNotFoundException("Author not Found");
                }
                //create a clone
                submission.get().setStatus(SubmissionStatus.SUBMITTED);
                submission.get().setUpdatedOn(LocalDateTime.now());
                usRepository.save(submission.get());
                if(submission.get().getAuthor().getEmail() != null){
                    submissionType = "EMAIL";
                    recipient = submission.get().getAuthor().getEmail();
                }else{
                    throw new IllegalArgumentException("Both email and mobile cannot be null");
                }
                notificationService.sendAdminNotification(submissionType, recipient, false,recipientMobile,
                        submission.get().getStoryTitle(),submission.get().getAuthor().getAuthorName(),
                        submission.get().getAuthor().getAuthorAge(), submission.get().getUserEntity().getUserCommunity(),
                        submission.get().getUserEntity().getUserEmail(),submission.get().getUserEntity().getUserMobile());
                notificationService.sendNotification(submissionType,recipient, false, recipientMobile, submission.get().getAuthor().getAuthorName());
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Story submitted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Submission not found"));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage()));
        }
    }
    @Override
    public List<SubmissionPromptDTO> reorderSubmissionPrompts(List<SubmissionPromptDTO> prompts) {
        List<SubmissionPrompts> reorderedSubmissionPrompts = new ArrayList<>();
        List<SubmissionPromptDTO> submissionPromptDTOS = new ArrayList<>();
        if (prompts != null && !prompts.isEmpty()) {
            for (SubmissionPromptDTO submissionPromptDTO : prompts) {
                SubmissionPrompts submissionPrompt = spRepository.findById(submissionPromptDTO.getSpId()).orElseThrow(() -> new ResourceNotFoundException("spId not found"));
                submissionPrompt.setQuestionOrder(submissionPromptDTO.getQuestionOrder());
                reorderedSubmissionPrompts.add(spRepository.save(submissionPrompt));
            }
        }
        List<SubmissionPrompts> promptsList = reorderedSubmissionPrompts.stream().sorted(Comparator.comparingInt(SubmissionPrompts::getQuestionOrder)).toList();
        for (SubmissionPrompts submissionPrompts : promptsList) {
            submissionPromptDTOS.add(getSubmissionPromptDTO(submissionPrompts));
        }
        return submissionPromptDTOS;
    }
    @Override
    public SubmissionDTO createUserSubmission(String token, HttpServletRequest request, MyStoryDto myStoryDto, Integer visitorId) {
        if (token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
            List<Object[]> userSubmission = usRepository.findSubmissionByUserId(Integer.parseInt(jwtUtils.extractUserId(token)));
            if (userSubmission.isEmpty()) {
                UserSubmission newUserSubmission = new UserSubmission();
                UserEntity user = userRepository.findById(Integer.parseInt(jwtUtils.extractUserId(token)))
                        .orElseThrow(() -> new EntityNotFoundException("User not found with id :" + Integer.parseInt(jwtUtils.extractUserId(token))));
                newUserSubmission.setUserEntity(user);
                newUserSubmission.setSubmissionPrompts(new ArrayList<>());
                newUserSubmission.setStatus(SubmissionStatus.DRAFT);
                newUserSubmission.setIsCopied(false);
                newUserSubmission.setCreatedOn(LocalDateTime.now());
                //create new author for user
                Author author = new Author();
                author.setAuthorName(user.getUserName());
                author.setLocationName(user.getLocationName());
                author.setAuthorGenderId(user.getUserGenderId());
                author.setAuthorGenderName(user.getUserGenderId().name());
                author.setUserMobile(user.getUserMobile());
                author.setAuthorAge(user.getUserAge());
                author.setAuthorType(AuthorType.SUBMISSION_AUTHOR);
                author.setEmail(user.getUserEmail());
                author.setCreatedOn(LocalDateTime.now());
                author.setUsersId(user.getUserId());
                Author savedAuthor = authorsRepository.save(author);
                newUserSubmission.setAuthor(savedAuthor);
                UserSubmission updatedSubmission = usRepository.save(newUserSubmission);
                SubmissionDTO submissionDTO = getSubmissionDTO(updatedSubmission);
                List<QuestionMasterDTO> questionsList = new ArrayList<>();
                questionsList.addAll(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.MY_NOTES.ordinal(), Integer.parseInt(jwtUtils.extractUserId(token)), LanguageEnum.ENGLISH.ordinal()));
                questionsList.addAll(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.STORY_SUBMISSION.ordinal(), Integer.parseInt(jwtUtils.extractUserId(token)), LanguageEnum.ENGLISH.ordinal()));
                submissionDTO.setQuestionMasterList(questionsList);
                return submissionDTO;
            }
            return null;
        } else {
            if(VisitorEnum.VISITOR.toString().equals(cookieManager.getUserTypeFromCookie(request))) {

                Visitor visitor = visitorRepository.findById(visitorId)
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));

                int preferredLanguage = visitor.getLanguageEnum().ordinal();

                // Handle visitor
                UserSubmission newVisitorSubmission = new UserSubmission();
                newVisitorSubmission.setSubmissionPrompts(new ArrayList<>());
                newVisitorSubmission.setUserEntity(null);
                newVisitorSubmission.setStatus(SubmissionStatus.DRAFT);
                newVisitorSubmission.setIsCopied(false);
                newVisitorSubmission.setCreatedOn(LocalDateTime.now());
                newVisitorSubmission.setStoryTitle(myStoryDto.getStoryTitle());
                newVisitorSubmission.setStoryDescription(myStoryDto.getStoryDescription());
                newVisitorSubmission.setStoryImage(myStoryDto.getStoryImage());
                // Create and set author
                Author author = new Author();
                author.setAuthorName(myStoryDto.getAuthorName() != null
                        ? myStoryDto.getAuthorName()
                        : "Anonymous");
                author.setLocationName(myStoryDto.getLocationName());
                GenderEnum genderEnum = GenderEnum.values()[myStoryDto.getGenderId()];
                author.setAuthorGenderId(genderEnum);
                author.setAuthorGenderName(genderEnum.name());
                author.setUserMobile(myStoryDto.getMobile());
                author.setAuthorAge(myStoryDto.getAge());
                author.setAuthorAvatar(myStoryDto.getAuthorAvatar());
                author.setAuthorType(AuthorType.VISITOR);
                author.setEmail(myStoryDto.getEmail());
                author.setCreatedOn(LocalDateTime.now());
                author.setUsersId(null);
                Author savedAuthor = authorsRepository.save(author);
                newVisitorSubmission.setAuthor(savedAuthor);
                UserSubmission updatedSubmission = usRepository.save(newVisitorSubmission);
                SubmissionDTO submissionDTO = getSubmissionDTO(updatedSubmission);
                List<QuestionMasterDTO> questionsList = new ArrayList<>();
                questionsList.addAll(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.STORY_SUBMISSION.ordinal(), null, preferredLanguage));
                questionsList.addAll(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.MY_NOTES.ordinal(), null, preferredLanguage));
                submissionDTO.setQuestionMasterList(questionsList);
                return submissionDTO;
            }
            else {
                return null;
            }
        }
    }
    static XWPFHyperlinkRun createHyperlinkRun(XWPFParagraph paragraph, String uri) {
        String rId = paragraph.getDocument().getPackagePart().addExternalRelationship(
                uri,
                XWPFRelation.HYPERLINK.getRelation()
        ).getId();
        CTHyperlink cthyperLink = paragraph.getCTP().addNewHyperlink();
        cthyperLink.setId(rId);
        cthyperLink.addNewR();
        return new XWPFHyperlinkRun(
                cthyperLink,
                cthyperLink.getRArray(0),
                paragraph
        );
    }
    @Override
    public ResponseEntity<Map<String, String>> checkExistenceOfSubmission(String token) {
        Map<String, String> response = new HashMap<>();
        int userId;
        userId = Integer.parseInt(jwtUtils.extractUserId(token));
        UserSubmission userSubmission = usRepository.getDraftSubmissionByUserId(userId);
        if (userSubmission == null) {
            response.put(NOTE_EXIST, "Submission not found!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        List<Object[]> submissionPrompts = usRepository.findPromptBySubmissionId(userSubmission.getSubmissionId());
        if (submissionPrompts != null && !submissionPrompts.isEmpty()) {
            response.put(NOTE_EXIST, "True");
        } else {
            response.put(NOTE_EXIST, "False");
        }
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @Override
    public void deleteSubmissionPrompt(String token) {
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));
        UserSubmission userSubmission = usRepository.getDraftSubmissionByUserId(userId);
        List<Object[]> submissionPrompts = usRepository.findPromptBySubmissionId(userSubmission.getSubmissionId());
        if (!submissionPrompts.isEmpty()) {
            userRepository.deleteSubmissionPromptBySubmissionId(userSubmission.getSubmissionId());
            userSubmission.setIsCopied(false);
            usRepository.save(userSubmission);
        }
    }
    @Override
    public ResponseEntity<Object> draftStory(String token, int submissionId, HttpServletRequest request) {
        try {
            if(token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
                Optional<UserSubmission> submission = usRepository.findById(submissionId);
                if (submission.isPresent()) {
                    if (submission.get().getAuthor() == null) {
                        throw new EntityNotFoundException("Author not Found");
                    }
                    //create a clone
                    submission.get().setStatus(SubmissionStatus.DRAFT);
                    submission.get().setUpdatedOn(LocalDateTime.now());
                    usRepository.save(submission.get());
                    return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Story drafting was completed successfully."));
                }
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Submission not found"));
            }else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse("Visitor cannot access this feature"));
            }
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage()));
        }
    }
    @Override
    public SubmissionDTO getSubmissionByIdForUser(int submissionId, String token, HttpServletRequest request) {
        Optional<?> checkUserSubmission = Optional.ofNullable(usRepository.findSubmissionByUserIdAndSubmissionId(Integer.parseInt(jwtUtils.extractUserId(token)), submissionId));
        if(checkUserSubmission.isPresent()) {
            Optional<UserSubmission> userSubmissionOptional = usRepository.findById(submissionId);
            if (userSubmissionOptional.isPresent()) {
                UserSubmission userSubmission = userSubmissionOptional.get();
                return getSubmissionDTO(userSubmission);
            } else {
                // Handle case when submission with given ID is not found
                throw new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR + submissionId);
            }
        }else{
            throw new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR + submissionId);
        }
    }
}
