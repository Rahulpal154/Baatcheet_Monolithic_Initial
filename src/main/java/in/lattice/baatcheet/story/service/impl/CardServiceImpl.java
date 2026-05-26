package in.lattice.baatcheet.story.service.impl;
import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.story.dto.*;
import in.lattice.baatcheet.story.dto.filter.TagListDTO;
import in.lattice.baatcheet.story.dto.filter.TriggerListDTO;
import in.lattice.baatcheet.story.entity.*;
import in.lattice.baatcheet.story.enums.*;
import in.lattice.baatcheet.story.repository.*;
import in.lattice.baatcheet.story.service.CardService;
import in.lattice.baatcheet.story.util.Utility;
import in.lattice.baatcheet.user.entity.TagsUserMap;
import in.lattice.baatcheet.user.entity.TriggersUserMap;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.repository.StoryReflectionRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static in.lattice.baatcheet.author.service.impl.AuthorServiceImpl.getGenderAbv;
import static in.lattice.baatcheet.constants.ErrorMessage.*;
@Service
public class CardServiceImpl implements CardService {
    private final StoryRepository storyRepository;
    private final StoryTagRepository tagRepository;
    private final StoryTriggerRepository triggerRepository;
    private final SectionRepository sectionRepository;
    private final Utility utility;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final JwtUtil jwtUtils;
    private final StoryDetailsRepository storyDetailsRepository;
    private final LocationRepository locationRepository;
    private final CookieManager cookieManager;
    private final VisitorRepository visitorRepository;
    private final StoryReflectionRepository reflectionRepository;
    public CardServiceImpl(LocationRepository locationRepository, StoryDetailsRepository storyDetailsRepository, JwtUtil jwtUtils
    , AuthorRepository authorRepository, UserRepository userRepository, Utility utility, SectionRepository sectionRepository,
                           StoryTagRepository tagRepository, StoryTriggerRepository triggerRepository, StoryRepository storyRepository, CookieManager cookieManager,
                           VisitorRepository visitorRepository, StoryReflectionRepository reflectionRepository){
        this.locationRepository = locationRepository;
        this.storyDetailsRepository = storyDetailsRepository;
        this.jwtUtils = jwtUtils;
        this.authorRepository = authorRepository;
        this.userRepository = userRepository;
        this.utility = utility;
        this.sectionRepository = sectionRepository;
        this.tagRepository = tagRepository;
        this.triggerRepository = triggerRepository;
        this.storyRepository = storyRepository;
        this.cookieManager = cookieManager;
        this.visitorRepository = visitorRepository;
        this.reflectionRepository = reflectionRepository;
    }

    @Override
    public HomeStoryList getHomeStoryCardList(String token, int pageIndex, HttpServletRequest request, Integer visitorId) {
            Integer userId = null;
            int userLanguage = RegionalLanguage.ENGLISH.ordinal();
            if (token != null) {
                userId = Integer.valueOf(jwtUtils.extractUserId(token));
                userLanguage = storyRepository.getUserLanguage(userId).intValue();
            }else if(visitorId!=null){
                Visitor visitor = visitorRepository.findById(visitorId).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
                userLanguage = visitor.getLanguageEnum().ordinal();
            }
            HomeStoryList homeStoryList = new HomeStoryList();
            homeStoryList.setTags(getTags(userId, userLanguage));
            homeStoryList.setTriggers(getTriggers(userId, userLanguage, visitorId));
            homeStoryList.setStoryType(getStoryTypes());
            homeStoryList.setAgeGroups(getAgeGroups());
            homeStoryList.setGender(getGenderEnums());
            homeStoryList.setCommunity(getCommunityEnums());
            int pageSize = 2;
            if (userId != null) {
                homeStoryList.setStoryBasedOnProfile(getStoryBasedOnProfileAndRecommendation(userId, 0, false, pageIndex, pageSize, token, null));
                homeStoryList.setRecentlyViewed(getRecentlyViewedStories(userId, token, null, userLanguage));
            }
            if(visitorId != null) {
                homeStoryList.setStoryBasedOnProfile(getStoryBasedOnProfileAndRecommendation(null, 0, false, pageIndex, pageSize, null, visitorId));
                homeStoryList.setRecentlyViewed(getRecentlyViewedStories(null, token, visitorId, userLanguage));
            }
            homeStoryList.setStoryFeatured(getStoriesFeaturedByBaatcheet(userId, token, visitorId, userLanguage));
            return homeStoryList;
    }


