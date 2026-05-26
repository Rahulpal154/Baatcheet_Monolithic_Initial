package in.lattice.baatcheet.user.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.story.entity.Story;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.user.dto.MediaLinksDTO;
import in.lattice.baatcheet.user.dto.ReflectionDTO;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.QuestionOption;
import in.lattice.baatcheet.user.entity.StoryBasedReflections;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.exception.StoryNotFoundException;
import in.lattice.baatcheet.user.repository.QuestionMasterRepository;
import in.lattice.baatcheet.user.repository.QuestionOptionRepository;
import in.lattice.baatcheet.user.repository.StoryReflectionRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.user.service.ReflectionsService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static in.lattice.baatcheet.constants.ErrorMessage.*;
@Service
public class ReflectionsServiceImpl implements ReflectionsService {
    private final StoryReflectionRepository reflectionRepository;
    private final UserRepository userRepository;
    private final StoryRepository storyRepository;
    private final QuestionMasterRepository qmRepository;
    private final QuestionOptionRepository questionRepository;
    private final CookieManager cookieManager;
    private final JwtUtil jwtUtil;
    public ReflectionsServiceImpl(CookieManager cookieManager,
                                  QuestionOptionRepository questionRepository
    , QuestionMasterRepository qmRepository, StoryRepository storyRepository,
                                  UserRepository userRepository, StoryReflectionRepository reflectionRepository, JwtUtil jwtUtil){
        this.cookieManager = cookieManager;
        this.questionRepository = questionRepository;
        this.qmRepository = qmRepository;
        this.storyRepository = storyRepository;
        this.userRepository = userRepository;
        this.reflectionRepository = reflectionRepository;
        this.jwtUtil = jwtUtil;
    }
    private static final Logger logger = LoggerFactory.getLogger(ReflectionsServiceImpl.class);
    @Override
    @Transactional
    public ReflectionDTO addReflections(ReflectionDTO reflections, int storyId, String token,HttpServletRequest request) {
        try {
            String userType = cookieManager.getUserTypeFromCookie(request);
            if (VisitorEnum.VISITOR.toString().equals(userType)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitors cannot access this feature.");
            }
            ReflectionDTO reflectionDTO = new ReflectionDTO();
            StoryBasedReflections savedReflections;
            int userId = Integer.parseInt(jwtUtil.extractUserId(token));
            UserEntity userEntity = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
            QuestionMaster questionMaster = qmRepository.findById(reflections.getQuestionId())
                    .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + reflections.getQuestionId()));
            reflectionDTO.setUserId(userEntity.getUserId());
            Story storyDTO = storyRepository.findById(storyId).orElseThrow(() -> new StoryNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION+ storyId));
            reflectionDTO.setStoryId(storyId);
            reflectionDTO.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
            // Check if an entry exists for the given userId, storyId, and questionId
            Optional<StoryBasedReflections> existingReflections = reflectionRepository
                    .findByUserIdAndStoryIdAndQuestionId(userEntity.getUserId(), storyId,
                            reflections.getQuestionId());
            if (existingReflections.isPresent()) {
                // If an entry exists, update the existing entry (do not increment reflectionCount)
                StoryBasedReflections existingEntry = existingReflections.get();
                existingEntry.setAnswerText(reflections.getAnswerText());
                existingEntry.setMediaLink(convertMediaLinkToString(reflections.getMediaLink()));
                existingEntry.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                savedReflections = reflectionRepository.save(existingEntry);
            } else {
                StoryBasedReflections newReflections = new StoryBasedReflections();
                newReflections.setUserEntity(userEntity);
                newReflections.setStoryId(storyId);
                newReflections.setQuestionMaster(questionMaster);
                newReflections.setAnswerText(reflections.getAnswerText());
                newReflections.setReflectionCount(1);
                newReflections.setMediaLink(convertMediaLinkToString(reflections.getMediaLink()));
                newReflections.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                savedReflections = reflectionRepository.save(newReflections);
            }
            reflectionDTO.setUpdatedOn(savedReflections.getUpdatedOn());
            reflectionDTO.setReflectionId(savedReflections.getReflectionId());
            reflectionDTO.setStoryId(storyId);
            reflectionDTO.setStoryTitle(storyDTO.getStoryTitle());
            reflectionDTO.setQuestionId(savedReflections.getQuestionMaster().getQuestionId());
            reflectionDTO.setQuestionType(reflections.getQuestionType());
            reflectionDTO.setQuestionText(savedReflections.getQuestionMaster().getQuestionTextEn());
            reflectionDTO.setAnswerText(savedReflections.getAnswerText());
            reflectionDTO.setUserId(savedReflections.getUserEntity().getUserId());
            reflectionDTO.setMediaLink(convertToMediaLinkJSON(savedReflections.getMediaLink()));
            reflectionDTO.setReflectionCount(count(userEntity.getUserId(), storyId));
            return reflectionDTO;
        }catch (Exception e){
            logger.error("Error occurred while adding reflections", e);
            return null;
        }
    }
    private List<MediaLinksDTO> convertToMediaLinkJSON(String mediaLink) {
        List<MediaLinksDTO> mediaLinksDTOList = null;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            mediaLinksDTOList = objectMapper.readValue(mediaLink, new TypeReference<List<MediaLinksDTO>>() {});
            return mediaLinksDTOList;
        } catch (JsonProcessingException jpe) {
            logger.error("Error occurred while converting media link to json", jpe);
            return new ArrayList<>();
        }
    }
    private String convertMediaLinkToString(List<MediaLinksDTO> list){
        try {
            return new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(list);
        }
        catch (JsonProcessingException jpe){
            logger.error("Error occurred while converting media link to string", jpe);
            return "";
        }
    }
    public int count(int userId, int storyId) {
        List<StoryBasedReflections> userAnswers = reflectionRepository.findByUserIdAndStoryId(userId, storyId);
        return userAnswers.size();
    }
    @Override
    public List<ReflectionDTO> getReflections(int userId, int storyId, String token) {
        Story story = storyRepository.findById(storyId).orElseThrow(() -> new StoryNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION + storyId));
        List<StoryBasedReflections> reflections = reflectionRepository.findByUserIdAndStoryId(userId, storyId);
        return reflections.stream().map(reflection -> {
            ReflectionDTO reflectionDTO = new ReflectionDTO();
            reflectionDTO.setReflectionId(reflection.getReflectionId());
            reflectionDTO.setStoryId(storyId);
            reflectionDTO.setUserId(userId);
            reflectionDTO.setStoryTitle(story.getStoryTitle());
            reflectionDTO.setQuestionId(reflection.getQuestionMaster().getQuestionId());
            reflectionDTO.setQuestionText(reflection.getQuestionMaster().getQuestionTextEn());
            reflectionDTO.setQuestionType(reflection.getQuestionMaster().getQuestionType().ordinal());
            reflectionDTO.setAnswerText(reflection.getAnswerText());
            reflectionDTO.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
            reflectionDTO.setMediaLink(convertToMediaLinkJSON(reflection.getMediaLink()));
            reflectionDTO.setReflectionCount(reflectionRepository.getReflectionsCount(userId, storyId));
            List<QuestionOption> questionOptions = questionRepository.findAll().stream()
                    .filter(questionOption -> questionOption.getQuestionMaster().getQuestionId() == reflection.getQuestionMaster().getQuestionId())
                    .toList();
            reflectionDTO.setQuestionOptions(questionOptions);
            return reflectionDTO;
        }).toList();
    }
    @Override
    public StoryBasedReflections findById(int id) {
        Optional<StoryBasedReflections> selfReflectionOptional = reflectionRepository.findById(id);
        if (selfReflectionOptional.isPresent()) {
            return selfReflectionOptional.get();
        } else {
            throw new EntityNotFoundException("Self reflection not found with id: " + id);
        }
    }
}
