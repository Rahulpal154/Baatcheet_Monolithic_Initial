package in.lattice.baatcheet.user.service.impl;
import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.enums.AuthorType;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.common.MyStoryDto;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.story.service.NotificationService;
import in.lattice.baatcheet.user.dto.QuestionMasterDTO;
import in.lattice.baatcheet.user.dto.SubmissionDTO;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.entity.UserSubmission;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.enums.QuestionModuleEnum;
import in.lattice.baatcheet.user.enums.StoryType;
import in.lattice.baatcheet.user.enums.SubmissionStatus;
import in.lattice.baatcheet.user.repository.AuthorsRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.user.repository.UserSubmissionRepository;
import in.lattice.baatcheet.user.service.MyStoryService;
import in.lattice.baatcheet.user.utils.UserUtility;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

import static in.lattice.baatcheet.constants.ErrorMessage.VISITOR_NOT_FOUND_EXCEPTION;

@Service
public class MyStoryServiceImpl implements MyStoryService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final UserSubmissionRepository userSubmissionRepository;
    private final AuthorsRepository authorsRepository;
    private final TellStoryServiceImpl tellStoryServiceImpl;
    private final UserUtility utility;
    private final VisitorRepository visitorRepository;
    private final NotificationService notificationService;
    public MyStoryServiceImpl(UserRepository userRepository, JwtUtil jwtUtil, UserSubmissionRepository userSubmissionRepository,
                              AuthorsRepository authorsRepository, TellStoryServiceImpl tellStoryServiceImpl,
                              UserUtility utility, VisitorRepository visitorRepository,NotificationService notificationService) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.userSubmissionRepository = userSubmissionRepository;
        this.authorsRepository = authorsRepository;
        this.tellStoryServiceImpl = tellStoryServiceImpl;
        this.utility = utility;
        this.visitorRepository = visitorRepository;
        this.notificationService = notificationService;
    }
    @Override
    public ResponseEntity<Object> createStory(String token, MyStoryDto storyDto, Integer visitorId) {
        Map<Object, String> map = new HashMap<>();
        String submissionType = "";
        String recipient = "";
        long recipientMobile = 0;
        String name = "";
        try {
            if (token != null) {
                int userId = Integer.parseInt(jwtUtil.extractUserId(token));
                UserEntity user = userRepository.findById(userId)
                        .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_NOT_FOUND_ERROR + userId));
                if (user != null) {
                    UserSubmission newUserSubmission = new UserSubmission();
                    newUserSubmission.setUserEntity(user);
                    newUserSubmission.setSubmissionPrompts(new ArrayList<>());
                    newUserSubmission.setStatus(SubmissionStatus.values()[storyDto.getStoryStatus()]);
                    newUserSubmission.setIsCopied(false);
                    newUserSubmission.setCreatedOn(LocalDateTime.now());
                    newUserSubmission.setUpdatedOn(LocalDateTime.now());
                    UserSubmission existingUserSubmission = userSubmissionRepository.findAuthor(userId);
                    Author author;
                    if (existingUserSubmission != null) {
                        author = authorsRepository.findById(existingUserSubmission.getAuthor().getAuthorId())
                                .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.AUTHOR_NOT_FOUND_ERROR + existingUserSubmission.getAuthor().getAuthorId()));
                        Author savedAuthor = updateAuthorDetails(author, storyDto, user);
                        newUserSubmission.setAuthor(savedAuthor);
                    }else{
                        Author newAuthor = new Author();
                        newAuthor.setAuthorName(storyDto.getAuthorName());
                        newAuthor.setAuthorAvatar(storyDto.getAuthorAvatar());
                        newAuthor.setLocationId(storyDto.getLocationId());
                        newAuthor.setLocationName(storyDto.getLocationName());
                        newAuthor.setAuthorGenderId(GenderEnum.values()[storyDto.getGenderId()]);
                        newAuthor.setAuthorGenderName(GenderEnum.values()[storyDto.getGenderId()].name());
                        newAuthor.setUserMobile(storyDto.getMobile());
                        newAuthor.setAuthorAge(storyDto.getAge());
                        newAuthor.setAuthorType(AuthorType.SUBMISSION_AUTHOR);
                        newAuthor.setEmail(storyDto.getEmail());
                        newAuthor.setCreatedOn(LocalDateTime.now());
                        newAuthor.setUsersId(user.getUserId());
                        Author savedAuthor = authorsRepository.save(newAuthor);
                        newUserSubmission.setAuthor(savedAuthor);
                    }
                    newUserSubmission.setStoryType(StoryType.values()[storyDto.getStoryType()]);
                    newUserSubmission.setStoryTitle(storyDto.getStoryTitle());
                    newUserSubmission.setStoryDescription(storyDto.getStoryDescription());
                    newUserSubmission.setStoryImage(storyDto.getStoryImage());
                    newUserSubmission.setMediaLink(utility.convertMediaLinkToString(storyDto.getMediaLink()));
                    newUserSubmission.setMediaLinkHi(utility.convertMediaLinkToString(storyDto.getMediaLinkHi()));
                    UserSubmission updatedSubmission = userSubmissionRepository.save(newUserSubmission);
                    SubmissionDTO submissionDTO = tellStoryServiceImpl.getSubmissionDTO(updatedSubmission);
                    List<QuestionMasterDTO> questionsList = new ArrayList<>(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.MY_STORY.ordinal(), userId, LanguageEnum.ENGLISH.ordinal()));
                    submissionDTO.setQuestionMasterList(questionsList);
                    return ResponseEntity.status(HttpStatus.OK).body(submissionDTO);
                } else {
                    map.put(ErrorMessage.MESSAGE_VAR, "User not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
                }
            }else {

                Visitor visitor = visitorRepository.findById(visitorId)
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));

                int preferredLanguage = visitor.getLanguageEnum().ordinal();

                // Handle visitor
                UserSubmission newVisitorSubmission = new UserSubmission();
                newVisitorSubmission.setSubmissionPrompts(new ArrayList<>());
                newVisitorSubmission.setUserEntity(null);
                newVisitorSubmission.setStatus(SubmissionStatus.values()[storyDto.getStoryStatus()]);
                newVisitorSubmission.setIsCopied(false);
                newVisitorSubmission.setCreatedOn(LocalDateTime.now());
                newVisitorSubmission.setUpdatedOn(LocalDateTime.now());
                newVisitorSubmission.setStoryTitle(storyDto.getStoryTitle());
                newVisitorSubmission.setStoryDescription(storyDto.getStoryDescription());
                newVisitorSubmission.setStoryImage(storyDto.getStoryImage());
                Author author = new Author();
                author.setAuthorName(storyDto.getAuthorName() != null ? storyDto.getAuthorName() : "Anonymous");
                author.setLocationId(storyDto.getLocationId());
                author.setLocationName(storyDto.getLocationName());
                GenderEnum genderEnum = GenderEnum.values()[storyDto.getGenderId()];
                author.setAuthorGenderId(genderEnum);
                author.setAuthorGenderName(genderEnum.name());
                author.setUserMobile(storyDto.getMobile());
                author.setAuthorAge(storyDto.getAge());
                author.setAuthorAvatar(storyDto.getAuthorAvatar());
                author.setAuthorType(AuthorType.VISITOR);
                author.setEmail(storyDto.getEmail());
                author.setCreatedOn(LocalDateTime.now());
                author.setUsersId(null);
                author.setVisitorId(visitor.getId());
                Author savedAuthor = authorsRepository.save(author);
                newVisitorSubmission.setAuthor(savedAuthor);
                newVisitorSubmission.setVisitorId(visitor.getId());
                newVisitorSubmission.setStoryType(StoryType.values()[storyDto.getStoryType()]);
                newVisitorSubmission.setMediaLink(utility.convertMediaLinkToString(storyDto.getMediaLink()));
                newVisitorSubmission.setMediaLinkHi(utility.convertMediaLinkToString(storyDto.getMediaLinkHi()));
                UserSubmission updatedSubmission = userSubmissionRepository.save(newVisitorSubmission);
                SubmissionDTO submissionDTO = tellStoryServiceImpl.getSubmissionDTO(updatedSubmission);
                List<QuestionMasterDTO> questionsList = new ArrayList<>(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.MY_STORY.ordinal(), null, preferredLanguage));
                submissionDTO.setQuestionMasterList(questionsList);
                if (savedAuthor.getEmail() != null) {
                    submissionType = "EMAIL";
                    recipient = savedAuthor.getEmail();
                    name = savedAuthor.getAuthorName();
                }else {
                    throw new IllegalArgumentException("Both email and mobile cannot be null");
                }
                notificationService.sendAdminNotification(submissionType, recipient, false,0,
                        storyDto.getStoryTitle(),storyDto.getAuthorName() != null ? storyDto.getAuthorName() : "Anonymous",
                        storyDto.getAge(), null,
                        storyDto.getEmail(),storyDto.getMobile());
                notificationService.sendNotification(submissionType,recipient, true, recipientMobile, name);
                return ResponseEntity.status(HttpStatus.OK).body(submissionDTO);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    private Author updateAuthorDetails(Author author, MyStoryDto storyDto, UserEntity user) {
        author.setAuthorName(storyDto.getAuthorName());
        author.setAuthorAvatar(storyDto.getAuthorAvatar());
        author.setLocationId(storyDto.getLocationId());
        author.setLocationName(storyDto.getLocationName());
        author.setAuthorGenderId(GenderEnum.values()[storyDto.getGenderId()]);
        author.setAuthorGenderName(GenderEnum.values()[storyDto.getGenderId()].name());
        author.setUserMobile(storyDto.getMobile());
        author.setAuthorAge(storyDto.getAge());
        author.setAuthorType(AuthorType.SUBMISSION_AUTHOR);
        author.setEmail(storyDto.getEmail());
        author.setCreatedOn(LocalDateTime.now());
        author.setUsersId(user.getUserId());
        return authorsRepository.save(author);
    }
    @Override
    public ResponseEntity<Object> updateStory(String token, Integer submissionId, MyStoryDto storyDto) {
        try {
            if(token != null) {
                int userId = Integer.parseInt(jwtUtil.extractUserId(token));
                UserEntity user = userRepository.findById(userId)
                        .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.USER_NOT_FOUND_ERROR + userId));
                UserSubmission userSubmission = userSubmissionRepository.findById(submissionId)
                        .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.SUBMISSION_NOT_FOUND_ERROR + submissionId));
                // Update the author details associated with the submission
                Author author = authorsRepository.findById(userSubmission.getAuthor().getAuthorId())
                        .orElseThrow(() -> new EntityNotFoundException(ErrorMessage.AUTHOR_NOT_FOUND_ERROR + userSubmission.getAuthor().getAuthorId()));
                Author updatedAuthor = updateAuthorDetails(author, storyDto, user);
                // Update submission details
                userSubmission.setStoryTitle(storyDto.getStoryTitle());
                userSubmission.setStoryDescription(storyDto.getStoryDescription());
                userSubmission.setStoryImage(storyDto.getStoryImage());
                userSubmission.setMediaLink(utility.convertMediaLinkToString(storyDto.getMediaLink()));
                userSubmission.setMediaLinkHi(utility.convertMediaLinkToString(storyDto.getMediaLinkHi()));
                userSubmission.setStoryType(StoryType.values()[storyDto.getStoryType()]);
                userSubmission.setUpdatedOn(LocalDateTime.now());
                userSubmission.setAuthor(updatedAuthor);
                UserSubmission updatedSubmission = userSubmissionRepository.save(userSubmission);
                SubmissionDTO submissionDTO = tellStoryServiceImpl.getSubmissionDTO(updatedSubmission);
                List<QuestionMasterDTO> questionsList = new ArrayList<>(utility.getUnansweredPredefinedQuestions(QuestionModuleEnum.MY_STORY.ordinal(), userId, LanguageEnum.ENGLISH.ordinal()));
                submissionDTO.setQuestionMasterList(questionsList);
                return ResponseEntity.status(HttpStatus.OK).body(submissionDTO);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
        return null;
    }
}