    private List<TagListDTO> getTags(Integer userId, int userLanguage) {
        List<TagListDTO> tags = new ArrayList<>();
        List<Object[]> tagObjects;
        if (userId != null) {
            if (userLanguage == RegionalLanguage.HINDI.ordinal()) {
                tagObjects = tagRepository.getStoryTagCountForHindi(userId);
            } else {
                tagObjects = tagRepository.getStoryTagCount(userId);
            }
        } else {
            if(userLanguage == RegionalLanguage.ENGLISH.ordinal()) {
                tagObjects = tagRepository.getStoryTagCountForVisitor();
            } else {
                tagObjects = tagRepository.getStoryTagCountForVisitorHindi();
            }
        }

        for (Object[] tagObject : tagObjects) {
            Long byteTagStoryCount = (Long) tagObject[0];
            int tagStoryCount = byteTagStoryCount.intValue();
            int tagId = (int) tagObject[1];
            String tagDesc = (String) tagObject[2];
            TagListDTO tagListDTO = TagListDTO.builder()
                    .storyCount(Math.max(tagStoryCount, 0))
                    .tagId(tagId)
                    .tagDesc(tagDesc)
                    .build();
            tags.add(tagListDTO);
        }
        return tags;
    }

    private List<TriggerListDTO> getTriggers(Integer userId, int userLanguage, Integer id) {
        List<TriggerListDTO> triggers = new ArrayList<>();
        List<Object[]> triggerObjs = userLanguage == RegionalLanguage.HINDI.ordinal() ?
                triggerRepository.getTriggerInHindi() :
                triggerRepository.getTrigger();
        String visitorId = "";
        if(id != null){
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION +id));
            visitorId = visitor.getVisitorId();
        }
        List<Object[]> userTriggerWithStatus = userId != null ? triggerRepository.getUserTriggersIds(userId) : triggerRepository.getUserTriggersIdsForVisitor(visitorId);
        List<String> userTriggerDescList = userTriggerWithStatus.stream()
                .map(object -> userLanguage == RegionalLanguage.HINDI.ordinal() ?
                        storyRepository.getHindiTriggerName((int) object[0]) :
                        storyRepository.getTriggerName((int) object[0]))
                .toList();

        for (Object[] triggerObject : triggerObjs) {
            int triggerId = (int) triggerObject[0];
            String triggerName = (String) triggerObject[1];
            TriggerListDTO triggerListDTO = new TriggerListDTO();
            triggerListDTO.setTriggerId(triggerId);
            triggerListDTO.setTriggerName(triggerName);
            triggerListDTO.setTriggerStatus(userTriggerDescList.contains(triggerName) ? "ACTIVE" : "INACTIVE");
            triggers.add(triggerListDTO);
        }
        return triggers;
    }

    private List<StoryType> getStoryTypes() {
        return Arrays.stream(StoryType.values()).toList();
    }

    private List<AgeGroup> getAgeGroups() {
        return Arrays.stream(AgeGroup.values()).toList();
    }

    private List<GenderEnum> getGenderEnums() {
        return Arrays.stream(GenderEnum.values()).toList();
    }

    private List<CommunityEnum> getCommunityEnums() {
        return Arrays.stream(CommunityEnum.values()).toList();
    }

    @Override
    public List<StoryCardDTO> getStoryCardListWithPagination(int offset, int pageSize, String token) {
        Pageable pageable = PageRequest.of(offset, pageSize);
        Page<Story> stories = storyRepository.findAll(pageable);
        return storyToStoryCardList(stories.getContent(), token, RegionalLanguage.ENGLISH.ordinal());
    }
    @Override
    public SavedAndReactedDTO getSavedStoriesAndReactedSections(String token, HttpServletRequest request) {

        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, VISITOR_CANNOT_ACCESS_THIS_FEATURE);
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));

        getUserOrThrow(userId);
        List<Story> savedStories = storyRepository.findSavedStoriesByUserId(userId);
        List<Section> reactedSections = sectionRepository.findReactedSectionsByUserId(userId);
        return SavedAndReactedDTO.builder().savedStories(storyToStoryCardList(savedStories, token,RegionalLanguage.ENGLISH.ordinal()))
                .reactedSections(getSectionDTO(reactedSections, userId)).build();
    }

    @Override
    public List<StoryCardDTO> getSavedStories(String token, HttpServletRequest request) {

        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, VISITOR_CANNOT_ACCESS_THIS_FEATURE);
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));
        getUserOrThrow(userId);
        List<Story> savedStories = storyRepository.findSavedStoriesByUserId(userId);
        return storyToStoryCardList(savedStories, token, RegionalLanguage.ENGLISH.ordinal());
    }
    @Override
    public List<SectionDTO> getReactedSectionsByReactionType(int reactionType, String token, HttpServletRequest request) {

        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, VISITOR_CANNOT_ACCESS_THIS_FEATURE);
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));

        getUserOrThrow(userId);
        ReactionType reaction = ReactionType.values()[reactionType];
        List<Section> sectionList = sectionRepository.findSectionByReactionType(userId, reaction);
        return getSectionDTO(sectionList, userId);
    }

    public PaginatedStoryResultDTO getStoryBasedOnProfileAndRecommendation(Integer userId, int currentStoryId, Boolean isRecommendation, int pageIndex, int pageSize, String token, Integer visitorId) {
        List<Story> storyList = storyRepository.findAll();
        List<Story> profileBasedStories = new ArrayList<>();
        Author currentAuthor;
        UserEntity user = null;
        int preferredLanguage = RegionalLanguage.ENGLISH.ordinal();
        if(userId != null) {
            user = getUserOrThrow(userId);
            preferredLanguage=user.getLanguageEnum().ordinal();
        }else if(visitorId!=null){
            Optional<Visitor> visitor = visitorRepository.findById(visitorId);
            if(visitor.isPresent()) preferredLanguage=visitor.get().getLanguageEnum().ordinal();
        }
        Story currentStory;
        currentStory = Boolean.TRUE.equals(isRecommendation)
                ? storyRepository.findById(currentStoryId)
                .orElseThrow(() -> new EntityNotFoundException("Current" + STORY_DOES_NOT_EXIST_EXCEPTION))
                : null;
        currentAuthor = currentStory != null
                ? authorRepository.findById(currentStory.getAuthorId())
                .orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR + currentStory.getAuthorId()))
                : null;



        for (Story story : storyList) {
            if (story.getStatus() == StoryStatus.PUBLISHED) {
                for (StoryDetails storyDetails : story.getStoryDetails()) {
                    if(user != null) {
                        if (storyDetails.getLanguage().ordinal() == preferredLanguage) {
                            Author author = authorRepository.findById(story.getAuthorId()).orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR + story.getAuthorId()));
                            story.setStoryMatchScore(calculateMatchingScore(author, user, currentAuthor, isRecommendation, story, currentStory));
                            profileBasedStories.add(story);
                        }
                    }else{
                        if(storyDetails.getLanguage().ordinal() == preferredLanguage){
                            story.setStoryMatchScore(0);
                            profileBasedStories.add(story);
                        }
                    }
                }
                if(userId != null) {
                    List<Integer> readStoryIds = storyRepository.getReadStory();
                    profileBasedStories.removeIf(storyId -> readStoryIds.contains(storyId.getStoryId()));
                    removeStoryByTrigger(userId, profileBasedStories, null);
                }else{
                    removeStoryByTrigger(null, profileBasedStories, visitorId);
                }
                profileBasedStories.sort(Comparator.comparingInt(Story::getStoryMatchScore)
                        .reversed()
                        .thenComparing(Story::getUpdatedOn, Comparator.reverseOrder()) //sorted by updated on date
                );
            }
        }
        int startIndex = pageIndex * pageSize;
        int endIndex = Math.min(startIndex + pageSize, profileBasedStories.size());
        List<Story> paginatedStoryList = profileBasedStories.subList(startIndex, endIndex);
        boolean pagination = endIndex < profileBasedStories.size();
        pageIndex = pagination ? pageIndex + 1 : 0;
        return new PaginatedStoryResultDTO(storyToStoryCardList(paginatedStoryList, token, preferredLanguage), pagination, pageIndex);
    }
    private UserEntity getUserOrThrow(int userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
    }
    private void removeStoryByTrigger(Integer userId, List<Story> profileBasedStories, Integer visitorId){
        if(userId != null) {
            UserEntity user = getUserOrThrow(userId);
            if (user != null) {
                List<Integer> triggerIds = user.getTriggers().stream()
                        .map(TriggersUserMap::getTriggerId)
                        .toList();
                List<Story> storiesFilteredByTriggers = storyRepository.findStoriesByTriggerIds(triggerIds);
                profileBasedStories.removeAll(storiesFilteredByTriggers);
            }
        }else{
            Visitor visitor = visitorRepository.findById(visitorId).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            List<Integer> triggerIds = visitorRepository.findTriggerIdsByVisitorId(visitor.getVisitorId());
            List<Story> storiesFilteredByTriggers = storyRepository.findStoriesByTriggerIds(triggerIds);
            profileBasedStories.removeAll(storiesFilteredByTriggers);
        }
    }
    public PaginatedStoryResultDTO getStoriesForVisitor(String token, int pageIndex, int pageSize, int id) {
        List<Story> stories = storyRepository.findAll();
        Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
        List<Integer> triggerIds = visitorRepository.findTriggerIdsByVisitorId(visitor.getVisitorId());
        String preferredLanguage = visitor.getLanguageEnum().toString();
        List<Story> storiesFilteredByTriggers = storyRepository.findStoriesByTriggerIds(triggerIds);
        stories.removeAll(storiesFilteredByTriggers);
        //to show top 4 stories
        List<Story> storiesForVisitor = stories.stream()
                .filter(story -> story.getStatus() == StoryStatus.PUBLISHED)
                .sorted((story1, story2) -> {
                    boolean story1HasPreferredLang = story1.getLanguages().stream()
                            .anyMatch(lang -> Objects.equals(lang, preferredLanguage));
                    boolean story2HasPreferredLang = story2.getLanguages().stream()
                            .anyMatch(lang -> Objects.equals(lang, preferredLanguage));

                    return Boolean.compare(story2HasPreferredLang, story1HasPreferredLang);  // Sort descending
                })
                .toList();


        int startIndex = pageIndex * pageSize;
        int endIndex = Math.min(startIndex + pageSize, storiesForVisitor.size());
        List<Story> paginatedStoryList = storiesForVisitor.subList(startIndex, endIndex);
        boolean pagination = endIndex < storiesForVisitor.size();
        pageIndex = pagination ? pageIndex + 1 : 0;
        return new PaginatedStoryResultDTO(storyToStoryCardList(paginatedStoryList, token, visitor.getLanguageEnum().ordinal()), pagination, pageIndex);
    }
    public List<StoryCardDTO> getStoriesFeaturedByBaatcheet(Integer userId, String token, Integer id, int userLanguage) {
        List<Story> stories = storyRepository.findAll();
        //get triggers from user and exclude them from featured stories
        UserEntity user;
        if(userId!=null) {
            user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
        } else {
            user = null;
        }
        List<Integer> triggerIds = null;
        if (user != null) {
            triggerIds = user.getTriggers().stream()
                    .map(TriggersUserMap::getTriggerId)
                    .toList();
        }
        if(id != null){
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
            triggerIds = visitorRepository.findTriggerIdsByVisitorId(visitor.getVisitorId());
        }
        List<Story> storiesFilteredByTriggers = storyRepository.findStoriesByTriggerIds(triggerIds);
        stories.removeAll(storiesFilteredByTriggers);
        //to show top 4 stories
        List<Story> featuredStories = stories.stream()
                .filter(story -> hasMatchingLanguage(story,userLanguage))
                .filter(story -> story.getStatus() == StoryStatus.PUBLISHED)
                .filter(story -> story.getFeaturedSequence() != 0)
                .sorted(Comparator.comparingInt(Story::getFeaturedSequence))
                .limit(2).toList();

        return storyToStoryCardList(featuredStories, token, userLanguage);
    }
    public List<StoryCardDTO> getRecentlyViewedStories(Integer userId, String token, Integer id, int preferredLanguage) {
        List<Story> stories = new ArrayList<>();
        if(userId != null) {
            Set<Object[]> storyIds = storyRepository.storyIds(userId);
            for (Object[] storyId : storyIds) {
                Story story = storyRepository.findById((Integer) storyId[0]).orElseThrow(() -> new EntityNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
                if (story.getStatus() == StoryStatus.PUBLISHED) {
                    stories.add(story);
                }
            }
        }else if(id != null){
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
            Set<Object[]> storyIds = storyRepository.storyIdsForVisitor(visitor.getVisitorId());
            for (Object[] storyId : storyIds) {
                Story story = storyRepository.findById((Integer) storyId[0]).orElseThrow(() -> new EntityNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
                if (story.getStatus() == StoryStatus.PUBLISHED) {
                    stories.add(story);
                }
            }
        }
        return storyToStoryCardList(stories, token, preferredLanguage);
    }
    @Override
    public List<StoryCardDTO> getStoriesByTagId(int tagId, String token, Integer visitorId) {
        UserEntity user;
        if(token!=null && !token.equals(BEARER_NULL_MESSAGE)){
            int userID = Integer.parseInt(jwtUtils.extractUserId(token));
            user = userRepository.findById(userID).orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR+userID));
        }else{
            user=null;
        }

        List<Integer> storyIds = storyRepository.storyIdByTagId(tagId);
        List<Story> stories = new ArrayList<>();
        for (Integer storyId : storyIds) {
            Story story = storyRepository.findById(storyId).orElseThrow(() -> new EntityNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
            if (story.getStatus() == StoryStatus.PUBLISHED)
                stories.add(story);
        }
        if (user != null) {
            List<Integer> triggerIds = user.getTriggers().stream()
                    .map(TriggersUserMap::getTriggerId)
                    .toList();
            List<Story> storiesFilteredByTriggers = storyRepository.findStoriesByTriggerIds(triggerIds);
            stories.removeAll(storiesFilteredByTriggers);
        }
        int preferredLanguage = RegionalLanguage.ENGLISH.ordinal();
        if(visitorId!=null){
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            preferredLanguage = visitor.getLanguageEnum().ordinal();
        }
        return storyToStoryCardList(stories, token, preferredLanguage);
    }

    @Override
    public ResponseEntity<List<StoryCardDTO>> getNextStoryList(int currentStoryId, int offset, String token, HttpServletRequest request, Integer visitorId) {

        PaginatedStoryResultDTO paginatedStoryResultDTO;
        if(token != null){
            int userId = Integer.parseInt(jwtUtils.extractUserId(token));
            int pageSize = 12;
            paginatedStoryResultDTO = getStoryBasedOnProfileAndRecommendation(userId, currentStoryId,
                    true, 0, pageSize, token, null);
        }
        else {
            paginatedStoryResultDTO = getStoryBasedOnProfileAndRecommendation(null, currentStoryId, true,0, 12, null, visitorId);
        }

        List<StoryCardDTO> storyCardDTOS = paginatedStoryResultDTO.getSearchResult();
        storyCardDTOS.removeIf(storyCardDTO -> storyCardDTO.getStoryId() == currentStoryId);
        return ResponseEntity.ok().body(storyCardDTOS);
    }

    public List<StoryCardDTO> storyToStoryCardList(List<Story> list, String token, int preferredLanguage) {
        Integer userId = null;
        int userLanguage = preferredLanguage;

        if(token!=null){
            userId = Integer.parseInt(jwtUtils.extractUserId(token));
            userLanguage = storyRepository.getUserLanguage(userId).intValue();
        }

        List<StoryCardDTO> storyCardDTOList = new ArrayList<>();

        if (list.isEmpty()) {
            return storyCardDTOList;
        }

        for (Story story : list) {
            StoryCardDTO storyCardDto = createStoryCardDTO(story, userId, userLanguage, token);
            storyCardDTOList.add(storyCardDto);
        }

        return storyCardDTOList;
    }

    private StoryCardDTO createStoryCardDTO(Story story, Integer userId, int userLanguage, String token) {
        StoryCardDTO storyCardDto = new StoryCardDTO();
        if(userId!=null){
            setSavedStatus(story, userId, storyCardDto);
        }
        else storyCardDto.setSaved(false);
        storyCardDto.setStoryId(story.getStoryId());
        setStoryTitleAndDesc(story, userLanguage, storyCardDto);
        setTagsAndTriggers(story, token, storyCardDto, userLanguage);
        setAuthorDetails(story, userLanguage, storyCardDto);
        setAdditionalDetails(story, storyCardDto);
        return storyCardDto;
    }

    private void setSavedStatus(Story story, int userId, StoryCardDTO storyCardDto) {
        Optional<Integer> storyId = storyRepository.getStoryFromIds(story.getStoryId(), userId);
        storyCardDto.setSaved(storyId.isPresent());
    }

    private void setStoryTitleAndDesc(Story story, int userLanguage, StoryCardDTO storyCardDto) {
        List<StoryDetails> storyDetailsList = storyDetailsRepository.findByStory(story);
        if (storyDetailsList.size() == 1) {
            storyCardDto.setStoryTitle(story.getStoryTitle());
            storyCardDto.setStoryDesc(storyDetailsList.get(0).getRegionalDesc());
        } else if (storyDetailsList.size() > 1) {
            setLocalizedTitleAndDesc(story, userLanguage, storyDetailsList, storyCardDto);
        } else {
            storyCardDto.setStoryTitle(story.getStoryTitle());
            storyCardDto.setStoryDesc(story.getStoryDesc());
        }
    }

    private void setLocalizedTitleAndDesc(Story story, int userLanguage, List<StoryDetails> storyDetailsList, StoryCardDTO storyCardDto) {
        for (StoryDetails storyDetails : storyDetailsList) {
            if (storyDetails.getLanguage().equals(RegionalLanguage.values()[userLanguage])) {
                String title = (storyDetails.getRegionalTitle() != null && !storyDetails.getRegionalTitle().isBlank())
                        ? storyDetails.getRegionalTitle()
                        : story.getStoryTitle();
                String desc = (storyDetails.getRegionalDesc() != null && !storyDetails.getRegionalDesc().isBlank())
                        ? storyDetails.getRegionalDesc()
                        : storyDetailsList.get(0).getRegionalDesc();
                storyCardDto.setStoryTitle(title);
                storyCardDto.setStoryDesc(desc);
                return;
            }
        }
    }

    private void setTagsAndTriggers(Story story, String token, StoryCardDTO storyCardDto, int preferredLanguage) {
        storyCardDto.setTags(utility.getTagList(story.getTags().stream().map(StoryTag::getTagId).toList(), token, preferredLanguage));
        storyCardDto.setTriggers(utility.getTriggerList(story.getTriggers().stream().map(StoryTrigger::getTriggerId).toList(), token, preferredLanguage));
    }

    private void setAuthorDetails(Story story, int userLanguage, StoryCardDTO storyCardDto) {
        Author author = authorRepository.findById(story.getAuthorId())
                .orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR + story.getAuthorId()));

        storyCardDto.setAuthorId(author.getAuthorId());
        storyCardDto.setAuthorName(getAuthorName(author, userLanguage));
        storyCardDto.setAge(author.getAuthorAge());
        storyCardDto.setAuthorAvatar(author.getAuthorAvatar());
        storyCardDto.setAuthorGenderAbv(getGenderAbv(author));
        storyCardDto.setGender(author.getAuthorGenderId());
        storyCardDto.setCountry(locationRepository.getLocationName(author.getAuthorCountryId()));
        storyCardDto.setState(locationRepository.getLocationName(author.getAuthorStateId()));
        storyCardDto.setCity(author.getAuthorCityName());
    }

    private String getAuthorName(Author author, int userLanguage) {
        if (userLanguage == 0) {
            return author.getAuthorName();
        } else {
            return author.getAuthorNameHi() != null ? author.getAuthorNameHi() : author.getAuthorName();
        }
    }

    private void setAdditionalDetails(Story story, StoryCardDTO storyCardDto) {
        storyCardDto.setStoryBackgroundCardUri(story.getStoryBackgroundCardUri());
        storyCardDto.setScore(story.getStoryMatchScore());
        storyCardDto.setSpeechBubbleColor(story.getSpeechBubbleColor());
        storyCardDto.setReadTime(story.getReadTime());
    }

    private List<SectionDTO> getSectionDTO(List<Section> sections, int userId) {
        List<SectionDTO> sectionDTOS = new ArrayList<>();
        Byte userLanguage = storyRepository.getUserLanguage(userId);
        for (Section section : sections) {
            StoryDetails storyDetails = section.getStoryDetails();
            if (userLanguage==storyDetails.getLanguage().ordinal() &&
                    storyDetails.getStory().getStatus().equals(StoryStatus.PUBLISHED)) {
                String authorAvatar = storyRepository.getAuthorAvatar(section.getStoryDetails().getStory().getAuthorId());
                String authorName;
                if (userLanguage == 1) {
                    authorName = storyRepository.authorNameHindi(section.getStoryDetails().getStory().getAuthorId());
                    authorName = authorName != null ? authorName : section.getStoryDetails().getStory().getAuthorName();
                } else {
                    authorName = section.getStoryDetails().getStory().getAuthorName();
                }
                Optional<UserReaction> reaction = section.getUserReactions().stream().filter(userReaction -> userReaction.getUserId() == userId).findAny();
                SectionDTO sectionDTO = SectionDTO.builder().sectionId(section.getSectionId()).sectionContent(section.getSectionContent())
                        .sectionType(section.getSectionType().ordinal()).reactionType(reaction.map(UserReaction::getReactionType).orElse(null))
                        .storyDetailsId(section.getStoryDetails().getStoryDetailsId())
                        .storyId(section.getStoryDetails().getStory().getStoryId())
                        .sectionOrderNo(section.getSectionOrderNo())
                        .authorName(authorName)
                        .authorAvatar(authorAvatar)
                        .storyBackgroundCardUri(section.getStoryDetails().getStory().getStoryBackgroundCardUri())
                        .build();
                sectionDTOS.add(sectionDTO);
            }
        }
        return sectionDTOS;
    }

    private int calculateMatchingScore(Author author, UserEntity user, Author currentAuthor, boolean isRecommendation,
                                       Story story, Story currentStory) {
        int matchScore = 0;

//        Integer userReflectionCount = reflectionRepository.getReflectionsCount(user.getUserId(),story.getStoryId());
//
//        if(userReflectionCount!=null && userReflectionCount>0) return matchScore;

        int userAge = getUserAge(isRecommendation, currentAuthor, user);
        int ageDifference = Math.abs(userAge - author.getAuthorAge());
        matchScore += getAgeScore(ageDifference);

        matchScore += getGenderScore(author, user, currentAuthor, isRecommendation);
        matchScore += getCommunityScore(author, user, currentAuthor, isRecommendation);
        matchScore += getTagScore(story, currentStory, user, isRecommendation);

        return matchScore;
    }

    private int getUserAge(boolean isRecommendation, Author currentAuthor, UserEntity user) {
        return isRecommendation ? currentAuthor.getAuthorAge() : user.getUserAge();
    }

    private int getAgeScore(int ageDifference) {
        return (ageDifference <= 5) ? 15 : 0;
    }

    private int getGenderScore(Author author, UserEntity user, Author currentAuthor, boolean isRecommendation) {
        String authorGenderId = String.valueOf(author.getAuthorGenderId());
        String compareGenderId = String.valueOf(isRecommendation ? currentAuthor.getAuthorGenderId() : user.getUserGenderId());
        return authorGenderId.equals(compareGenderId) ? 20 : 0;
    }

    private int getCommunityScore(Author author, UserEntity user, Author currentAuthor, boolean isRecommendation) {
        List<Integer> communityIds = isRecommendation ? storyRepository.authorCommunityIds(currentAuthor.getAuthorId())
                : storyRepository.communityIds(user.getUserId());

        if (author.getAuthorCommunity() == null || communityIds.isEmpty()) {
            return 0;
        }

        return author.getAuthorCommunity().stream()
                .filter(community -> community.getCommunityId() != null && communityIds.contains(community.getCommunityId().ordinal()))
                .findFirst()
                .map(community -> 20)
                .orElse(0);
    }

    private int getTagScore(Story story, Story currentStory, UserEntity user, boolean isRecommendation) {
        List<Integer> storyTags = story.getTags().stream().map(StoryTag::getTagId).toList();
        List<Integer> comparisonTags = isRecommendation ? currentStory.getTags().stream().map(StoryTag::getTagId).toList()
                : user.getUserTag().stream().map(TagsUserMap::getTagId).toList();

        return storyTags.stream()
                .filter(comparisonTags::contains)
                .findFirst()
                .map(storyTag -> 45)
                .orElse(0);
    }

    private boolean hasMatchingLanguage(Story story, int userLanguage){
        for(StoryDetails storyDetails : story.getStoryDetails()){
            if (storyDetails.getLanguage().ordinal() == userLanguage)
                return true;
        }
        return false;
    }
}
