package in.lattice.baatcheet.story.service.impl.filter;

import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.story.dto.filter.*;
import in.lattice.baatcheet.story.enums.RegionalLanguage;
import in.lattice.baatcheet.story.enums.StoryType;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.story.repository.StoryTriggerRepository;
import in.lattice.baatcheet.story.service.filter.FilterService;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static in.lattice.baatcheet.author.service.impl.AuthorServiceImpl.getGenderAbv;
import static in.lattice.baatcheet.constants.ErrorMessage.VISITOR_NOT_FOUND_EXCEPTION;
@Service
public class FilterServiceImpl implements FilterService {
    private final StoryTriggerRepository triggerRepository;
    private static final int AGE_WEIGHT = 15;
    private static final int GENDER_WEIGHT = 20;
    private static final int COMMUNITY_WEIGHT = 20;
    private static final int TAGS_WEIGHT = 45;
    private static final int STORY_TYPE = 15;
    private static final int REACTION_TYPE = 15;
    private final StoryRepository storyRepository;
    private final AuthorRepository authorRepository;
    private final LocationRepository locationRepository;
    private final JwtUtil jwtUtils;
    private final CookieManager cookieManager;
    private final VisitorRepository visitorRepository;
    private static final Logger filterLogger = LoggerFactory.getLogger(FilterServiceImpl.class);
    public FilterServiceImpl(VisitorRepository visitorRepository, CookieManager cookieManager, JwtUtil jwtUtils,
                             LocationRepository locationRepository, AuthorRepository authorRepository,
                             StoryRepository storyRepository, StoryTriggerRepository triggerRepository){
        this.visitorRepository = visitorRepository;
        this.cookieManager = cookieManager;
        this.jwtUtils = jwtUtils;
        this.locationRepository = locationRepository;
        this.authorRepository = authorRepository;
        this.storyRepository = storyRepository;
        this.triggerRepository = triggerRepository;
    }

    @Override
    public List<TriggerListDTO> triggers(int userId) {
        List<TriggerListDTO> triggers = new ArrayList<>();
        List<Object[]> triggerObjs = triggerRepository.getTrigger();
        List<Object[]> userTriggerWithStatus = triggerRepository.getUserTriggers(userId);
        List<String> userTriggerDescList = userTriggerWithStatus.stream()
                .map(object -> (String) object[1])
                .toList();
        for (Object[] triggerObject : triggerObjs) {
            int triggerId = (int) triggerObject[0];
            String triggerName = (String) triggerObject[1];
            TriggerListDTO triggerListDTO = new TriggerListDTO();
            triggerListDTO.setTriggerId(triggerId);
            triggerListDTO.setTriggerName(triggerName);
            if (userTriggerDescList.contains(triggerName)) {
                triggerListDTO.setTriggerStatus("ACTIVE");
            } else {
                triggerListDTO.setTriggerStatus("INACTIVE");
            }
            triggers.add(triggerListDTO);
        }
        return triggers;
    }

