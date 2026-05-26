package in.lattice.baatcheet.story.fuzzysearch;


import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.story.dto.AuthorDTO;
import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;
import in.lattice.baatcheet.story.dto.search.StoryListDTO;
import in.lattice.baatcheet.story.enums.StoryType;
import in.lattice.baatcheet.story.repository.NgramScoreRepository;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.story.util.Utility;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static in.lattice.baatcheet.constants.ErrorMessage.AUTHOR_NOT_FOUND_ERROR;
import static in.lattice.baatcheet.constants.ErrorMessage.VISITOR_NOT_FOUND_EXCEPTION;

@Service
public class FuzzySearch {

    private final StoryRepository storyRepository;
    private final JwtUtil jwtUtils;
    private final NgramScoreRepository ngramScoreRepository;
    private final VisitorRepository visitorRepository;
    private final Utility utility;
    private final AuthorRepository authorRepository;

    private Map<Integer, List<TriggerDTO>> storyTriggerMap;
    private Map<Integer, Object[]> authorMap;
    private Map<Integer, List<StoryType>> storyTypeMap;
    private Map<Integer, List<TagDTO>> storyTagMap;
    private static final Logger fuzzySearchLogger = LoggerFactory.getLogger(FuzzySearch.class);
    public FuzzySearch(StoryRepository storyRepository, JwtUtil jwtUtils, NgramScoreRepository ngramScoreRepository, VisitorRepository visitorRepository, Utility utility, AuthorRepository authorRepository) {
        this.storyRepository = storyRepository;
        this.jwtUtils = jwtUtils;
        this.ngramScoreRepository = ngramScoreRepository;
        this.visitorRepository = visitorRepository;
        this.utility = utility;
        this.authorRepository = authorRepository;
    }

    public static int determineNValue(int length) {
        if (length <= 3) return 2; // Short words -> bigrams
        else if (length <= 6) return 3; // Medium words -> trigrams
        else return 4; // Longer words -> 4-grams
    }

    public Map<Integer, Double> search(String query) {
            if ("null".equals(query) || query.trim().isEmpty()) {
                return Collections.emptyMap();
            }
            // Generate n-grams for the query
            int n = determineNValue(query.length());
            List<String> queryNgrams = generateNgrams(query, n); // Assuming trigrams
            fuzzySearchLogger.debug("Generated n-grams {}", queryNgrams);
            logNgramOccurrences(154, queryNgrams);
            // Map to store final scores for each storyId
            Map<Integer, Double> finalScoresByStoryId = new ConcurrentHashMap<>();
            for (String ngram : queryNgrams) {
                // Find matching strings in the repository based on the n-gram
                List<Object[]> matchingTerms = storyRepository.getMatchingStoriesByNgram(ngram);
                fuzzySearchLogger.debug("Searching for n-gram: {}", ngram);
                // Ensure the result is not null and not empty
                if (matchingTerms != null && !matchingTerms.isEmpty()) {
                    matchingTerms.forEach(term -> {
                        // Assuming term[0] is storyId (Integer) and term[1] is score (Double)
                        Integer storyId = (Integer) term[0];
                        Double score = term[1] != null ? (Double) term[1] : 0.0; // Default to 0 if score is null
                        // Sum scores for the same storyId
                        finalScoresByStoryId.merge(storyId, score, Double::sum);
                        if (storyId == 154)
                            fuzzySearchLogger.debug("Found story ID {} with score {}", storyId, score);
                    });
                }
            }
            // Define the maximum value for replacing Infinity
            double maxScore = Double.MAX_VALUE;
            // Replace Infinity with the maximum value
            finalScoresByStoryId.replaceAll((key, value) -> Double.isInfinite(value) ? maxScore : value);
            fuzzySearchLogger.debug("Final scores by story ID 154: {}", finalScoresByStoryId.get(154));
            return finalScoresByStoryId;
    }
    public void logNgramOccurrences(int storyId, List<String> queryNgrams) {
        // Fetch the story's relevant fields
        Object[] storyDetails = storyRepository.getStoryDetailsById(storyId);
        for (Object obj : storyDetails) {
            Object[] innerArray = (Object[]) obj;
            // Extract values from the inner array
            Integer id = (Integer) innerArray[0];
            String storyTitle = (String) innerArray[1];
            String keywords = (String) innerArray[2];
            String storyDesc = (String) innerArray[3];
            String sectionContent = (String) innerArray[4];
            // Log the values
            fuzzySearchLogger.debug("Story ID {} - Title: {}, Keywords: {}, Description: {}, section: {}", id, storyTitle, keywords, storyDesc, sectionContent);
            for (String ngram : queryNgrams) {
                int count = countOccurrences(storyTitle, ngram) +
                        countOccurrences(storyDesc, ngram) +
                        countOccurrences(keywords, ngram) +
                        countOccurrences(sectionContent, ngram);

                // Log the occurrences
                fuzzySearchLogger.debug("N-gram '{}' found {} times in story ID {}", ngram, count, storyId);
            }
        }
        // Count occurrences of each n-gram
    }

