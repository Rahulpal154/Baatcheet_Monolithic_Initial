package in.lattice.baatcheet.story.addingstories;
import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.story.entity.Story;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.story.repository.TfidfScoreRepository;
import in.lattice.baatcheet.story.service.impl.StoryServiceImpl;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static in.lattice.baatcheet.story.tfidfsearch.TagTfIdfSearch.calculateTFIDF;
@Service
public class TFIDFProcessor {
    private final StoryRepository storyRepository;
    private final StoryServiceImpl storyService;
    private final AuthorRepository authorRepository;
    private final TfidfScoreRepository tfidfScoreRepository;
    private static final Logger processorLogger = LoggerFactory.getLogger(TFIDFProcessor.class);
    public TFIDFProcessor(StoryRepository storyRepository, StoryServiceImpl storyService, AuthorRepository authorRepository,
                          TfidfScoreRepository tfidfScoreRepository){
        this.storyRepository = storyRepository;
        this.storyService = storyService;
        this.authorRepository = authorRepository;
        this.tfidfScoreRepository = tfidfScoreRepository;
    }
    @Async
    public void processStoryTFIDF() {
        // Retrieve all storyId values from story_master
        List<Integer> allStoryIdsFromStoryMaster = storyRepository.getAllStoryIdsFromStoryMaster();
        // Find missing storyIds
        List<Integer> missingStoryIds = findMissingStoryIds(allStoryIdsFromStoryMaster);
        // Insert missing storyIds into tfidf_scores
        insertMissingStoryIdsIntoTfidfScores(missingStoryIds);
    }
    private List<Integer> findMissingStoryIds(List<Integer> existingStoryIds) {
        List<Integer> missingStoryIds = new ArrayList<>();
        System.out.println("Existing Story IDs: " + existingStoryIds);

        if (!existingStoryIds.isEmpty()) {
            // Get the list of all added story IDs from the tfidf_score table
            List<Integer> allAddedStoryIds = tfidfScoreRepository.allAddedStoryIds();

            // Loop through existingStoryIds and check if each one is present in allAddedStoryIds
            for (Integer storyId : existingStoryIds) {
                // If the storyId is not found in the tfidf_score table, it is missing
                if (!allAddedStoryIds.contains(storyId)) {
                    missingStoryIds.add(storyId);
                }
            }
        }

        // Sort the missing story IDs (optional)
        Collections.sort(missingStoryIds);
        System.out.println("Missing Story IDs: " + missingStoryIds);

        return missingStoryIds;
    }
    private void insertMissingStoryIdsIntoTfidfScores(List<Integer> missingStoryIds) {
        try {
            List<Story> getAllStories = storyRepository.getStories();
            List<Object[]> getAllStoryDetails = storyRepository.getAllStoryDetails();
            List<Integer> bilingualStoryIds = storyRepository.bilingualStoryIds();
            // Filter the list of all stories based on the obtained storyId values
            List<String> bilingualStoryTitles = getAllStoryDetails.stream()
                    .filter(story -> {
                        Integer storyId = (Integer) story[5];
                        return bilingualStoryIds.contains(storyId) && story[4] != null;
                    })
                    .map(story -> (String) story[4])
                    .toList();
            // For stories where the title is not present in both languages, fetch the original language
            List<String> allTitles = getAllStoryDetails.stream()
                    .filter(story -> {
                        Integer storyId = (Integer) story[5];
                        return !bilingualStoryIds.contains(storyId) && story[4] != null;
                    })
                    .map(story -> (String) story[4])
                    .toList();
            // Combine the lists of bilingual story titles and titles in the original language
            List<String> finalStoryTitles = new ArrayList<>(bilingualStoryTitles);
            finalStoryTitles.addAll(allTitles);
            List<String> bilingualStoryDesc = getAllStoryDetails.stream()
                    .filter(story -> {
                        Integer storyId = (Integer) story[5];
                        return bilingualStoryIds.contains(storyId) && story[3] != null;
                    })
                    .map(story -> (String) story[3])
                    .toList();
            // For stories where the title is not present in both languages, fetch the original language
            List<String> allDesc = getAllStoryDetails.stream()
                    .filter(story -> {
                        Integer storyId = (Integer) story[5];
                        return !bilingualStoryIds.contains(storyId) && story[3] != null;
                    })
                    .map(story -> (String) story[3])
                    .toList();
            List<String> allKeywords = getAllStories.stream()
                    .map(Story::getKeywords)
                    .toList();
            List<String> finalStoryDesc = new ArrayList<>(bilingualStoryDesc);
            finalStoryDesc.addAll(allDesc);
            List<String> sectionList = storyRepository.getAllSections();
            List<Author> authorDTO = authorRepository.findAll();
            List<String> authorNameList = authorDTO.stream().map(Author::getAuthorName).toList();
            List<Integer> countryIdList = authorDTO.stream().map(Author::getAuthorCountryId).toList();
            List<String> countryNameList = authorRepository.locationNameList(countryIdList);
            List<Integer> stateIdList = authorDTO.stream().map(Author::getAuthorStateId).toList();
            List<String> stateNameList = authorRepository.locationNameList(stateIdList);
            List<String> cityNameList = authorDTO.stream().map(Author::getAuthorCityName).toList();
            List<Integer> locationIdList = authorDTO.stream().map(Author:: getLocationId).toList();
            List<String> locationNameList = authorRepository.locationNameList(locationIdList);
            for (Integer missingStoryId : missingStoryIds) {
                List<Object[]> stories = storyRepository.stories(missingStoryId);
                for (Object[] story: stories) {
                    Map<String, Double> keywordTFIdfScores = calculateTFIDF((String) story[8], allKeywords);
                    storyService.saveTFIDFScores(keywordTFIdfScores, "keywords", missingStoryId);
                    Map<String, Double> authorNameScore = null;
                    Map<String, Double> countryNameScore = null;
                    Map<String, Double> stateNameScore = null;
                    Map<String, Double> cityNameScore = null;
                    Map<String, Double> locationNameScore = null;
                            Optional<Author> author = authorRepository.findById((Integer) story[1]);
                    if(author.isPresent()){
                        Author authorBody = author.get();
                        authorNameScore = calculateTFIDF(authorBody.getAuthorName(), authorNameList);
                        if(authorBody.getAuthorCountryId() != null)
                            countryNameScore = calculateTFIDF(authorRepository.locationName(authorBody.getAuthorCountryId()), countryNameList);
                        if(authorBody.getAuthorStateId() != null)
                            stateNameScore = calculateTFIDF(authorRepository.locationName(authorBody.getAuthorStateId()), stateNameList);
                        if(authorBody.getAuthorCityId() !=null)
                            cityNameScore = calculateTFIDF(authorRepository.locationName(authorBody.getLocationId()), cityNameList);
                        if(authorBody.getLocationId() != null)
                            locationNameScore = calculateTFIDF(authorRepository.locationName(authorBody.getLocationId()), locationNameList);
                    }
                    storyService.saveTFIDFScores(authorNameScore, "authorName", missingStoryId);
                    if(countryNameScore != null)
                        storyService.saveTFIDFScores(countryNameScore, "country", missingStoryId);
                    if(stateNameScore != null)
                        storyService.saveTFIDFScores(stateNameScore, "state", missingStoryId);
                    if(cityNameScore != null)
                        storyService.saveTFIDFScores(cityNameScore, "city", missingStoryId);
                    if(locationNameScore != null)
                        storyService.saveTFIDFScores(locationNameScore, "location", missingStoryId);
                    List<Object[]> titleAndLanguage = storyRepository.getTitleAndDesc(missingStoryId);
                    String englishTitle = titleAndLanguage.stream()
                            .filter(objArray -> ((Byte) objArray[2]) == 0) // Assuming 0 is for English
                            .findFirst()
                            .map(objArray -> (String) objArray[4])
                            .orElse(null);
                    Map<String, Double> titleScore = calculateTFIDF(englishTitle, allTitles);
                    String hindiTitle = titleAndLanguage.stream()
                            .filter(objArray -> ((Byte) objArray[2]) == 1) // Assuming 0 is for English
                            .findFirst()
                            .map(objArray -> (String) objArray[4])
                            .orElse(null);
                    storyService.saveTFIDFScores(titleScore, "title", missingStoryId);
                    Map<String, Double> hindiTitleScore = calculateTFIDF(hindiTitle, allTitles);
                    String englishDesc = titleAndLanguage.stream()
                            .filter(objArray -> ((Byte) objArray[2]) == 0) // Assuming 0 is for English
                            .findFirst()
                            .map(objArray -> (String) objArray[3])
                            .orElse(null);
                    storyService.saveTFIDFScores(hindiTitleScore, "title", missingStoryId);
                    Map<String, Double> descScore = calculateTFIDF(englishDesc, allDesc);
                    String hindiDesc = titleAndLanguage.stream()
                            .filter(objArray -> ((Byte) objArray[2]) == 1) // Assuming 0 is for English
                            .findFirst()
                            .map(objArray -> (String) objArray[3])
                            .orElse(null);
                    storyService.saveTFIDFScores(descScore, "description", missingStoryId);
                    Map<String, Double> hindiDescScore = calculateTFIDF(hindiDesc, allDesc);
                    List<Integer> detailIds = titleAndLanguage.stream()
                            .filter(obj -> ((Byte) obj[2]) == 0)
                            .map(id -> (Integer)id[0])
                            .toList();
                    storyService.saveTFIDFScores(hindiDescScore, "description", missingStoryId);
                    List<Integer> hindiDetailIds = titleAndLanguage.stream()
                            .filter(obj -> ((Byte) obj[2]) == 1)
                            .map(id -> (Integer)id[0])
                            .toList();
                    for (Integer detailId : detailIds){
                        List<Object[]> sectionListByDetailId = storyRepository.getSectionBasedOnDetailId(detailId);
                        for(Object[] section :sectionListByDetailId){
                            Map<String, Double> sectionScore = calculateTFIDF((String) section[1], sectionList);
                            storyService.saveTFIDFScores(sectionScore, "section", missingStoryId);
                        }
                    }
                    for (Integer hindiDetailId : hindiDetailIds){
                        List<Object[]> sectionListByDetailId = storyRepository.getSectionBasedOnDetailId(hindiDetailId);
                        for(Object[] section :sectionListByDetailId){
                            Map<String, Double> sectionScore = calculateTFIDF((String) section[1], sectionList);
                            storyService.saveTFIDFScores(sectionScore, "section", missingStoryId);
                        }
                    }
                }
            }
        }catch (Exception e){
            processorLogger.debug("Exception {}", e.getMessage());
        }
    }
}