    @Override
    @Transactional
    public ResponseEntity<FilterDTO> getFilteredStory(String token, FilterPayloadDTO filterPayload, int pageIndex, HttpServletRequest request, Integer id) {
        boolean isEmptyCriteria = (filterPayload.getTags() == null || filterPayload.getTags().isEmpty())
                && (filterPayload.getAuthorAge() == null || filterPayload.getAuthorAge().isEmpty())
                && (filterPayload.getStoryType() == null || filterPayload.getStoryType().isEmpty())
                && (filterPayload.getGender() == null || filterPayload.getGender().isEmpty())
                && (filterPayload.getCommunity() == null || filterPayload.getCommunity().isEmpty())
                && filterPayload.getReactionType() == null;
        String userType = cookieManager.getUserTypeFromCookie(request);
        if (isEmptyCriteria && filterPayload.getSortType() != null && (filterPayload.getTriggers() == null || filterPayload.getTriggers().isEmpty())) {
            if(token != null) {
                int userID = Integer.parseInt(jwtUtils.extractUserId(token));
                storyRepository.deleteTriggerUsingUserId(userID);
            }
            filterLogger.debug("user type {}", userType);
            if(token == null){
                Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
                filterLogger.debug("Retrieved visitor: {}", visitor);
                storyRepository.disableSafeUpdateMode();
                filterLogger.debug("Safe update mode disabled.");
                try {
                    storyRepository.deleteTriggerUsingVisitorId(visitor.getVisitorId());
                    filterLogger.debug("Visitor trigger deleted with visitorId: {}", visitor.getVisitorId());
                } catch (Exception e) {
                    filterLogger.error("Error while deleting triggers for visitorId: {}", visitor.getVisitorId(), e);
                } finally {
                    storyRepository.enableSafeUpdateMode();
                    filterLogger.debug("Safe update mode enabled.");
                }
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(FilterDTO.builder().searchResult(Collections.emptyList()).pagination(false).pageIndex(0).build());
        }
        if (isEmptyCriteria && filterPayload.getSortType() != null && !filterPayload.getTriggers().isEmpty() && token != null) {
            int userID = Integer.parseInt(jwtUtils.extractUserId(token));
            storyRepository.deleteTriggerUsingUserId(userID);
            for (Integer triggerId : filterPayload.getTriggers()) {
                String triggerName = storyRepository.getTriggerName(triggerId);
                storyRepository.insertTrigger(triggerId, userID, triggerName);
            }
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(FilterDTO.builder().searchResult(Collections.emptyList()).pagination(false).pageIndex(0).build());
        }
        if (token == null && isEmptyCriteria && filterPayload.getSortType() != null && !filterPayload.getTriggers().isEmpty() && id != null) {
            filterLogger.debug("Processing request without token: {}, id: {}, isEmptyCriteria: {}, sortType: {}, triggers: {}",
                    token, id, isEmptyCriteria, filterPayload.getSortType(), filterPayload.getTriggers());
            filterLogger.info("Conditions met for visitor ID: {}", id);
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
            filterLogger.debug("Retrieved visitor: {}", visitor);
            storyRepository.disableSafeUpdateMode();
            filterLogger.debug("Safe update mode disabled.");
            try {
                storyRepository.deleteTriggerUsingVisitorId(visitor.getVisitorId());
                filterLogger.info("Deleted trigger for visitorId: {}", visitor.getVisitorId());
            } catch (Exception e) {
                filterLogger.error("Error while deleting triggers for visitorId: {}", visitor.getVisitorId(), e);
            } finally {
                storyRepository.enableSafeUpdateMode();
                filterLogger.debug("Safe update mode enabled.");
            }
            for (Integer triggerId : filterPayload.getTriggers()) {
                String triggerName = storyRepository.getTriggerName(triggerId);
                storyRepository.insertTriggerForVisitor(triggerId, visitor.getVisitorId(), triggerName);
                filterLogger.info("Inserted trigger {} for visitorId: {}", triggerId, visitor.getVisitorId());
            }
            filterLogger.debug("Returning no content response.");
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(FilterDTO.builder().searchResult(Collections.emptyList()).pagination(false).pageIndex(0).build());
        }

        if (isEmptyCriteria) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(FilterDTO.builder().searchResult(Collections.emptyList()).pagination(false).pageIndex(0).build());
        }
        int userID = 0;
        if(token != null) {
            userID = Integer.parseInt(jwtUtils.extractUserId(token));
            storyRepository.deleteTriggerUsingUserId(userID);
        }else{
            Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
            storyRepository.disableSafeUpdateMode();
            storyRepository.deleteTriggerUsingVisitorId(visitor.getVisitorId());
            storyRepository.enableSafeUpdateMode();
        }
        List<Integer> tags = filterPayload.getTags();
        List<Integer> triggers = filterPayload.getTriggers();
        List<AgeRangeDTO> authorAge = filterPayload.getAuthorAge();
        List<Integer> storyTypes = filterPayload.getStoryType();
        List<Integer> gender = filterPayload.getGender();
        List<Integer> community = filterPayload.getCommunity();
        Integer reactionType = filterPayload.getReactionType();
        String sortType = filterPayload.getSortType();
        int pageSize = 2;
        List<Object[]> filteredResults = new ArrayList<>();
        FilterDTO storyListDTO;
        try {
            if (triggers != null && !triggers.isEmpty()) {
                for (Integer triggerId : triggers) {
                    String triggerName = storyRepository.getTriggerName(triggerId);
                    if(userID != 0) {
                        storyRepository.insertTrigger(triggerId, userID, triggerName);
                    }else {
                        Visitor visitor = visitorRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION+id));
                        storyRepository.insertTriggerForVisitor(triggerId, visitor.getVisitorId(), triggerName);
                    }
                }
            }
            final Integer[] triggerId = new Integer[1];
            if (tags != null && !tags.isEmpty()) {
                filteredResults.addAll(storyRepository.findByTagsIn(tags));
                filteredResults = filteredResults.stream()
                        .filter(story -> {
                            triggerId[0] = (Integer) story[6];
                            boolean ageInRange = true;
                            boolean genderMatch = true;
                            boolean storyTypeMatch = true;
                            boolean communityMatch = true;
                            boolean reactionTypeMatch = true;
                            if (authorAge != null && !authorAge.isEmpty()) {
                                for (AgeRangeDTO ageRange : authorAge) {
                                    Integer minAge = ageRange.getMinAge();
                                    Integer maxAge = ageRange.getMaxAge();
                                    ageInRange = isAuthorAgeInRange((Short) story[9], minAge, maxAge);
                                }
                            }
                            if (gender != null && !gender.isEmpty()) {
                                genderMatch = gender.stream()
                                        .anyMatch(genderVal -> story[11].equals(genderVal.byteValue()));
                            }
                            if (storyTypes != null && !storyTypes.isEmpty()) {
                                storyTypeMatch = storyTypes.stream()
                                        .anyMatch(storyType -> story[18].equals(storyType.byteValue()));
                            }
                            if (community != null && !community.isEmpty()) {
                                String storyCommunity = (String) story[17];
                                if (storyCommunity != null) {
                                    communityMatch = community.stream()
                                            .anyMatch(communityVal -> {
                                                if (storyCommunity.contains(",")) {
                                                    String[] parts = storyCommunity.split(",");
                                                    return Arrays.stream(parts)
                                                            .map(String::trim)
                                                            .anyMatch(part -> part.equals(String.valueOf(communityVal)));
                                                }
                                                return storyCommunity.equals(String.valueOf(communityVal));
                                            });
                                } else {
                                    communityMatch = false;
                                }
                            }
                            if (reactionType != null) {
                                String reactionTypesStr = String.valueOf(story[22]);
                                if (story[22] != null) {
                                    if (reactionTypesStr.contains(",")) {
                                        String[] reactionTypeValues = story[22].toString().split(",");
                                        List<Integer> reactionTypeList = Arrays.stream(reactionTypeValues)
                                                .map(Integer::parseInt)
                                                .toList();
                                        reactionTypeMatch = reactionTypeList.contains(reactionType);
                                    } else {
                                        reactionTypeMatch = reactionType == Integer.parseInt(reactionTypesStr);
                                    }
                                } else {
                                    reactionTypeMatch = false;
                                }
                            }
                            return ageInRange && genderMatch && storyTypeMatch && reactionTypeMatch && communityMatch;
                        })
                        .collect(Collectors.toList());
                if (triggers != null) {
                    filteredResults.removeIf(story -> triggers.stream().anyMatch(trigger -> Objects.equals(trigger, triggerId[0])));
                }
            } else {
                filteredResults.addAll(storyRepository.getAllStories());
                filteredResults = filteredResults.stream()
                        .filter(story -> {
                            triggerId[0] = (Integer) story[6];
                            boolean ageInRange = true;
                            boolean genderMatch = true;
                            boolean storyTypeMatch = true;
                            boolean communityMatch = true;
                            boolean reactionTypeMatch = true;
                            if (authorAge != null && !authorAge.isEmpty()) {
                                for (AgeRangeDTO ageRange : authorAge) {
                                    Integer minAge = ageRange.getMinAge();
                                    Integer maxAge = ageRange.getMaxAge();
                                    ageInRange = isAuthorAgeInRange((Short) story[9], minAge, maxAge);
                                }
                            }
                            if (gender != null && !gender.isEmpty()) {
                                genderMatch = gender.stream()
                                        .anyMatch(genderVal -> story[11].equals(genderVal.byteValue()));
                            }
                            if (storyTypes != null && !storyTypes.isEmpty()) {
                                storyTypeMatch = storyTypes.stream()
                                        .anyMatch(storyType -> story[18].equals(storyType.byteValue()));
                            }
                            if (community != null && !community.isEmpty()) {
                                String storyCommunity = (String) story[17];
                                if (storyCommunity != null) {
                                    communityMatch = community.stream()
                                            .anyMatch(communityVal -> {
                                                if (storyCommunity.contains(",")) {
                                                    String[] parts = storyCommunity.split(",");
                                                    return Arrays.stream(parts)
                                                            .map(String::trim)
                                                            .anyMatch(part -> part.equals(String.valueOf(communityVal)));
                                                }
                                                return storyCommunity.equals(String.valueOf(communityVal));
                                            });
                                } else {
                                    communityMatch = false;
                                }
                            }
                            if (reactionType != null) {
                                String reactionTypesStr = String.valueOf(story[22]);
                                if (story[22] != null) {
                                    if (reactionTypesStr.contains(",")) {
                                        String[] reactionTypeValues = story[22].toString().split(",");
                                        List<Integer> reactionTypeList = Arrays.stream(reactionTypeValues)
                                                .map(Integer::parseInt)
                                                .toList();
                                        reactionTypeMatch = reactionTypeList.contains(reactionType);
                                    } else {
                                        reactionTypeMatch = reactionType == Integer.parseInt(reactionTypesStr);
                                    }
                                } else {
                                    reactionTypeMatch = false;
                                }
                            }
                            return ageInRange && genderMatch && storyTypeMatch && reactionTypeMatch && communityMatch;
                        })
                        .collect(Collectors.toList());
                if (triggers != null) {
                    filteredResults.removeIf(story -> triggers.stream().anyMatch(trigger -> Objects.equals(trigger, triggerId[0])));
                }
            }
            Byte userLanguage;
            if(token != null) {
                userLanguage = storyRepository.getUserLanguage(Integer.parseInt(jwtUtils.extractUserId(token)));
            }else{
                userLanguage = visitorRepository.getVisitorLanguage(id);
            }