    // Helper method to count occurrences of a substring
    private int countOccurrences(String text, String ngram) {
        if (text == null || ngram == null || ngram.isEmpty()) return 0;

        text = text.toLowerCase();
        ngram = ngram.toLowerCase();

        // Use regex to find unique occurrences
        String regex = "(?i)" + Pattern.quote(ngram); // Case-insensitive matching
        Matcher matcher = Pattern.compile(regex).matcher(text);

        // Use a Set to track unique occurrences
        Set<Integer> uniqueIndices = new HashSet<>();
        while (matcher.find()) {
            uniqueIndices.add(matcher.start()); // Store the starting index of each match
        }
        return uniqueIndices.size();
    }


    private List<String> generateNgrams(String input, int n) {
        List<String> ngrams = new ArrayList<>();
        for (int i = 0; i <= input.length() - n; i++) {
            ngrams.add(input.substring(i, i + n));
        }
        return ngrams;
    }

    public PaginatedStoryResultDTO getMatchingStory(String query, String token, int pageIndex, Integer visitorId) {
        PaginatedStoryResultDTO storyListDTO;
        try {
            Map<Integer, Double> searchResult = search(query);
            Integer userId = token == null ? null : Integer.parseInt(jwtUtils.extractUserId(token));
            List<Integer> storyIds = new ArrayList<>(searchResult.keySet());

            authorMap = new ConcurrentHashMap<>();
            List<Object[]> authors = ngramScoreRepository.authorDetails();
            fetchAuthorMap(authors);

            if (userId != null) {
                storyIds = filterStoriesByTriggerIds(storyIds, userId);
            }else if(visitorId!=null){
                storyIds = filterStoriesByTriggerIdsForVisitor(storyIds,visitorId);
            }

            List<Object[]> storyListDTOByQuery = storyRepository.storiesByIds(storyIds)
                    .parallelStream()
                    .toList();

            storyTypeMap = new ConcurrentHashMap<>();
            List<Object[]> storyTypes = ngramScoreRepository.findAllStoryTypes();
            populateStoryTypeMap(storyTypes);

            storyTagMap = new ConcurrentHashMap<>();
            List<Object[]> storyTags = ngramScoreRepository.storyTags();
            populateStoryTagMap(storyTags);

            storyTriggerMap = new ConcurrentHashMap<>();
            List<Object[]> storyTriggers = ngramScoreRepository.storyTriggers();
            populateStoryTriggerMap(storyTriggers);

            List<StoryListDTO> matchingStories = storyListDTOByQuery.stream()
                    .parallel()
                    .map(this::convertObjectToStoryList)
                    .toList();

            matchingStories.forEach(storyListDTOForScore -> {
                int storyId = storyListDTOForScore.getStoryId();
                if (searchResult.containsKey(storyId)) {
                    double score = searchResult.get(storyId);
                    storyListDTOForScore.setScore(score);
                }
                fuzzySearchLogger.debug("Score {} for story Id :{}", storyListDTOForScore.getScore(), storyId);
            });

            // Pagination logic
            int pageSize = 4;
            int totalMatchingStories = matchingStories.size();

            // Ensure pageIndex is within bounds
            if (pageIndex < 0 || pageIndex * pageSize >= totalMatchingStories) {
                return PaginatedStoryResultDTO.builder()
                        .searchResult(Collections.emptyList())
                        .pagination(false)
                        .pageIndex(0)
                        .build();
            }

            int startIndex = pageIndex * pageSize;
            int endIndex = Math.min(startIndex + pageSize, matchingStories.size());

            Comparator<StoryListDTO> storyComparator = Comparator.comparingDouble(StoryListDTO::getScore).reversed();
            List<StoryListDTO> sortedMatchingStories = matchingStories.stream()
                    .sorted(storyComparator)
                    .toList();

            List<StoryListDTO> paginatedStoryDTOList = sortedMatchingStories.subList(startIndex, endIndex);

            languageConversion(paginatedStoryDTOList,token,visitorId);

            boolean pagination = endIndex < sortedMatchingStories.size();
            pageIndex = pagination ? pageIndex + 1 : 0;

            storyListDTO = PaginatedStoryResultDTO.builder()
                    .searchResult(paginatedStoryDTOList)
                    .pagination(pagination)
                    .pageIndex(pageIndex)
                    .build();
        } catch (Exception e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
        return storyListDTO;
    }

    private void languageConversion(List<StoryListDTO> storyList, String token, Integer visitorId){

        Integer userId = null;
        int userLanguage;

        if(token!=null){
            userId = Integer.parseInt(jwtUtils.extractUserId(token));
            userLanguage = storyRepository.getUserLanguage(userId).intValue();
        }
        else{
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            userLanguage=visitor.getLanguageEnum().ordinal();
        }

        for(StoryListDTO story : storyList){
            setTagsAndTriggers(story, token, userLanguage);
            setAuthorDetails(story, userLanguage);
        }

    }

    private void setTagsAndTriggers(StoryListDTO story, String token, int preferredLanguage) {
        story.setTags(utility.getTagList(story.getTags().stream().map(TagDTO::getTagId).toList(), token, preferredLanguage));
        story.setTriggers(utility.getTriggerList(story.getTriggers().stream().map(TriggerDTO::getTriggerId).toList(), token, preferredLanguage));
    }

    private void setAuthorDetails(StoryListDTO story, int userLanguage) {
        Author author = authorRepository.findById(story.getAuthorId())
                .orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR + story.getAuthorId()));

