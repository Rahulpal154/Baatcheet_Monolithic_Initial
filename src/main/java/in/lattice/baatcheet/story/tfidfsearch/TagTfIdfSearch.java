package in.lattice.baatcheet.story.tfidfsearch;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.story.addingstories.TFIDFProcessor;
import in.lattice.baatcheet.story.dto.AuthorDTO;
import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import in.lattice.baatcheet.story.dto.search.PaginatedStoryResultDTO;
import in.lattice.baatcheet.story.dto.search.StoryListDTO;
import in.lattice.baatcheet.story.enums.StoryType;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.story.repository.TfidfScoreRepository;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class TagTfIdfSearch {
    @Autowired
    private StoryRepository storyRepository;
    @Autowired
    private JwtUtil jwtUtils;
    @Autowired
    private VisitorRepository visitorRepository;
    @Autowired
    private TFIDFProcessor tfidfProcessor;
    @Autowired
    private TfidfScoreRepository tfidfScoreRepository;
    Map<Integer, List<StoryType>> storyTypeMap;
    Map<Integer, List<TagDTO>> storyTagMap;
    Map<Integer, List<TriggerDTO>> storyTriggerMap;
    Map<Integer, Object[]> authorMap;
    String stateName = null;
    String countryName = null;
    String cityName = null;
    private static final Logger searchLogger = LoggerFactory.getLogger(TagTfIdfSearch.class);
    private final Map<String, Map<String, Double>> tfIdfScores;
    public TagTfIdfSearch(List<String> stringList) {
        tfIdfScores = new HashMap<>();
        for (String tag : stringList) {
            Map<String, Double> tagTfIdfScores = calculateTFIDF(tag, stringList);
            tfIdfScores.put(tag, tagTfIdfScores);
        }
    }
    private static Map<String, Double> calculateTF(String tag) {
        Map<String, Double> tfMap = new HashMap<>();
        // Check if tag is null
        if (tag != null) {
            String[] words = tag.split(" ");
            int totalWords = 0; // Updated to count non-empty and non-null words
            // Count the occurrence of each unique non-empty and non-null word
            for (String word : words) {
                if (!word.trim().isEmpty() && !word.equalsIgnoreCase("null")) {
                    tfMap.put(word, tfMap.getOrDefault(word, 0.0) + 1.0);
                    totalWords++;
                }
            }
            if (totalWords > 0) {
                // Calculate TF for each word
                for (Map.Entry<String, Double> entry : tfMap.entrySet()) {
                    double tf = entry.getValue() / totalWords;
                    tfMap.put(entry.getKey(), tf);
                }
            }
        }
        return tfMap;
    }
    private static double calculateIDF(List<String> stringList, String termToCheck) {
        int documentFrequency = 0;
        for (String string : stringList) {
            if (string != null && string.contains(termToCheck)) {
                documentFrequency++;
            }
        }
        double idf = Math.log10((double) stringList.size() / (documentFrequency + 1)); // Adding 1 to avoid division by zero
        idf = Math.abs(idf);
        return idf;
    }
    public static Map<String, Double> calculateTFIDF(String string, List<String> stringList) {
        Map<String, Double> tfIdfScore = new HashMap<>();
        Map<String, Double> tfMap = calculateTF(string); // Calculate TF for the current string
        for (String word : tfMap.keySet()) {
            double tf = tfMap.get(word);
            double idf = calculateIDF(stringList, word); // Calculate IDF for the current word
            double tfIdf = tf * idf;
            tfIdfScore.put(word, tfIdf);
        }
        return tfIdfScore;
    }
    public Map<Integer, Double> search(String query) {
        try {
            // Check if the query is empty or "null"
            if ("null".equals(query) || query.trim().isEmpty()) {
                return Collections.emptyMap();
            }

            // Initialize the fuzzy distance calculator
            LevenshteinDistance levenshtein = new LevenshteinDistance();

            // Clear any existing scores before processing a new query
            tfIdfScores.clear();

            // Generate trigrams for the input query
            List<String> queryTrigrams = generateTrigrams(query);

            // Map to store the final scores for each storyId
            Map<Integer, Double> finalScoresByStoryId = new ConcurrentHashMap<>();

            // Process the trigrams in batches for performance optimization
            int batchSize = 300;
            for (int i = 0; i < queryTrigrams.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, queryTrigrams.size());
                List<String> batchTrigrams = queryTrigrams.subList(i, endIndex);

                // Use parallel stream to process each batch of trigrams
                batchTrigrams.parallelStream().forEach(trigram -> {
                    // Fetch matching terms from the database
                    List<String> terms = storyRepository.getMatchingStrings(trigram);
                    Map<String, Double> queryTfIdfScore = calculateTFIDF(trigram, terms);

                    // Get the matching terms and their scores for each storyId
                    List<Object[]> matchingTerms = storyRepository.getMatchingStringsByTrigram(trigram);
                    matchingTerms.forEach(term -> {
                        // Fetch terms from the database specific to the current storyId
                        List<String> dbTerm = tfidfScoreRepository.term(trigram, (Integer) term[0]);

                        dbTerm.forEach(matchedTerm -> {
                            // Calculate the Levenshtein distance and similarity
                            int distance = levenshtein.apply(matchedTerm.toLowerCase(), trigram.toLowerCase());
                            double similarity = 1.0 - (double) distance / Math.max(matchedTerm.length(), trigram.length());
                            // If similarity is above the threshold, process this term
                            if (similarity >= 0.2) { // Only consider terms with sufficient similarity
                                // Extract the TF-IDF scores for the query
                                List<Double> queryTfIdfScoreList = new ArrayList<>(queryTfIdfScore.values());

                                // Compute the term score by multiplying the query TF-IDF score with the stored score
                                double termScore = queryTfIdfScoreList.stream()
                                        .mapToDouble(trigramTfIdf -> multiplyMaps(trigramTfIdf, (Double) term[1])) // Make sure multiplyMaps works correctly
                                        .sum();

                                // Retrieve the current score for the storyId, or default to 0 if not present
                                double currentScore = finalScoresByStoryId.getOrDefault((Integer) term[0], 0.0);
                                // Update the final score by adding the newly calculated term score
                                finalScoresByStoryId.put((Integer) term[0], currentScore + termScore);
                            }
                        });
                    });
                });
            }
            // Define the maximum value for replacing Infinity (if any scores are infinite)
            double maxScore = Double.MAX_VALUE;
            finalScoresByStoryId.replaceAll((key, value) -> Double.isInfinite(value) ? maxScore : value);

            // Return the final scores for each storyId
            return finalScoresByStoryId;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();  // Return empty map in case of error
        }
    }
    public static double multiplyMaps(Double map1, Double map2) {
        double result = map1 * map2;
        if (Double.isInfinite(result)) {
            result = Double.MAX_VALUE;
        }
        return result;
    }
    private List<String> generateTrigrams(String input) {
        List<String> trigrams = new ArrayList<>();
        for (int i = 0; i < input.length() - 2; i++) {
            trigrams.add(input.substring(i, i + 3));
        }
        return trigrams;
    }

    public PaginatedStoryResultDTO getMatchingStory(String query, String token, int pageIndex, Integer visitorId) {
        PaginatedStoryResultDTO storyListDTO = new PaginatedStoryResultDTO();
        try {
            Map<Integer, Double> searchResult = search(query);
            Integer userId = null;
            if(token != null)
                userId = Integer.parseInt(jwtUtils.extractUserId(token));
            List<Integer> storyIds = new ArrayList<>(searchResult.keySet());
            authorMap = new ConcurrentHashMap<>();
            List<Object[]> authors = tfidfScoreRepository.authorDetails();
            for (Object[] author : authors) {
                int authorId = (Integer) author[0];
                authorMap.put(authorId, author);
            }
            List<Integer> triggerIds;
            if (userId != null) {
                triggerIds = storyRepository.getTriggers(userId).parallelStream()
                        .toList();
                storyIds = storyIds.stream()
                        .parallel()
                        .filter(storyId -> !tfidfScoreRepository.matchingStoryIds(triggerIds).contains(storyId))
                        .toList();
            }else{
                Optional<Visitor> visitor = visitorRepository.findById(visitorId);
                if(visitor.isPresent()) {
                    Visitor visitorBody = visitor.get();
                    triggerIds = visitorRepository.findTriggerIdsByVisitorId(visitorBody.getVisitorId()).parallelStream()
                            .toList();
                    storyIds = storyIds.stream()
                            .parallel()
                            .filter(storyId -> !tfidfScoreRepository.matchingStoryIds(triggerIds).contains(storyId))
                            .toList();
                }
            }
            List<Object[]> storyListDTOByQuery = storyRepository.storiesByIds(storyIds)
                    .parallelStream()
                    .toList();
            storyTypeMap = new ConcurrentHashMap<>();
            List<Object[]> storyTypes = tfidfScoreRepository.findAllStoryTypes();
            for (Object[] storyType : storyTypes) {
                int storyId = (Integer) storyType[0];
                int storyTypeId = (Byte) storyType[1];
                if (!storyTypeMap.containsKey(storyId)) {
                    storyTypeMap.put(storyId, new ArrayList<>());
                }
                List<StoryType> storyTypeList = storyTypeMap.get(storyId);
                storyTypeList.add(StoryType.values()[storyTypeId]);
            }
            List<Object[]> storyTags =  tfidfScoreRepository.storyTags();
            storyTagMap = new ConcurrentHashMap<>();
            for (Object[] storyTag : storyTags) {
                int storyId = (Integer) storyTag[0];
                int storyTagId = (Integer) storyTag[1];
                String storyTagDesc = (String) storyTag[2];
                if (!storyTagMap.containsKey(storyId)) {
                    storyTagMap.put(storyId, new ArrayList<>());
                }
                List<TagDTO> storyTagList = storyTagMap.get(storyId);
                // Check if the tag is already present in the list
                boolean tagExists = storyTagList.stream()
                        .anyMatch(tag -> tag.getTagId() == storyTagId && tag.getTagName().equals(storyTagDesc));
                if (!tagExists) {
                    storyTagList.add(new TagDTO(storyTagId, storyTagDesc));
                }
            }
            storyTriggerMap = new ConcurrentHashMap<>();
            List<Object[]> storyTriggers =  tfidfScoreRepository.storyTriggers();
            for (Object[] storyTrigger : storyTriggers) {
                int storyId = (Integer) storyTrigger[0];
                int storyTriggerId = (Integer) storyTrigger[1];
                String storyTriggerDesc = (String) storyTrigger[2];
                if (!storyTriggerMap.containsKey(storyId)) {
                    storyTriggerMap.put(storyId, new ArrayList<>());
                }
                List<TriggerDTO> storyTriggerList = storyTriggerMap.get(storyId);
                storyTriggerList.add(new TriggerDTO(storyTriggerId, storyTriggerDesc));
            }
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
            });
            // Pagination logic
            int pageSize = 2;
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
            // Ensure endIndex is within bounds
            if (endIndex > totalMatchingStories) {
                endIndex = totalMatchingStories;
            }
            Comparator<StoryListDTO> storyComparator = Comparator.comparingDouble(StoryListDTO::getScore).reversed();
            List<StoryListDTO> sortedMatchingStories = matchingStories.stream()
                    .sorted(storyComparator)
                    .toList();
            List<StoryListDTO> paginatedStoryDTOList = sortedMatchingStories.subList(startIndex, endIndex);
            boolean pagination = endIndex < sortedMatchingStories.size();
            pageIndex = pagination ? pageIndex + 1 : 0;
            storyListDTO = PaginatedStoryResultDTO.builder()
                    .searchResult(paginatedStoryDTOList)
                    .pagination(pagination)
                    .pageIndex(pageIndex)
                    .build();
        } catch (Exception e) {
            searchLogger.debug("Exception {}", e.getMessage());
        }
        return storyListDTO;
    }
    public StoryListDTO convertObjectToStoryList(Object[] objects) {
        List<TagDTO> tags = storyTagMap.get((Integer) objects[0]);
        List<TriggerDTO> triggers = storyTriggerMap.get((Integer) objects[0]);
        List<StoryType> storyTypes = storyTypeMap.get((Integer) objects[0]);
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
        Object[] authorObj = authorMap.get((Integer) objects[1]);
        AuthorDTO authorDTO = new AuthorDTO();
        int countryId = (authorObj[3] != null) ? (Integer) authorObj[3] : 0;
        int stateId = (authorObj[5] != null) ? (Integer) authorObj[5] : 0;
        int cityId = (authorObj[6] != null) ? (Integer) authorObj[6] : 0;
        authorDTO.setAuthorAvatar((String) authorObj[1]);
        authorDTO.setAuthorAge(Integer.valueOf((Short) authorObj[2]));
        Byte genderId = ((Byte) authorObj[4]);
        GenderEnum genderEnum = GenderEnum.values()[genderId];
        authorDTO.setAuthorGenderId(genderEnum);
        authorDTO.setAuthorGenderAbv(getGenderAbv(authorDTO));
        authorDTO.setAuthorCountryName(tfidfScoreRepository.location(countryId) );
        authorDTO.setAuthorStateName(tfidfScoreRepository.location(stateId));
        authorDTO.setAuthorCityName(tfidfScoreRepository.location(cityId));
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
        String genderAbv = null;
        switch (author.getAuthorGenderId()){
            case MALE :
                genderAbv ="M";
                break;
            case FEMALE:
                genderAbv ="F";
                break;
            case TRANSGENDER:
                genderAbv ="TG";
                break;
            case NON_BINARY:
                genderAbv ="NB";
                break;
            default:
                searchLogger.info("Invalid input");
        }
        return genderAbv;
    }
}