            List<FilterStoryDTO> filterStoryDTOList = processAndConvertResults(filteredResults, token, userLanguage);
            filterStoryDTOList.forEach(story -> {
                int score = calculateScore(story, filterPayload);
                story.setScore(score);
            });
            filterStoryDTOList = filterStoryDTOList.stream()
                    .filter(story -> story.getScore() > 0)
                    .collect(Collectors.toList());
            if (sortType != null && sortType.equals("DURATION")) {
                filterStoryDTOList.sort(Comparator.comparingInt(FilterStoryDTO::getReadTime).reversed());
            }
            if (sortType != null && sortType.equals("RELEVANCE")) {
                filterStoryDTOList.sort(Comparator
                        .comparingInt(FilterStoryDTO::getScore)
                        .reversed()
                        .thenComparing(Comparator.comparing(FilterStoryDTO::getUpdatedOn).reversed()));
            }
            if (sortType != null && sortType.equals("DATE")) {
                if (storyTypes != null && !storyTypes.isEmpty() && reactionType != null) {
                    filterStoryDTOList.sort(Comparator
                            .comparing(FilterStoryDTO::getUpdatedOn)
                            .reversed());
                } else {
                    filterStoryDTOList.sort(Comparator
                            .comparingInt(FilterStoryDTO::getScore)
                            .reversed()
                            .thenComparing(Comparator.comparing(FilterStoryDTO::getUpdatedOn).reversed()));
                }
            }

