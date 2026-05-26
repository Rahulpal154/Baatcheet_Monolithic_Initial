package in.lattice.baatcheet.user.service.impl.account;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.story.entity.Story;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.user.dto.StoryUserDTO;
import in.lattice.baatcheet.user.dto.TagDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AccountDTO;
import in.lattice.baatcheet.user.dto.noteDTO.ReflectionMetricsDTO;
import in.lattice.baatcheet.user.entity.account.UserStoryInteraction;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.repository.*;
import in.lattice.baatcheet.user.repository.account.UserStoryInteractionRepository;
import in.lattice.baatcheet.user.service.NoteService;
import in.lattice.baatcheet.user.service.account.UserStoryInteractionService;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

import static in.lattice.baatcheet.constants.ErrorMessage.STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION;
import static in.lattice.baatcheet.constants.ErrorMessage.USER_NOT_FOUND_ERROR;
@Service
public class UserStoryInteractionServiceImpl implements UserStoryInteractionService {
    private final UserStoryInteractionRepository interactionRepository;
    private final StoryReflectionRepository reflectionRepository;
    private final SavedStoryRepository storyRepository;
    private final StoryRepository storiesRepository;
    private final UserRepository userRepository;
    private final TagsRepository tagsRepository;
    private final UserNotesRepository userNotesRepository;
    private final JwtUtil jwtUtil;
    private final VisitorRepository visitorRepository;
    private final NoteService noteService;
    public UserStoryInteractionServiceImpl(JwtUtil jwtUtil, UserNotesRepository userNotesRepository,
                                           TagsRepository tagsRepository, UserRepository userRepository, StoryRepository storiesRepository,
                                           SavedStoryRepository storyRepository, StoryReflectionRepository reflectionRepository,
                                           UserStoryInteractionRepository interactionRepository, NoteService noteService, VisitorRepository visitorRepository){
        this.jwtUtil = jwtUtil;
        this.userNotesRepository = userNotesRepository;
        this.tagsRepository = tagsRepository;
        this.userRepository = userRepository;
        this.storiesRepository = storiesRepository;
        this.storyRepository = storyRepository;
        this.reflectionRepository = reflectionRepository;
        this.interactionRepository = interactionRepository;
        this.visitorRepository = visitorRepository;
        this.noteService = noteService;
    }