        story.setAuthorName(getAuthorName(author, userLanguage));

    }

    private String getAuthorName(Author author, int userLanguage) {
        if (userLanguage == 0) {
            return author.getAuthorName();
        } else {
            return author.getAuthorNameHi() != null ? author.getAuthorNameHi() : author.getAuthorName();
        }
    }

    private void fetchAuthorMap(List<Object[]> authors) {
        for (Object[] author : authors) {
            Integer authorId = (Integer) author[0];
            authorMap.put(authorId, author);
        }
    }

    private List<Integer> filterStoriesByTriggerIds(List<Integer> storyIds, Integer userId) {
        if (userId > 0) {
            // Fetch trigger IDs associated with the user
            List<Integer> triggerIds = storyRepository.getTriggers(userId).parallelStream()
                    .toList();
            // Filter out story IDs based on trigger IDs
            storyIds = storyIds.stream()
                    .parallel()
                    .filter(storyId -> !ngramScoreRepository.matchingStoryIds(triggerIds).contains(storyId))
                    .toList();
        }
        return storyIds;
    }

    private List<Integer> filterStoriesByTriggerIdsForVisitor(List<Integer> storyIds, Integer visitorId) {

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            // Fetch trigger IDs associated with the Visitor
            List<Integer> triggerIds = visitorRepository.findTriggerIdsByVisitorId(visitor.getVisitorId());

            // Filter out story IDs based on trigger IDs
            storyIds = storyIds.stream()
                    .parallel()
                    .filter(storyId -> !ngramScoreRepository.matchingStoryIds(triggerIds).contains(storyId))
                    .toList();

        return storyIds;
    }

    private void populateStoryTypeMap(List<Object[]> storyTypes) {
        for (Object[] storyType : storyTypes) {
            int storyId = (Integer) storyType[0];
            int storyTypeId = (Byte) storyType[1];
            storyTypeMap.computeIfAbsent(storyId, k -> new ArrayList<>());
            List<StoryType> storyTypeList = storyTypeMap.get(storyId);
            storyTypeList.add(StoryType.values()[storyTypeId]);
        }
    }

    private void populateStoryTagMap(List<Object[]> storyTags) {
        for (Object[] storyTag : storyTags) {
            int storyId = (Integer) storyTag[0];
            int storyTagId = (Integer) storyTag[1];
            String storyTagDesc = (String) storyTag[2];
            storyTagMap.computeIfAbsent(storyId, k -> new ArrayList<>());
            List<TagDTO> storyTagList = storyTagMap.get(storyId);
            // Check if the tag is already present in the list
            boolean tagExists = storyTagList.stream()
                    .anyMatch(tag -> tag.getTagId() == storyTagId && tag.getTagName().equals(storyTagDesc));
            if (!tagExists) {
                storyTagList.add(new TagDTO(storyTagId, storyTagDesc));
            }
        }
    }

    private void populateStoryTriggerMap(List<Object[]> storyTriggers) {
        for (Object[] storyTrigger : storyTriggers) {
            int storyId = (Integer) storyTrigger[0];
            int storyTriggerId = (Integer) storyTrigger[1];
            String storyTriggerDesc = (String) storyTrigger[2];
            storyTriggerMap.computeIfAbsent(storyId, id -> new ArrayList<>());
            List<TriggerDTO> storyTriggerList = storyTriggerMap.get(storyId);
            storyTriggerList.add(new TriggerDTO(storyTriggerId, storyTriggerDesc));
        }
    }

    private StoryListDTO convertObjectToStoryList(Object[] objects) {
        Integer authorId = (Integer) objects[1];
        Integer storyId = (Integer) objects[0];
        List<TagDTO> tags = storyTagMap.get(storyId);
        List<TriggerDTO> triggers = storyTriggerMap.get(storyId);
        List<StoryType> storyTypes = storyTypeMap.get(storyId);
        StoryListDTO storyListDTO = new StoryListDTO();
        storyListDTO.setStoryId((Integer) objects[0]);
        storyListDTO.setAuthorId((Integer) objects[1]);
        storyListDTO.setAuthorName((String) objects[2]);
        storyListDTO.setKeywords((String) objects[8]);
        storyListDTO.setOriginalLanguage((Byte) objects[10]);
        storyListDTO.setSpeechBubbleColor((String) objects[12]);
        storyListDTO.setStatus((Byte) objects[13]);
        storyListDTO.setStoryBackgroundCardUri((String) objects[14]);
        storyListDTO.setStoryDesc(storyRepository.defaultDescription((Integer) objects[0]));
        storyListDTO.setStoryTitle((String) objects[16]);
        storyListDTO.setTags(tags);
        storyListDTO.setTriggers(triggers != null ? triggers : Collections.emptyList());
        storyListDTO.setStoryType(storyTypes);
        Object[] authorObj = authorMap.get(authorId);
        AuthorDTO authorDTO = new AuthorDTO();
        int countryId = (authorObj[3] != null) ? (Integer) authorObj[3] : 0;
        int stateId = (authorObj[5] != null) ? (Integer) authorObj[5] : 0;
        int cityId = (authorObj[6] != null) ? (Integer) authorObj[6] : 0;
        authorDTO.setAuthorAvatar((String) authorObj[1]);
        authorDTO.setAuthorAge(Integer.valueOf((Short) authorObj[2]));
        Byte genderId = ((Byte) authorObj[4]);
        in.lattice.baatcheet.common.GenderEnum genderEnum = GenderEnum.values()[genderId];
        authorDTO.setAuthorGenderId(genderEnum);
        authorDTO.setAuthorGenderAbv(getGenderAbv(authorDTO));
        authorDTO.setAuthorCountryName(ngramScoreRepository.location(countryId) );
        authorDTO.setAuthorStateName(ngramScoreRepository.location(stateId));
        authorDTO.setAuthorCityName(ngramScoreRepository.location(cityId));
        storyListDTO.setAuthorAvatar(authorDTO.getAuthorAvatar());
        storyListDTO.setAuthorGenderAbv(authorDTO.getAuthorGenderAbv());
        storyListDTO.setAuthorAge(authorDTO.getAuthorAge());
        storyListDTO.setCountry(authorDTO.getAuthorCountryName());
        storyListDTO.setState(authorDTO.getAuthorStateName());
        storyListDTO.setCity(authorDTO.getAuthorCityName());
        storyListDTO.setReadTime((Integer) objects[11]);
        storyListDTO.setSaved((Boolean) objects[7]);
        return storyListDTO;
    }

    private static String getGenderAbv(AuthorDTO author) {
        return switch (author.getAuthorGenderId()) {
            case MALE -> "M";
            case FEMALE -> "F";
            case TRANSGENDER -> "TG";
            case NON_BINARY -> "NB";
            default -> "";
        };
    }

}