            for (FilterStoryDTO story : filterStoryDTOList) {
                String regionalDesc = storyRepository.storyDesc(story.getStoryId(), userLanguage);
                String regionalTitle = storyRepository.getRegionalTitle(story.getStoryId(), userLanguage);
                if (regionalDesc != null && !regionalDesc.isBlank())
                    story.setStoryDesc(regionalDesc);
                if (regionalTitle != null && !regionalTitle.isBlank())
                    story.setStoryTitle(regionalTitle);
            }
            // Apply pagination
            int startIndex = pageIndex * pageSize;
            int endIndex = Math.min(startIndex + pageSize, filterStoryDTOList.size());
            List<FilterStoryDTO> paginatedStoryDTOList = filterStoryDTOList.subList(startIndex, endIndex);
            boolean pagination = endIndex < filterStoryDTOList.size();
            pageIndex = pagination ? pageIndex + 1 : 0;
            storyListDTO = FilterDTO.builder()
                    .searchResult(paginatedStoryDTOList)
                    .pagination(pagination)
                    .pageIndex(pageIndex)
                    .build();
            if (paginatedStoryDTOList.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(storyListDTO);
            }

        } catch (Exception e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(storyListDTO);
    }

    public static boolean isAuthorAgeInRange(short authorAge, Integer minAge, Integer maxAge) {
        return authorAge >= minAge && authorAge <= maxAge;
    }
    private List<FilterStoryDTO> processAndConvertResults(List<Object[]> filteredResults, String token, Byte preferredLanguage) {
        Map<Integer, List<TagFilterDTO>> storyTagsMap = new HashMap<>();
        Map<Integer, List<TriggerFilterDTO>> storyTriggersMap = new HashMap<>();
        int userLanguage;
        if(token != null) {
            int userId = Integer.parseInt(jwtUtils.extractUserId(token));
            userLanguage = (storyRepository.getUserLanguage(userId)).intValue();
        } else {
            userLanguage = preferredLanguage;
        }
        filteredResults.forEach(objects -> {
            String tagName;
            if (userLanguage == RegionalLanguage.HINDI.ordinal())
                tagName = storyRepository.getHindiTagName((Integer) objects[5]);
            else
                tagName = storyRepository.getTagName((Integer) objects[5]);
            String triggerName;
            Integer storyId = (Integer) objects[0];
            List<TagFilterDTO> storyTags = storyTagsMap.getOrDefault(storyId, new ArrayList<>());
            List<TriggerFilterDTO> storyTriggers = storyTriggersMap.getOrDefault(storyId, new ArrayList<>());
            TagFilterDTO newTagDTO = TagFilterDTO.builder()
                    .tagId((Integer) objects[5])
                    .tagName(tagName)
                    .build();
            if (!storyTags.stream().anyMatch(tagDTO -> tagDTO.getTagId().equals(newTagDTO.getTagId()))) {
                storyTags.add(newTagDTO);
            }
            if (objects[6] != null) {
                if (userLanguage == RegionalLanguage.HINDI.ordinal())
                    triggerName = storyRepository.getHindiTriggerName((Integer) objects[6]);
                else
                    triggerName = storyRepository.getTriggerName((Integer) objects[6]);
                TriggerFilterDTO newTriggerDTO = TriggerFilterDTO.builder()
                        .triggerId((Integer) objects[6])
                        .triggerName(triggerName)
                        .build();
                if (!storyTriggers.stream().anyMatch(triggerDTO -> {
                    Integer existingTriggerId = triggerDTO.getTriggerId();
                    return existingTriggerId != null && existingTriggerId.equals(newTriggerDTO.getTriggerId());
                })) {
                    storyTriggers.add(newTriggerDTO);
                }
            }
            storyTagsMap.put(storyId, storyTags);
            storyTriggersMap.put(storyId, storyTriggers);
        });
        List<FilterStoryDTO> filterStoryDTOList = new ArrayList<>();
        for (Integer storyId : storyTagsMap.keySet()) {
            FilterStoryDTO filterStoryDTO = convertObjectArrayToStoryDTO(Objects.requireNonNull(filteredResults.stream()
                    .filter(objects -> Objects.equals(objects[0], storyId))
                    .findFirst()
                    .orElse(null)), token);
            filterStoryDTO.setTags(storyTagsMap.get(storyId));
            filterStoryDTO.setTriggers(storyTriggersMap.get(storyId));
            filterStoryDTOList.add(filterStoryDTO);
        }
        return filterStoryDTOList;
    }
    private List<StoryType> convertByteToStoryTypeList(Byte storyTypeByte) {
        if (storyTypeByte == null) {
            return Collections.emptyList();
        }
        int ordinalValue = storyTypeByte;
        if (ordinalValue >= 0 && ordinalValue < StoryType.values().length) {
            return Collections.singletonList(StoryType.values()[ordinalValue]);
        } else {
            return Collections.emptyList();
        }
    }
    private static List<Integer> convertStoryTypeListToOrdinals(List<StoryType> storyTypes) {
        if (storyTypes == null) {
            return Collections.emptyList(); // or null or an appropriate default value
        }
        return storyTypes.stream()
                .map(Enum::ordinal)
                .toList();
    }
    public FilterStoryDTO convertStoryViewDTOToStoryListDTO(StoryViewDTO storyViewDTO, String token) {
        int userId = 0;
        Optional<Integer> storyId = Optional.empty();
        if (token != null) {
            userId = Integer.parseInt(jwtUtils.extractUserId(token));
        }
        List<StoryType> storyTypes = storyViewDTO.getStoryType();
        List<Integer> storyTypeOrdinals = convertStoryTypeListToOrdinals(storyTypes);
        if (userId != 0) {
            storyId = storyRepository.getStoryFromIds(storyViewDTO.getStoryId(), userId);
        }
        Author author = authorRepository.findById(storyViewDTO.getAuthorId()).orElseThrow(()-> new EntityNotFoundException("Author not found with id: "+storyViewDTO.getAuthorId()));
        Byte userLanguage;
        if(userId != 0) {
            userLanguage = storyRepository.getUserLanguage(userId);
        }else{
            userLanguage = (byte) RegionalLanguage.ENGLISH.ordinal();
        }
        String authorName;
        if(userLanguage == 0) {
            assert author != null;
            authorName = author.getAuthorName();
        }else {
            if(author.getAuthorNameHi() == null){
                authorName = author.getAuthorName();
            }else {
                authorName = author.getAuthorNameHi();
            }
        }
        String countryName = locationRepository.getLocationName(author.getAuthorCountryId());
        String stateName = locationRepository.getLocationName(author.getAuthorStateId());
        return FilterStoryDTO.builder()
                .storyId(storyViewDTO.getStoryId())
                .storyTitle(storyViewDTO.getTitle())
                .storyDesc(storyViewDTO.getStoryDescription())
                .tags(Stream.of(storyViewDTO.getTagId())
                        .map(tagId -> TagFilterDTO.builder().tagId(tagId).build())
                        .toList())
                .triggers(Stream.of(storyViewDTO.getTriggerId())
                        .map(triggerId -> TriggerFilterDTO.builder()
                                .triggerId(triggerId)
                                .build())
                        .toList())
                .speechBubbleColor(storyViewDTO.getSpeechBubbleColor())
                .storyBackgroundCardUri(storyViewDTO.getStoryBackgroundCardUri())
                .author(FilterAuthorDTO.builder()
                        .authorId(storyViewDTO.getAuthorId())
                        .authorName(authorName)
                        .authorAge(storyViewDTO.getAuthorAge())
                        .authorAvatar(storyViewDTO.getAuthorAvatar())
                        .authorGenderId(Integer.valueOf(storyViewDTO.getAuthorGenderId()))
                        .authorGenderName(storyViewDTO.getAuthorGenderName())
                        .authorCityId(storyViewDTO.getAuthorCityId())
                        .authorCityName(storyViewDTO.getAuthorCityName())
                        .authorStateId(storyViewDTO.getStoryId())
                        .authorCountryId(storyViewDTO.getAuthorCountryId())
                        .authorCommunity(storyViewDTO.getAuthorCommunityIds()
                                .stream()
                                .map(communityId -> CommunityAdminDTO.builder()
                                        .community(communityId)
                                        .build())
                                .toList())
                        .build())
                .authorId(storyViewDTO.getAuthorId())
                .readTime(storyViewDTO.getReadTime())
                .saved(storyId.isPresent())
                .authorGenderAbv(getGenderAbv(author))
                .country(countryName)
                .state(stateName)
                .updatedOn(storyViewDTO.getUpdatedOn())
                .reactionType(storyViewDTO.getReactionType() != null ? storyViewDTO.getReactionType() : null)
                .storyType(storyTypeOrdinals)
                .build();
    }
    private FilterStoryDTO convertObjectArrayToStoryDTO(Object[] objects, String token) {
        StoryViewDTO storyViewDTO = new StoryViewDTO();
        storyViewDTO.setStoryId((Integer) objects[0]);
        storyViewDTO.setTitle((String) objects[1]);
        storyViewDTO.setStoryDescription((String) objects[2]);
        storyViewDTO.setSpeechBubbleColor((String) objects[3]);
        storyViewDTO.setStoryBackgroundCardUri((String) objects[4]);
        storyViewDTO.setTagId((Integer) objects[5]);
        storyViewDTO.setTriggerId((Integer) objects[6]);
        storyViewDTO.setAuthorId((Integer) objects[7]);
        storyViewDTO.setAuthorName((String) objects[8]);
        storyViewDTO.setAuthorAge((Short) objects[9]);
        storyViewDTO.setAuthorAvatar((String) objects[10]);
        storyViewDTO.setAuthorGenderId((Byte) objects[11]);
        storyViewDTO.setAuthorGenderName((String) objects[12]);
        storyViewDTO.setAuthorCityId((Integer) objects[13]);
        storyViewDTO.setAuthorCityName((String) objects[14]);
        storyViewDTO.setAuthorStateId((Integer) objects[15]);
        storyViewDTO.setAuthorCountryId((Integer) objects[16]);
        storyViewDTO.setAuthorCommunity((String) objects[17]);
        String authorCommunity = storyViewDTO.getAuthorCommunity();
        List<Integer> communityIds = new ArrayList<>();
        if (authorCommunity != null) {
            communityIds = Arrays.stream(authorCommunity.split(","))
                    .map(Integer::valueOf)
                    .toList();
        }
        storyViewDTO.setAuthorCommunityIds(communityIds);
        Byte storyTypeByte = (Byte) objects[18];
        List<StoryType> storyTypes = convertByteToStoryTypeList(storyTypeByte);
        storyViewDTO.setStoryType(storyTypes);
        storyViewDTO.setReadTime((Integer) objects[19]);
        storyViewDTO.setIsSaved((Boolean) objects[20]);
        Timestamp timestamp = (Timestamp) objects[21];
        Instant instant = timestamp.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(instant, zoneId);
        storyViewDTO.setUpdatedOn(zonedDateTime);
        Object reactionTypeObject = objects[22];
        List<Integer> reactionTypes = new ArrayList<>();
        if (reactionTypeObject != null) {
            if (reactionTypeObject instanceof Byte byteValue) {
                reactionTypes.add(byteValue.intValue());
            } else if (reactionTypeObject instanceof String reactionTypeString) {
                reactionTypes.addAll(Arrays.stream(reactionTypeString.split(","))
                        .map(Integer::parseInt)
                        .toList());
            }
        }
        storyViewDTO.setReactionType(reactionTypes);
        return convertStoryViewDTOToStoryListDTO(storyViewDTO, token);
    }
    private int calculateScore(FilterStoryDTO story, FilterPayloadDTO filterPayload) {
        int score = 0;
        if (filterPayload.getAuthorAge() != null && !filterPayload.getAuthorAge().isEmpty()) {
            int storyAuthorAge = story.getAuthor().getAuthorAge();
            if (filterPayload.getAuthorAge().stream().anyMatch(ageRange ->
                    ageRange.getMinAge() <= storyAuthorAge && storyAuthorAge <= ageRange.getMaxAge())) {
                score += AGE_WEIGHT;
            }
        }
        if (filterPayload.getGender() != null && story.getAuthor().getAuthorGenderId() != null &&
                filterPayload.getGender().contains(story.getAuthor().getAuthorGenderId())) {
            score += GENDER_WEIGHT;
        }
        // For community, show the story only if it matches the filterPayload
        if (filterPayload.getCommunity() != null && !filterPayload.getCommunity().isEmpty() &&
                story.getAuthor().getAuthorCommunity() != null && !story.getAuthor().getAuthorCommunity().isEmpty()) {
            List<Integer> userCommunityIds = filterPayload.getCommunity();
            List<Integer> authorCommunityIds = story.getAuthor().getAuthorCommunity().stream()
                    .map(CommunityAdminDTO::getCommunity)
                    .toList();
            boolean commonCommunity = userCommunityIds.stream().anyMatch(authorCommunityIds::contains);
            if (commonCommunity) {
                score += COMMUNITY_WEIGHT;
            }
        }
        List<Integer> storyTagIds = story.getTags().stream()
                .map(TagFilterDTO::getTagId)
                .toList();
        if (filterPayload.getTags() != null && !filterPayload.getTags().isEmpty() &&
                story.getTags() != null && !story.getTags().isEmpty() &&
                filterPayload.getTags().stream().anyMatch(storyTagIds::contains)) {
            score += TAGS_WEIGHT;
        }
        List<Integer> filterStoryTypes = filterPayload.getStoryType();
        List<Integer> storyTypes = story.getStoryType();
        if (filterStoryTypes != null && !filterStoryTypes.isEmpty() &&
                storyTypes != null && !storyTypes.isEmpty() &&
                storyTypes.stream().anyMatch(filterStoryTypes::contains)) {
            score += STORY_TYPE;
        }
        Integer filterReactionType = filterPayload.getReactionType();
        List<Integer> reactionTypes = story.getReactionType();
        if (filterReactionType != null && reactionTypes != null && !reactionTypes.isEmpty() &&
                reactionTypes.contains(filterReactionType)) {
            score += REACTION_TYPE;
        }
        if (filterPayload.getTriggers() != null && !filterPayload.getTriggers().isEmpty() &&
                story.getTriggers() != null && !story.getTriggers().isEmpty() &&
                filterPayload.getTriggers().stream().anyMatch(triggerId ->
                        story.getTriggers().stream().anyMatch(storyTriggerDTO ->
                                triggerId.equals(storyTriggerDTO.getTriggerId())
                        )
                )) {
            return 0;
        } else {
            score += 1;
        }
        return score;
    }
}