    @Override
    public void markStoryAsReadByUser(int storyId, String token, Integer id) {
        UserStoryInteraction interaction = new UserStoryInteraction();
        if(token != null && !token.equals(ErrorMessage.BEARER_NULL_MESSAGE)) {
            int userId = Integer.parseInt(jwtUtil.extractUserId(token));
            Story story = getStoryOrThrow(storyId);
            if(story != null) {
                Optional<UserStoryInteraction> userStoryInteraction = interactionRepository.findByStoryId(userId, storyId);
                if (userStoryInteraction.isPresent()) {
                    UserStoryInteraction existingEntry = userStoryInteraction.get();
                    existingEntry.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                    existingEntry.setMarkAsRead(true);
                    interactionRepository.save(existingEntry);
                } else {
                    interaction.setUserId(userId);
                    interaction.setStoryId(storyId);
                    interaction.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                    interaction.setMarkAsRead(true);
                    interactionRepository.save(interaction);
                }
            }
        }
        if(id != null){
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Visitor not found with id: "+id));
            Optional<UserStoryInteraction> userStoryInteraction = interactionRepository.findByStoryIdAndVisitorId(visitor.getVisitorId(), storyId);
            if (userStoryInteraction.isPresent()) {
                UserStoryInteraction existingEntry = userStoryInteraction.get();
                existingEntry.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                interactionRepository.save(existingEntry);
            }else {
                interaction.setVisitorId(visitor.getVisitorId());
                interaction.setStoryId(storyId);
                interaction.setUpdatedOn(Timestamp.valueOf(LocalDateTime.now()));
                interactionRepository.save(interaction);
            }
        }
    }
    private Story getStoryOrThrow(int storyId) {
        return storiesRepository.findById(storyId).orElseThrow(() -> new EntityNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION + storyId));
    }
    @Override
    public AccountDTO getUserAccountStoryDetails(String token) {
            int userId = Integer.parseInt(jwtUtil.extractUserId(token));
            UserEntity user = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
            List<StoryUserDTO> storyCardDTOs = getRecentlyViewedStories(userId, user);
            ReflectionMetricsDTO reflectionMetricsDTO = noteService.getReflectionMetrics(token);
            AccountDTO accountDTO = new AccountDTO();
            accountDTO.setStoryRead(getReadCountForStory(userId));
            accountDTO.setStoryReflected(getTotalReflectionCount(userId));
            accountDTO.setReactCount(totalReactCount(userId));
            accountDTO.setRecentlyViewed(storyCardDTOs);
            accountDTO.setPreferredLanguage(user.getLanguageEnum().ordinal());
            accountDTO.setReflectedStories(reflectionMetricsDTO.getStoryReflections());
            return accountDTO;
    }

    private List<StoryUserDTO> getRecentlyViewedStories(int userId, UserEntity user){

        return interactionRepository.recentlyAddedStory(userId).stream()
                .map(result -> createStoryUserDTO(user, result))
                .toList();

    }

    private StoryUserDTO createStoryUserDTO(UserEntity user, Object[] result) {
        StoryUserDTO storyUserDTO = new StoryUserDTO();
        int storyId = (Integer) result[1];
        storyUserDTO.setStoryId(storyId);

        Object[] detailedStoryDTO = interactionRepository.getStories(storyId).stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Detailed story not found for ID " + storyId));
        String storyTitle = userNotesRepository.fetchRegionalTitle(storyId, user.getLanguageEnum().ordinal());
        if (storyTitle == null || storyTitle.isBlank()) {
            storyTitle = (String) detailedStoryDTO[1];
        }

        storyUserDTO.setStoryTitle(storyTitle);
        storyUserDTO.setKeywords((String) detailedStoryDTO[2]);
        storyUserDTO.setAuthorName(getAuthorName(user, detailedStoryDTO));
        storyUserDTO.setAuthorAvatar((String) detailedStoryDTO[4]);
        storyUserDTO.setAuthorGenderName(((Byte) detailedStoryDTO[5]).intValue());
        storyUserDTO.setAuthorAge((Short) detailedStoryDTO[6]);
        storyUserDTO.setAuthorCountryId((Integer) detailedStoryDTO[7]);
        storyUserDTO.setReadTime((Integer) detailedStoryDTO[8]);
        storyUserDTO.setAuthorLocationName((String) detailedStoryDTO[9]);
        storyUserDTO.setTags(getTags(user, (Integer) result[1]));

        return storyUserDTO;
    }

    private String getAuthorName(UserEntity user, Object[] detailedStoryDTO) {
        int languageOrdinal = user.getLanguageEnum().ordinal();
        return languageOrdinal == 0 ?
                (String) detailedStoryDTO[3] :
                Optional.ofNullable(detailedStoryDTO[10])
                        .map(String.class::cast)
                        .orElse((String) detailedStoryDTO[3]);
    }

    private List<TagDTO> getTags(UserEntity user, Integer storyId) {
        List<Object[]> tagList = interactionRepository.getTagsOfStories(storyId);
        return tagList.stream()
                .map(tag -> TagDTO.builder()
                        .tagId((Integer) tag[0])
                        .tagName(user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                                tagsRepository.getTagNameInHindi((Integer) tag[0]) :
                                tagsRepository.getTagNameInEnglish((Integer) tag[0]))
                        .build())
                .toList();
    }

    @Override
    public int getReadCountForStory(int userId) {
        return interactionRepository.countByStoryId(userId);
    }
    @Override
    public Integer getTotalReflectionCount(int userId) {
        Integer count = reflectionRepository.getTotalReflectionCount(userId);
        return count != null ? count : 0; // Default to 0 if count is null
    }
    @Override
    public int totalReactCount(int userId) {
        return storyRepository.getTotalReactCount(userId);
    }
}