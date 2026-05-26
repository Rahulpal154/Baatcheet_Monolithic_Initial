package in.lattice.baatcheet.story.service.impl;

import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.author.service.impl.AuthorServiceImpl;
import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.misc.dto.TagsDTO;
import in.lattice.baatcheet.misc.entity.Tags;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.misc.service.impl.TagsServiceImpl;
import in.lattice.baatcheet.story.addingstories.TFIDFProcessor;
import in.lattice.baatcheet.story.dto.*;
import in.lattice.baatcheet.story.dto.admin.AdminSectionDTO;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDTO;
import in.lattice.baatcheet.story.dto.admin.AdminStoryDetailsDTO;
import in.lattice.baatcheet.story.dto.user.UserSectionDTO;
import in.lattice.baatcheet.story.dto.user.UserStoryDTO;
import in.lattice.baatcheet.story.dto.user.UserStoryDetailsDTO;
import in.lattice.baatcheet.story.entity.*;
import in.lattice.baatcheet.story.enums.*;
import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.story.repository.*;
import in.lattice.baatcheet.story.service.StoryService;
import in.lattice.baatcheet.story.util.Utility;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

import static in.lattice.baatcheet.author.service.impl.AuthorServiceImpl.getGenderAbv;
import static in.lattice.baatcheet.constants.ErrorMessage.*;

@Service
public class StoryServiceImpl implements StoryService {
    private final TagsServiceImpl tagsService;
    private final AuthorRepository authorRepository;
    private final StoryRepository storyRepository;
    private final UserReactionRepository userReactionRepository;
    private final StoryDetailsRepository storyDetailsRepository;
    private final SectionRepository sectionRepository;
    private final StoryTagRepository storyTagRepository;
    private final StoryTriggerRepository storyTriggerRepository;
    private final StoryTypeRepository storyTypeRepository;
    private final Utility utility;
    private final JwtUtil jwtUtils;
    private final LocationRepository locationRepository;
    private final CookieManager cookieManager;
    private final AuthorServiceImpl authorService;
    private final VisitorRepository visitorRepository;
    private final TfidfScoreRepository tfidfScoreRepository;
    private final TFIDFProcessor tfidfProcessor;
    private static final Logger storyLogger = LoggerFactory.getLogger(StoryServiceImpl.class);
    public StoryServiceImpl(AuthorServiceImpl authorService, CookieManager cookieManager, LocationRepository locationRepository
    , JwtUtil jwtUtils, Utility utility, StoryTypeRepository storyTypeRepository
    , StoryTriggerRepository storyTriggerRepository, StoryTagRepository storyTagRepository, SectionRepository sectionRepository
    , StoryDetailsRepository storyDetailsRepository, UserReactionRepository userReactionRepository
    , StoryRepository storyRepository, AuthorRepository authorRepository, TagsServiceImpl tagsService, VisitorRepository visitorRepository,
                            TfidfScoreRepository tfidfScoreRepository, @Lazy TFIDFProcessor tfidfProcessor){
        this.authorService = authorService;
        this.cookieManager = cookieManager;
        this.locationRepository = locationRepository;
        this.jwtUtils = jwtUtils;
        this.utility = utility;
        this.storyTypeRepository = storyTypeRepository;
        this.storyTriggerRepository = storyTriggerRepository;
        this.storyTagRepository = storyTagRepository;
        this.sectionRepository = sectionRepository;
        this.userReactionRepository = userReactionRepository;
        this.storyDetailsRepository = storyDetailsRepository;
        this.storyRepository = storyRepository;
        this.authorRepository = authorRepository;
        this.tagsService = tagsService;
        this.visitorRepository=visitorRepository;
        this.tfidfScoreRepository = tfidfScoreRepository;
        this.tfidfProcessor = tfidfProcessor;
    }
    @Override
    public List<StoryListDTO> getStoryList(String token) {
        try {
            List<Story> list = storyRepository.findAll();
            List<StoryListDTO> storyListDTOs = new ArrayList<>();
            if (!list.isEmpty()) {
                for (Story story : list) {
                    StoryListDTO storyListDto = new StoryListDTO();
                    storyListDto.setStoryId(story.getStoryId());
                    storyListDto.setStoryTitle(story.getStoryTitle());
                    storyListDto.setStoryStatus(story.getStatus());
                    Author author = authorRepository.findById(story.getAuthorId()).orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR + story.getAuthorId()));
                    if (author != null) {
                        storyListDto.setAuthorId(story.getAuthorId());
                        storyListDto.setAuthorName(author.getAuthorName());
                        storyListDto.setAuthorAge((int) author.getAuthorAge());
                        storyListDto.setAuthorCityName(author.getAuthorCityName());
                        storyListDto.setAuthorGenderAbv(getGenderAbv(author));
                    }
                    storyListDto.setLanguages(getLanguages(story));
                    List<TagDTO> tagDTOs = utility.getTagList(story.getTags().stream().map(StoryTag::getTagId).toList(), token, RegionalLanguage.ENGLISH.ordinal());
                    storyListDto.setTags(tagDTOs);
                    storyListDto.setFirstPublishedOn(story.getFirstPublishedOn());
                    storyListDto.setLastEditedOn(story.getUpdatedOn());
                    storyListDto.setReadTime(story.getReadTime());
                    storyListDto.setFeaturedSequence(story.getFeaturedSequence());
                    storyListDTOs.add(storyListDto);
                }
                return storyListDTOs;
            }
            return storyListDTOs;
        }catch (Exception e){
            storyLogger.error("Error while getting story list", e);
            return new ArrayList<>();
        }
    }

    private static List<String> getLanguages(Story story) {
        List<String> languages = new ArrayList<>();
        if (story.getStoryDetails()!=null){
            for (StoryDetails storyDetails : story.getStoryDetails()){
                // check if this language matches with story's original language
                if(story.getOriginalLanguage().equals(storyDetails.getLanguage())) {
                    languages.add(storyDetails.getLanguage() + " (O)");
                } else {
                    languages.add(storyDetails.getLanguage() + " (T)");
                }
            }
        }
        return languages;
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public StoryMetaDTO createStoryMeta(StoryMetaDTO storyMetaDTO, String token) throws ResourceNotFoundException{
        StoryMetaDTO storyMetaDto =null;
        try {

            //get author
            Author author = utility.getAuthorDTO(storyMetaDTO.getAuthorId());

            if (storyMetaDTO.getTags().isEmpty()){
                throw new ResourceNotFoundException("Add at least one tag");
            }

            //to add new tags
            for (TagDTO tag : storyMetaDTO.getTags()) {
                if (tag.getTagId() == 0) {
                    TagsDTO tagsDTO = new TagsDTO();
                    tagsDTO.setTagName(tag.getTagName());
                    Tags createdTag = tagsService.addTags(tagsDTO);
                    if (createdTag != null) {
                        tag.setTagId(createdTag.getTagId());
                    }
                }
            }

            //To check if tags or triggers already exists or not
            utility.getTagList(storyMetaDTO.getTags().stream().map(TagDTO :: getTagId).toList(), token, RegionalLanguage.ENGLISH.ordinal());
            utility.getTriggerList(storyMetaDTO.getTriggers().stream().map(TriggerDTO::getTriggerId).toList(), token, RegionalLanguage.ENGLISH.ordinal());

            Story story = new Story();
            story.setStoryTitle(storyMetaDTO.getStoryTitle());

            if (storyMetaDTO.getOriginalLanguage()>=2 || storyMetaDTO.getOriginalLanguage()<0){
                throw new InvalidInputException("Invalid input for Original Language");
            }

            story.setOriginalLanguage(RegionalLanguage.values()[storyMetaDTO.getOriginalLanguage()]);
            story.setSpeechBubbleColor(storyMetaDTO.getSpeechBubbleColor());
            story.setStoryBackgroundCardUri(storyMetaDTO.getStoryBackgroundCardUri());
            story.setAuthorId(author.getAuthorId());
            story.setAuthorName(author.getAuthorName());
            story.setIsPublished(false);
            story.setUpdatedOn(LocalDateTime.now());
            story.setStatus(StoryStatus.DRAFT);
            story.setSaved(false);
            Story savedStory = storyRepository.save(story);


            List<StoryTypeMap> storyTypeMaps = new ArrayList<>();
            if (storyMetaDTO.getStoryType()!=null) {
                for (int storyType : storyMetaDTO.getStoryType()) {
                    StoryTypeMap storyTypeMap = StoryTypeMap.builder().storyType(StoryType.values()[storyType]).story(savedStory).build();
                    storyTypeMaps.add(this.storyTypeRepository.save(storyTypeMap));
                }
            }
            story.setStoryType(storyTypeMaps);

            story.setTags(getStoryTagFromTagDTO(storyMetaDTO.getTags(),savedStory));
            story.setTriggers(getStoryTriggerFromTriggerDTO(storyMetaDTO.getTriggers(),savedStory));
            story.setKeywords(storyMetaDTO.getKeywords());
            storyMetaDto = getStoryMetaDTO(savedStory, token);

        }catch (ResourceNotFoundException e){
            throw new ResourceNotFoundException(e.getMessage());
        }
        return storyMetaDto;

    }

    private List<StoryTag> getStoryTagFromTagDTO(List<TagDTO> tags,Story story) {
        List<StoryTag> storyTags = new ArrayList<>();
        for (TagDTO tagDTO : tags){
            StoryTag storyTag = StoryTag.builder().tagId(tagDTO.getTagId()).story(story).build();
            storyTags.add(this.storyTagRepository.save(storyTag));
        }
        return storyTags;
    }



    private List<StoryTrigger> getStoryTriggerFromTriggerDTO(List<TriggerDTO> triggers,Story story) {
        List<StoryTrigger> storyTriggers = new ArrayList<>();
        for (TriggerDTO triggerDTO : triggers){
            StoryTrigger storyTrigger = StoryTrigger.builder().triggerId(triggerDTO.getTriggerId()).story(story).build();
            storyTriggers.add(this.storyTriggerRepository.save(storyTrigger));
        }
        return storyTriggers;
    }

    @Override
    public StoryMetaDTO getStoryMetaById(int storyId, String token) {
        Story story = storyRepository.findById(storyId).orElseThrow(()->new ResourceNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION+storyId));
        return getStoryMetaDTO(story, token);
    }

    @Override
    public AdminStoryDTO getStoryDetailsForAdmin(int storyId, String token, Integer visitorId) {
        Story story = storyRepository.findById(storyId).orElseThrow(()->new ResourceNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION+storyId));

        int preferredLanguage = RegionalLanguage.ENGLISH.ordinal();
        if(visitorId!=null){
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            preferredLanguage = visitor.getLanguageEnum().ordinal();
        }

        AdminStoryDTO adminStoryDTO = new AdminStoryDTO();
        adminStoryDTO.setStoryId(story.getStoryId());
        //author info
        Author author = utility.getAuthorDTO(story.getAuthorId());
        adminStoryDTO.setAuthorId(story.getAuthorId());
        adminStoryDTO.setAuthorName(author.getAuthorName());
        adminStoryDTO.setAuthorAge(author.getAuthorAge());
        adminStoryDTO.setAuthorAvatar(author.getAuthorAvatar());
        adminStoryDTO.setAuthorGenderName(author.getAuthorGenderName());
        adminStoryDTO.setAuthorCityName(author.getAuthorCityName());
        String locationName = locationRepository.getLocationName(author.getAuthorCountryId());
        adminStoryDTO.setAuthorCountryName(locationName);
        locationName = locationRepository.getLocationName(author.getAuthorStateId());
        adminStoryDTO.setAuthorStateName(locationName);

        adminStoryDTO.setStoryTitle(story.getStoryTitle());
        adminStoryDTO.setOriginalLanguage(story.getOriginalLanguage().ordinal());
        adminStoryDTO.setStoryType(story.getStoryType().stream().map(storyTypeMap -> storyTypeMap.getStoryType().ordinal()).toList());
        adminStoryDTO.setDisplayStoryType(story.getStoryType().size() > 1 ? String.valueOf(StoryType.MIXED_MEDIA) : String.valueOf(story.getStoryType().get(0).getStoryType()));
        adminStoryDTO.setFirstPublishedOn(story.getFirstPublishedOn());
        adminStoryDTO.setLastEditedOn(story.getUpdatedOn());
        adminStoryDTO.setCreatedOn(story.getCreatedOn());
        adminStoryDTO.setReadTime(story.getReadTime());
        adminStoryDTO.setStoryStatus(story.getStatus().ordinal());
        adminStoryDTO.setSpeechBubbleColor(story.getSpeechBubbleColor());
        adminStoryDTO.setStoryBackgroundCardUri(story.getStoryBackgroundCardUri());
        adminStoryDTO.setTags(utility.getTagList((story.getTags().stream().map(StoryTag::getTagId).toList()), token, preferredLanguage));
        adminStoryDTO.setTriggers(utility.getTriggerList(story.getTriggers().stream().map(StoryTrigger::getTriggerId).toList(), token, preferredLanguage));
        adminStoryDTO.setKeywords(story.getKeywords());

        //story details
        List<AdminStoryDetailsDTO> adminStoryDetailsDTOS = new ArrayList<>();
        List<StoryDetails> storyDetailsList =  story.getStoryDetails();
        setStoryDetails(storyDetailsList, adminStoryDetailsDTOS);
        adminStoryDTO.setBookmarked(storyRepository.findBookmarkedCountByStoryId(storyId));

        adminStoryDTO.setStoryDetails(adminStoryDetailsDTOS);
        return adminStoryDTO;

    }
    private void setStoryDetails(List<StoryDetails> storyDetailsList, List<AdminStoryDetailsDTO> adminStoryDetailsDTOS){
        if (!storyDetailsList.isEmpty()) {

            for (StoryDetails storyDetails : storyDetailsList) {

                AdminStoryDetailsDTO adminStoryDetailsDTO = new AdminStoryDetailsDTO();
                adminStoryDetailsDTO.setStoryDetailsId(storyDetails.getStoryDetailsId());
                adminStoryDetailsDTO.setLanguage(storyDetails.getLanguage().ordinal());
                adminStoryDetailsDTO.setRegionalTitle(storyDetails.getRegionalTitle());
                adminStoryDetailsDTO.setRegionalDesc(storyDetails.getRegionalDesc());
                adminStoryDetailsDTO.setAudioLink(storyDetails.getAudioLink());

                //for sections
                List<AdminSectionDTO> adminSectionDTOList = new ArrayList<>();
                List<Section> sections = storyDetails.getSections();
                //if story details does not have any sections
                if (!sections.isEmpty()) {
                    for (Section section : sections) {
                        AdminSectionDTO adminSectionDTO = new AdminSectionDTO();
                        adminSectionDTO.setSectionId(section.getSectionId());
                        adminSectionDTO.setSectionType(section.getSectionType().ordinal());
                        adminSectionDTO.setSectionContent(section.getSectionContent());
                        adminSectionDTO.setSectionOrderNo(section.getSectionOrderNo());

                        //section reaction count
                        List<UserReaction> reaction = section.getUserReactions();
                        EnumMap<ReactionType, Long> userReactionCount = new EnumMap<>(ReactionType.class);
                        //if a section don't have any reactions
                        if (!reaction.isEmpty()) {
                            userReactionCount.put(ReactionType.HOPEFUL, reaction.stream().filter(r -> r.getReactionType().equals(ReactionType.HOPEFUL)).count());
                            userReactionCount.put(ReactionType.INSPIRING, reaction.stream().filter(r -> r.getReactionType().equals(ReactionType.INSPIRING)).count());
                            userReactionCount.put(ReactionType.HELPFUL, reaction.stream().filter(r -> r.getReactionType().equals(ReactionType.HELPFUL)).count());
                            userReactionCount.put(ReactionType.RELATABLE, reaction.stream().filter(r -> r.getReactionType().equals(ReactionType.RELATABLE)).count());
                            userReactionCount.put(ReactionType.EMOTIONAL, reaction.stream().filter(r -> r.getReactionType().equals(ReactionType.EMOTIONAL)).count());
                        }

                        adminSectionDTO.setSectionReactionCount(userReactionCount);

                        adminSectionDTOList.add(adminSectionDTO);
                    }
                }
                adminStoryDetailsDTO.setSections(adminSectionDTOList);
                adminStoryDetailsDTOS.add(adminStoryDetailsDTO);
            }
        }
    }

    @Override
    @Lazy
    public ResponseEntity<StoryDetails> addStoryDetails(StoryDetailUpload storyDetailUpload,int storyId) {
        Story story = storyRepository.findById(storyId).orElseThrow(()->new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
        story.setUpdatedOn(LocalDateTime.now());
        StoryDetails storyDetailsExist = storyDetailsRepository.findById(storyDetailUpload.getStoryDetailsId()).orElse(null);

        if (storyDetailsExist!=null){
            throw new ResourceNotFoundException("Story Details with id :"+storyDetailUpload.getStoryDetailsId()+" already exists");
        }
        //if story details does not exist create new one

        //if storyDetails does not exist
        StoryDetails storyDetails = new StoryDetails();
        storyDetails.setLanguage(storyDetailUpload.getLanguage());
        storyDetails.setRegionalTitle(storyDetailUpload.getRegionalTitle());
        storyDetails.setRegionalDesc(storyDetailUpload.getRegionalDesc());
        storyDetails.setAudioLink(storyDetailUpload.getAudioLink());
        storyDetails.setStory(story);

        StoryDetails storyDetailsSaved = storyDetailsRepository.save(storyDetails);
        List<SectionUpload> sections = storyDetailUpload.getSections();
        List<Section> savedSections = new ArrayList<>();

        //if sections is not empty..then add sections
        if (sections!=null && !sections.isEmpty()) {
            for (SectionUpload sectionUpload : sections) {
                // if section id =0 and isDeleted=0..add new section
                if (sectionUpload.getSectionId()==0 && sectionUpload.getIsDeleted()==0) {

                    Section section = Section.builder().sectionType(sectionUpload.getSectionType())
                            .sectionContent(sectionUpload.getSectionContent())
                            .sectionOrderNo(sectionUpload.getSectionOrderNo())
                            .storyDetails(storyDetailsSaved).build();

                    savedSections.add(sectionRepository.save(section));
                }
            }
        }
        //saving sections in story details
        storyDetailsSaved.setSections(savedSections.stream().sorted(Comparator.comparingInt(Section::getSectionOrderNo)).toList());
        tfidfProcessor.processStoryTFIDF();
        return ResponseEntity.status(HttpStatus.CREATED).body(storyDetailsSaved);

    }

    @Override
    @Transactional
    public ResponseEntity<StoryDetails> updateStoryDetails(StoryDetailUpload storyDetailUpload, int storyId, int storyDetailsId) {
        Story story = storyExistance(storyId);
        StoryDetails storyDetailsExist = storyDetailExistence(storyDetailsId);

        boolean checkIfStoryDetailsBelongs = false;
        for (StoryDetails storyDetails: story.getStoryDetails()){
            if (storyDetails.getStoryDetailsId()==storyDetailsId){
                checkIfStoryDetailsBelongs = true;
            }
        }
        if (!checkIfStoryDetailsBelongs){
            throw new ResourceNotFoundException("Story Details with id :"+storyDetailsId+"does not belong to story with id :"+storyId);
        }
        //if story details already exist ..update details
        storyDetailsExist.setLanguage(storyDetailUpload.getLanguage());
        storyDetailsExist.setRegionalTitle(storyDetailUpload.getRegionalTitle());
        storyDetailsExist.setRegionalDesc(storyDetailUpload.getRegionalDesc());
        storyDetailsExist.setAudioLink(storyDetailUpload.getAudioLink());
        List<Section> sectionList = new ArrayList<>();
        if (storyDetailUpload.getSections()!=null) {
            for (SectionUpload sectionUpload : storyDetailUpload.getSections()) {

                // if section id =0 and isDeleted=0..add new section
                if (sectionUpload.getSectionId() == 0 && sectionUpload.getIsDeleted() == 0) {

                    //add section
                    Section section = new Section();
                    section.setSectionType(sectionUpload.getSectionType());
                    section.setSectionContent(sectionUpload.getSectionContent());
                    section.setSectionOrderNo(sectionUpload.getSectionOrderNo());
                    section.setStoryDetails(storyDetailsExist);
                    sectionList.add(sectionRepository.save(section));
                }
                // if section id is not 0 and isDeleted=0..update the section
                else if (sectionUpload.getSectionId() != 0 && sectionUpload.getIsDeleted() == 0) {
                    //update
                    Section section = sectionRepository.findById(sectionUpload.getSectionId()).orElseThrow(() -> new ResourceNotFoundException(SECTION_DOES_NOT_EXIST_EXCEPTION));
                    section.setSectionType(sectionUpload.getSectionType());
                    section.setSectionContent(sectionUpload.getSectionContent());
                    section.setSectionOrderNo(sectionUpload.getSectionOrderNo());
                    section.setStoryDetails(storyDetailsExist);
                    sectionList.add(sectionRepository.save(section));
                }
                // if section id is not 0 and isDeleted=1..remove the section
                else if (sectionUpload.getSectionId() != 0 && sectionUpload.getIsDeleted() == 1) {

                    // remove section
                    sectionRepository.delete(Section.builder().sectionId(sectionUpload.getSectionId()).build());
                }
            }
        }
        storyDetailsExist.setSections(sectionList);
        StoryDetails savedStoryDetails = storyDetailsRepository.save(storyDetailsExist);
        story.setUpdatedOn(LocalDateTime.now());
        //update story title if title story details of original language gets updated
        updateStoryDetailTitle(story, storyDetailsExist, storyDetailUpload);
        //sort section list on the basis of order no.
        List<Section> savedSections = savedStoryDetails.getSections();
        savedStoryDetails.setSections(savedSections.stream().sorted(Comparator.comparingInt(Section::getSectionOrderNo)).toList());

        return ResponseEntity.status(HttpStatus.OK).body(savedStoryDetails);
    }
    private Story storyExistance(int storyId){
        return storyRepository.findById(storyId).orElseThrow(()->new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
    }
    private StoryDetails storyDetailExistence(int storyDetailsId){
        return storyDetailsRepository.findById(storyDetailsId)
                .orElseThrow(()->new ResourceNotFoundException("Story Details with id : " +storyDetailsId+" Not Found"));
    }
    private void updateStoryDetailTitle(Story story, StoryDetails storyDetailsExist, StoryDetailUpload storyDetailUpload){
        if (story.getOriginalLanguage().ordinal()==storyDetailsExist.getLanguage().ordinal()){
            story.setStoryTitle(storyDetailUpload.getRegionalTitle());
            storyRepository.save(story);
        }
    }
    @Override
    @Transactional
    public UserReactionDTO addUserReaction(int sectionId, int reactionType, HttpServletRequest request, String token) {
        Section section = sectionRepository.findById(sectionId).orElseThrow(()->new ResourceNotFoundException(SECTION_DOES_NOT_EXIST_EXCEPTION));
        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, VISITOR_CANNOT_ACCESS_THIS_FEATURE);
        }
        //can not react to subtitle
        if (section.getSectionType().equals(SectionType.SUBTITLE)){
            throw new InvalidInputException("User Cannot react to Subtitle/Heading");
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));
        UserReaction existingReaction = userReactionRepository.findUserReactionByUserIdAndSectionId(userId,sectionId);
        if (existingReaction!=null){
            throw new InvalidInputException("User already reacted with "+existingReaction.getReactionType());
        }
        ReactionType reaction = ReactionType.values()[reactionType];
        UserReaction userReaction1 = UserReaction.builder().userId(userId).reactionType(reaction).section(section).build();
        UserReaction saved = userReactionRepository.save(userReaction1);

        //add reaction to other language
        for (StoryDetails storyDetails : section.getStoryDetails().getStory().getStoryDetails()){
            if(!storyDetails.getLanguage().equals(section.getStoryDetails().getLanguage())){
                for (Section otherLanguageSection : storyDetails.getSections()){
                    if (otherLanguageSection.getSectionOrderNo()==section.getSectionOrderNo()){
                        UserReaction userReaction2 = UserReaction.builder().userId(userId).reactionType(reaction).section(otherLanguageSection).build();
                        userReactionRepository.save(userReaction2);
                    }
                }
            }
        }
        return UserReactionDTO.builder().reactionId(saved.getReactionId()).reactionType(saved.getReactionType())
                .userId(saved.getUserId()).sectionId(sectionId).build();
    }

    @Override
    @Transactional
    public StoryDetails deleteStoryDetails(int storyDetailsId) {
        StoryDetails storyDetails = storyDetailsRepository.findById(storyDetailsId).orElseThrow(()->new ResourceNotFoundException("Story Details does not exist"));

        //remove sections
        for (Section section : storyDetails.getSections()){

            //remove user reactions
            for (UserReaction userReaction : section.getUserReactions()){
                userReactionRepository.deleteById(userReaction.getUserId());
            }

            sectionRepository.deleteById(section.getSectionId());
        }
        storyDetails.setSections(null);
        storyDetailsRepository.delete(storyDetails);
        return storyDetails;
    }

    @Override
    @Transactional
    public ResponseEntity<Map<String, String>> deleteUserReaction(int sectionId, String token, HttpServletRequest request) {

        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitors cannot access this feature.");
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));

        //check user
        UserEntity user = utility.getUserDTO(userId);
        Section section = sectionRepository.findById(sectionId).orElseThrow(()->new InvalidInputException("Section id is invalid"));
        if (userReactionRepository.findUserReactionByUserIdAndSectionId(userId,sectionId)==null){
            throw new ResourceNotFoundException("No Reaction found of user id :"+userId+" on section id:"+sectionId);
        }

        for (StoryDetails storyDetails : section.getStoryDetails().getStory().getStoryDetails()){
            if(!storyDetails.getLanguage().equals(section.getStoryDetails().getLanguage())){
                for (Section otherLanguageSection : storyDetails.getSections()){
                    if (otherLanguageSection.getSectionOrderNo()==section.getSectionOrderNo()){
                        userReactionRepository.deleteByUserIdAndSection(user.getUserId(),otherLanguageSection);
                        break;
                    }
                }
            }
        }

        userReactionRepository.deleteByUserIdAndSection(user.getUserId(),section);
        Map<String, String> response = new HashMap<>();
        response.put("message", "reaction of user id :"+userId+" is removed ");
        return ResponseEntity.ok().body(response);
    }

    @Override
    public UserReactionDTO updateUserReaction(int sectionId, int reactionType, HttpServletRequest request, String token) {

        String userType = cookieManager.getUserTypeFromCookie(request);
        if (VisitorEnum.VISITOR.toString().equals(userType)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitors cannot access this feature.");
        }
        int userId = Integer.parseInt(jwtUtils.extractUserId(token));

        UserReaction userReaction = userReactionRepository.findUserReactionByUserIdAndSectionId(userId,sectionId);
        if (userReaction==null){
            throw new ResourceNotFoundException("User reaction not found");
        }
        userReaction.setReactionType(ReactionType.values()[reactionType]);
        UserReaction updated = userReactionRepository.save(userReaction);
        return UserReactionDTO.builder().reactionId(updated.getReactionId()).userId(userId)
                .sectionId(updated.getSection().getSectionId()).reactionType(updated.getReactionType())
                .build();
    }

    @Override
    @Transactional
    public StoryMetaDTO deleteStoryMeta(int storyId, String token) {
        Story story = getStoryOrThrow(storyId);

        deleteAssociatedEntities(story);
        deleteStoryAndReferences(storyId);

        return getStoryMetaDTO(story, token);
    }

    private Story getStoryOrThrow(int storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
    }

    private void deleteAssociatedEntities(Story story) {
        deleteStoryTypes(story);
        deleteStoryTags(story);
        deleteStoryTriggers(story);
        deleteStoryDetails(story);
    }

    private void deleteStoryTypes(Story story) {
        if (story.getStoryType() != null) {
            story.getStoryType().forEach(storyTypeRepository::delete);
        }
    }

    private void deleteStoryTags(Story story) {
        if (story.getTags() != null) {
            story.getTags().forEach(storyTagRepository::delete);
        }
    }

    private void deleteStoryTriggers(Story story) {
        if (story.getTriggers() != null) {
            story.getTriggers().forEach(storyTriggerRepository::delete);
        }
    }

    private void deleteStoryDetails(Story story) {
        if (story.getStoryDetails() != null) {
            for (StoryDetails storyDetails : story.getStoryDetails()) {
                deleteSections(storyDetails);
                storyDetailsRepository.deleteById(storyDetails.getStoryDetailsId());
            }
        }
    }

    private void deleteSections(StoryDetails storyDetails) {
        if (storyDetails.getSections() != null) {
            for (Section section : storyDetails.getSections()) {
                deleteUserReactions(section);
                sectionRepository.deleteById(section.getSectionId());
            }
        }
    }

    private void deleteUserReactions(Section section) {
        if (section.getUserReactions() != null) {
            for (UserReaction userReaction : section.getUserReactions()) {
                userReactionRepository.deleteById(userReaction.getUserId());
            }
        }
    }

    private void deleteStoryAndReferences(int storyId) {
        storyRepository.deleteById(storyId);
        storyRepository.removeStoryFromSavedStories(storyId);
        storyRepository.removeStoryFromRecentlyViewed(storyId);
    }


    @Override
    public List<StoryMetaDTO> getStoryMetaList(String token) {
        List<Story> stories = storyRepository.findAll();
        List<StoryMetaDTO> list = new ArrayList<>();
        stories.forEach(story -> list.add(getStoryMetaDTO(story, token)));
        return list;
    }


    @Override
    public UserStoryDTO getStoryDetailsForUser(int storyId, String token, Integer visitorId) {
        if(token != null) {
            Story story = getStoryOrThrow(storyId);
            utility.getUserDTO(Integer.parseInt(jwtUtils.extractUserId(token)));
            Author author = utility.getAuthorDTO(story.getAuthorId());
            Byte userLanguage = storyRepository.getUserLanguage(Integer.parseInt(jwtUtils.extractUserId(token)));
            UserStoryDTO userStoryDTO = buildUserStoryDTO(story, author, userLanguage, token);
            List<UserStoryDetailsDTO> userStoryDetailsDTOS = buildUserStoryDetailsDTOList(story, Integer.parseInt(jwtUtils.extractUserId(token)));
            int bookmarkedCount = storyRepository.findByUserIdAndStoryId(Integer.parseInt(jwtUtils.extractUserId(token)), storyId);
            userStoryDTO.setBookmarked(bookmarkedCount > 0);
            userStoryDTO.setStoryDetails(userStoryDetailsDTOS);
            return userStoryDTO;
        }else{
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
            Story story = getStoryOrThrow(storyId);
            Author author = utility.getAuthorDTO(story.getAuthorId());
            Byte userLanguage = (byte) visitor.getLanguageEnum().ordinal();
            UserStoryDTO userStoryDTO = buildUserStoryDTO(story, author, userLanguage, null);
            List<UserStoryDetailsDTO> userStoryDetailsDTOS = buildUserStoryDetailsDTOList(story, null);
            userStoryDTO.setBookmarked(false);
            userStoryDTO.setStoryDetails(userStoryDetailsDTOS);
            return userStoryDTO;
        }
    }

    private UserStoryDTO buildUserStoryDTO(Story story, Author author, Byte userLanguage, String token) {
        UserStoryDTO userStoryDTO = new UserStoryDTO();
        userStoryDTO.setStoryId(story.getStoryId());
        userStoryDTO.setStoryTitle(story.getStoryTitle());

        setAuthorInfo(userStoryDTO, author, userLanguage);
        setStoryBasicInfo(userStoryDTO, story);
        userStoryDTO.setTags(utility.getTagList(story.getTags().stream().map(StoryTag::getTagId).toList(), token, userLanguage));
        userStoryDTO.setTriggers(utility.getTriggerList(story.getTriggers().stream().map(StoryTrigger::getTriggerId).toList(), token, RegionalLanguage.ENGLISH.ordinal()));
        userStoryDTO.setKeywords(story.getKeywords());

        return userStoryDTO;
    }

    private void setAuthorInfo(UserStoryDTO userStoryDTO, Author author, Byte userLanguage) {
        userStoryDTO.setAuthorId(author.getAuthorId());
        if(userLanguage == null){
            userLanguage = 0;
        }
        userStoryDTO.setAuthorName(getAuthorName(author, userLanguage));
        userStoryDTO.setAuthorAge(author.getAuthorAge());
        userStoryDTO.setAuthorAvatar(author.getAuthorAvatar());
        userStoryDTO.setAuthorLocationAbv(authorService.getLocationAbv(author));
        userStoryDTO.setAuthorGenderAbv(getGenderAbv(author));
    }

    private String getAuthorName(Author author, Byte userLanguage) {
        if (userLanguage == 0) {
            return author.getAuthorName();
        } else {
            return author.getAuthorNameHi() != null ? author.getAuthorNameHi() : author.getAuthorName();
        }
    }

    private void setStoryBasicInfo(UserStoryDTO userStoryDTO, Story story) {
        userStoryDTO.setStoryType(story.getStoryType().stream().map(storyTypeMap -> storyTypeMap.getStoryType().ordinal()).toList());
        userStoryDTO.setDisplayStoryType(story.getStoryType().size() > 1 ? String.valueOf(StoryType.MIXED_MEDIA) : String.valueOf(story.getStoryType().get(0).getStoryType()));
        userStoryDTO.setOriginalLanguage(story.getOriginalLanguage().ordinal());
        userStoryDTO.setFirstPublishedOn(story.getFirstPublishedOn());
        userStoryDTO.setLastEditedOn(story.getUpdatedOn());
        userStoryDTO.setCreatedOn(story.getCreatedOn());
        userStoryDTO.setReadTime(story.getReadTime());
        userStoryDTO.setStoryStatus(story.getStatus().ordinal());
        userStoryDTO.setSpeechBubbleColor(story.getSpeechBubbleColor());
        userStoryDTO.setStoryBackgroundCardUri(story.getStoryBackgroundCardUri());
    }

    private List<UserStoryDetailsDTO> buildUserStoryDetailsDTOList(Story story, Integer userId) {
        List<UserStoryDetailsDTO> userStoryDetailsDTOS = new ArrayList<>();

        for (StoryDetails storyDetails : story.getStoryDetails()) {
            UserStoryDetailsDTO userStoryDetailsDTO = buildUserStoryDetailsDTO(storyDetails, userId);
            userStoryDetailsDTOS.add(userStoryDetailsDTO);
        }

        return userStoryDetailsDTOS;
    }

    private UserStoryDetailsDTO buildUserStoryDetailsDTO(StoryDetails storyDetails, Integer userId) {
        UserStoryDetailsDTO userStoryDetailsDTO = new UserStoryDetailsDTO();
        userStoryDetailsDTO.setLanguage(storyDetails.getLanguage().ordinal());
        userStoryDetailsDTO.setRegionalTitle(storyDetails.getRegionalTitle());
        userStoryDetailsDTO.setRegionalDesc(storyDetails.getRegionalDesc());
        userStoryDetailsDTO.setAudioLink(storyDetails.getAudioLink());
        if(userId != null) {
            userStoryDetailsDTO.setSections(buildUserSectionDTOList(storyDetails.getSections(), userId));
        }else{
            userStoryDetailsDTO.setSections(buildUserSectionDTOList(storyDetails.getSections(), null));
        }
        return userStoryDetailsDTO;
    }

    private List<UserSectionDTO> buildUserSectionDTOList(List<Section> sections, Integer userId) {
        List<UserSectionDTO> userSectionDTOList = new ArrayList<>();

        for (Section section : sections) {
            UserSectionDTO userSectionDTO = new UserSectionDTO();
            userSectionDTO.setSectionId(section.getSectionId());
            userSectionDTO.setSectionType(section.getSectionType().ordinal());
            userSectionDTO.setSectionContent(section.getSectionContent());
            userSectionDTO.setSectionOrderNo(section.getSectionOrderNo());
            if(userId != null) {
                userSectionDTO.setReactionType(getUserReactionType(userId, section.getSectionId()));
            }else{
                userSectionDTO.setReactionType(getUserReactionType(null, section.getSectionId()));
            }
            userSectionDTOList.add(userSectionDTO);
        }

        return userSectionDTOList;
    }

    private ReactionType getUserReactionType(Integer userId, int sectionId) {
        UserReaction userReaction = null;
        if(userId != null) {
            userReaction = userReactionRepository.findUserReactionByUserIdAndSectionId(userId, sectionId);
        }
        return userReaction != null ? userReaction.getReactionType() : null;
    }


    @Override
    @Transactional
    public StoryMetaDTO updateStoryMeta(StoryMetaDTO storyMetaDTO,int storyId, String token) {
        StoryMetaDTO storyMetaDto =null;
        try {

            //to add new tags
            for (TagDTO tag : storyMetaDTO.getTags()) {
                if (tag.getTagId() == 0) {
                    TagsDTO tagsDTO = new TagsDTO();
                    tagsDTO.setTagName(tag.getTagName());
                    Tags createdTag = tagsService.addTags(tagsDTO);
                    if (createdTag != null) {
                        tag.setTagId(createdTag.getTagId());
                    }
                }
            }

            //To check if tags or triggers already exists or not
            utility.getTagList(storyMetaDTO.getTags().stream().map(TagDTO :: getTagId).toList(), token, RegionalLanguage.ENGLISH.ordinal());
            utility.getTriggerList(storyMetaDTO.getTriggers().stream().map(TriggerDTO::getTriggerId).toList(), token, RegionalLanguage.ENGLISH.ordinal());

            Story story = storyRepository.findById(storyId).orElseThrow(()->new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
            story.setStoryTitle(storyMetaDTO.getStoryTitle());

            if (storyMetaDTO.getOriginalLanguage()>=2 || storyMetaDTO.getOriginalLanguage()<0){
                throw new InvalidInputException("Invalid input for Original Language");
            }

            story.setOriginalLanguage(RegionalLanguage.values()[storyMetaDTO.getOriginalLanguage()]);
            story.setSpeechBubbleColor(storyMetaDTO.getSpeechBubbleColor());
            story.setStoryBackgroundCardUri(storyMetaDTO.getStoryBackgroundCardUri());

            //get author
            Author author = utility.getAuthorDTO(storyMetaDTO.getAuthorId());
            story.setAuthorId(storyMetaDTO.getAuthorId());
            story.setAuthorName(author.getAuthorName());

            story.setStatus(StoryStatus.DRAFT);
            story.setSaved(false);

            for (StoryTag storyTag : story.getTags()){
                storyTagRepository.delete(storyTag);
            }
            story.setTags(getStoryTagFromTagDTO(storyMetaDTO.getTags(),story));
            for (StoryTrigger trigger : story.getTriggers()) {
                storyTriggerRepository.delete(trigger);
            }
            story.setTriggers(getStoryTriggerFromTriggerDTO(storyMetaDTO.getTriggers(),story));
            story.setKeywords(storyMetaDTO.getKeywords());

            for (StoryTypeMap storyTypeMap : story.getStoryType()){
                storyTypeRepository.delete(storyTypeMap);
            }

            List<StoryTypeMap> storyTypeMaps = new ArrayList<>();
            if (storyMetaDTO.getStoryType()!=null) {
                for (int storyType : storyMetaDTO.getStoryType()) {
                    StoryTypeMap storyTypeMap = StoryTypeMap.builder().storyType(StoryType.values()[storyType]).story(story).build();
                    storyTypeMaps.add(this.storyTypeRepository.save(storyTypeMap));
                }
            }
            story.setStoryType(storyTypeMaps);
            Story updatedStory = storyRepository.save(story);
            storyMetaDto = getStoryMetaDTO(updatedStory, token);

        }catch (ResourceNotFoundException e){
            throw new ResourceNotFoundException(e.getMessage());
        }
        return storyMetaDto;
    }
    @Override
    public ResponseEntity<ApiResponse> updateStatusOfStory(int storyId, StoryStatus storyStatus, String token) {
        Story story = storyRepository.findById(storyId).orElseThrow(()-> new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
        if (storyStatus.equals(StoryStatus.PUBLISHED)){
            story.setIsPublished(true);
            boolean isPublished = story.getIsPublished();
            LocalDateTime firstPublishedOn = isPublished ? LocalDateTime.now() : story.getFirstPublishedOn();
            story.setFirstPublishedOn(firstPublishedOn);
        }
        story.setStatus(storyStatus);
        storyRepository.save(story);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("status updated :"+storyStatus));
    }

    @Override
    public ResponseEntity<String> updateReadTimeOfStory(int storyId, int readTime) {
        Story story = storyRepository.findById(storyId).orElseThrow(()-> new ResourceNotFoundException(STORY_DOES_NOT_EXIST_EXCEPTION));
        story.setReadTime(readTime);
        storyRepository.save(story);
        return ResponseEntity.status(HttpStatus.OK).body("read Time updated :"+readTime+"mins");
    }

    @Override
    public AdminStoryDetailsDTO addStoryDetailsForOtherLanguage(int storyDetailsId, RegionalLanguage language) {
        StoryDetails exitingStoryDetails = storyDetailsRepository.findById(storyDetailsId).orElseThrow(()->new ResourceNotFoundException("Story details not found"));

        //if story details with given language already exists
        List<StoryDetails> storyDetailsList = exitingStoryDetails.getStory().getStoryDetails();
        if (storyDetailsList!=null){
            for (StoryDetails storyDetails : storyDetailsList){
                if (storyDetails.getLanguage().equals(language)){
                    throw new InvalidInputException("Story Details for "+language+" already exists");
                }
            }
        }

        StoryDetails storyDetailsNew = new StoryDetails();
        storyDetailsNew.setStory(exitingStoryDetails.getStory());
        storyDetailsNew.setLanguage(language);
        storyDetailsNew.setRegionalTitle("");
        storyDetailsNew.setRegionalDesc("");
        storyDetailsNew.setAudioLink("");

        StoryDetails savedStoryDetails = storyDetailsRepository.save(storyDetailsNew);

        List<Section> sections = new ArrayList<>();
        if(!exitingStoryDetails.getSections().isEmpty()){
            for (Section section : exitingStoryDetails.getSections()){
                Section sectionNew = Section.builder().sectionType(section.getSectionType()).sectionContent(" ").sectionOrderNo(section.getSectionOrderNo())
                        .storyDetails(savedStoryDetails).build();
               sections.add(sectionRepository.save(sectionNew));
            }
        }

        //get sections sorted on section order no.
        List<Section> sortedSections = sections.stream().sorted(Comparator.comparingInt(Section::getSectionOrderNo)).toList();
        List<Section> oldSections = exitingStoryDetails.getSections().stream().sorted(Comparator.comparingInt(Section::getSectionOrderNo)).toList();

        for (Section section : oldSections) {
            for (UserReaction userReaction : section.getUserReactions()) {
                Section newSection = sortedSections.stream()
                        .filter(section1 -> section1.getSectionOrderNo() == section.getSectionOrderNo())
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(SECTION_DOES_NOT_EXIST_EXCEPTION));

                UserReaction newUserReaction = UserReaction.builder()
                        .userId(userReaction.getUserId())
                        .reactionType(userReaction.getReactionType())
                        .section(newSection)
                        .build();
                userReactionRepository.save(newUserReaction);
            }
        }
        savedStoryDetails.setSections(sortedSections);

        AdminStoryDetailsDTO adminStoryDetailsDTO = new AdminStoryDetailsDTO();
        adminStoryDetailsDTO.setStoryDetailsId(savedStoryDetails.getStoryDetailsId());
        adminStoryDetailsDTO.setAudioLink(savedStoryDetails.getAudioLink());
        adminStoryDetailsDTO.setLanguage(savedStoryDetails.getLanguage().ordinal());
        adminStoryDetailsDTO.setRegionalTitle(savedStoryDetails.getRegionalTitle());
        adminStoryDetailsDTO.setRegionalDesc(savedStoryDetails.getRegionalDesc());

        List<AdminSectionDTO> list = getAdminSectionDTOS(savedStoryDetails);
        adminStoryDetailsDTO.setSections(list);

        return adminStoryDetailsDTO;
    }

    private List<AdminSectionDTO> getAdminSectionDTOS(StoryDetails savedStoryDetails) {
        List<AdminSectionDTO> list = new ArrayList<>();
        for (Section section : savedStoryDetails.getSections()) {
            AdminSectionDTO adminSectionDTO = new AdminSectionDTO();
            adminSectionDTO.setSectionId(section.getSectionId());
            adminSectionDTO.setSectionType(section.getSectionType().ordinal());
            adminSectionDTO.setSectionContent(section.getSectionContent());
            adminSectionDTO.setSectionOrderNo(section.getSectionOrderNo());
            list.add(adminSectionDTO);
        }
        return list;
    }


    private StoryMetaDTO getStoryMetaDTO(Story story, String token){
        Integer userId= token==null? null:Integer.parseInt(jwtUtils.extractUserId(token));
        Optional<Integer> storyId = token==null? Optional.empty() :storyRepository.getStoryId(story.getStoryId(), userId);
        StoryMetaDTO storyMetaDTO = new StoryMetaDTO();
        storyMetaDTO.setSaved(storyId.isPresent());
        storyMetaDTO.setStoryId(story.getStoryId());
        storyMetaDTO.setStoryTitle(story.getStoryTitle());
        storyMetaDTO.setStoryDesc(story.getStoryDesc());
        storyMetaDTO.setStoryType(story.getStoryType().stream().map(storyTypeMap -> storyTypeMap.getStoryType().ordinal()).toList());
        storyMetaDTO.setTags(utility.getTagList(story.getTags().stream().map(StoryTag :: getTagId).toList(), token, RegionalLanguage.ENGLISH.ordinal()));
        storyMetaDTO.setTriggers(utility.getTriggerList(story.getTriggers().stream().map(StoryTrigger::getTriggerId).toList(), token, RegionalLanguage.ENGLISH.ordinal()));
        storyMetaDTO.setKeywords(story.getKeywords());
        storyMetaDTO.setOriginalLanguage(story.getOriginalLanguage().ordinal());
        storyMetaDTO.setSpeechBubbleColor(story.getSpeechBubbleColor());
        storyMetaDTO.setStoryBackgroundCardUri(story.getStoryBackgroundCardUri());
        storyMetaDTO.setAuthorId(story.getAuthorId());
        storyMetaDTO.setAuthorName(story.getAuthorName());
        storyMetaDTO.setReadTime(story.getReadTime());
        storyMetaDTO.setStatus(story.getStatus().ordinal());
        Author author = authorRepository.findById(story.getAuthorId()).orElseThrow(() -> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR+story.getAuthorId()));
            if (author != null) {
                String locationName = locationRepository.getLocationName(author.getAuthorCountryId());
                storyMetaDTO.setAuthorAge((int) author.getAuthorAge());
                storyMetaDTO.setAuthorAvatar(author.getAuthorAvatar());
                storyMetaDTO.setAuthorGenderAbv(getGenderAbv(author));
                storyMetaDTO.setCountry(locationName);
                locationName = locationRepository.getLocationName(author.getAuthorStateId());
                storyMetaDTO.setState(locationName);
                storyMetaDTO.setCity(author.getAuthorCityName());
                storyMetaDTO.setAuthorLocationAbv(authorService.getLocationAbv(author));
            }
        return storyMetaDTO;

    }

    @Override
    public ResponseEntity<List<FeaturedStoryDto>> getFeaturedStoryList(String token) {
        List<Story> stories = storyRepository.findStoriesByFeaturedSequence();

        List<FeaturedStoryDto> featuredStoryDtoList = stories.stream()
                .map(story -> {
                    Author author = utility.getAuthorDTO(story.getAuthorId());
                    Byte userLanguage = 0;
                    if(token!=null){
                        int userId = Integer.parseInt(jwtUtils.extractUserId(token));
                        userLanguage=storyRepository.getUserLanguage(userId);
                    }
                    String authorName;
                    if (userLanguage == 1){
                        authorName = author.getAuthorNameHi() != null ? author.getAuthorNameHi() : author.getAuthorName();
                    }else {
                        authorName = author.getAuthorName();
                    }
                    String countryName = locationRepository.getLocationName(author.getAuthorCountryId());
                    String stateName = locationRepository.getLocationName(author.getAuthorStateId());
                    return FeaturedStoryDto.builder()
                            .storyId(story.getStoryId())
                            .featuredSequence(story.getFeaturedSequence())
                            .storyTitle(story.getStoryTitle())
                            .authorId(author.getAuthorId())
                            .authorName(authorName)
                            .authorAge(author.getAuthorAge())
                            .authorGender(author.getAuthorGenderId().ordinal())
                            .authorCountry(countryName)
                            .authorState(stateName)
                            .authorCity(author.getAuthorCityName())
                            .readTime(story.getReadTime())
                            .build();
                })
                .sorted(Comparator.comparingInt(FeaturedStoryDto::getFeaturedSequence))
                .toList();

        return ResponseEntity.ok().body(featuredStoryDtoList);

    }

    @Override
    public ResponseEntity<Map<String, String>> updateFeaturedSequenceOfStory(List<FeaturedStoryDto> featuredStoryDto) {

        List<Story> existingStories = storyRepository.findStoriesByFeaturedSequence();

        existingStories.forEach(existingStory -> {
            featuredStoryDto.stream()
                    .filter(storyDto -> storyDto.getStoryId() == existingStory.getStoryId())
                    .findFirst()
                    .ifPresentOrElse(
                            storyDto -> existingStory.setFeaturedSequence(storyDto.getFeaturedSequence()),
                            () -> existingStory.setFeaturedSequence(0)
                    );

            storyRepository.save(existingStory);
        });

        featuredStoryDto.stream()
                .filter(storyDto -> existingStories.stream().noneMatch(existingStory -> existingStory.getStoryId() == storyDto.getStoryId()))
                .forEach(storyDto -> {
                    Story story = storyRepository.findById(storyDto.getStoryId())
                            .orElseThrow(() -> new ResourceNotFoundException(STORY_WITH_ID_DOES_NOT_EXIST_EXCEPTION + storyDto.getStoryId()));
                    story.setFeaturedSequence(storyDto.getFeaturedSequence());
                    storyRepository.save(story);
                });


        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("message", "Manage Featured story updated successfully");

        return ResponseEntity.ok().body(responseMap);

    }

    public void saveTFIDFScores(Map<String, Double> tfIdfScores, String fieldType, Integer storyId) {
        try{
            for (Map.Entry<String, Double> entry : tfIdfScores.entrySet()) {
                String term = entry.getKey();
                Double tfIdfScore = entry.getValue();
                // Check for Infinity and set a specific value instead
                if (Double.isInfinite(tfIdfScore)) {
                    tfIdfScore = Double.MAX_VALUE;
                }
                List<Object[]> result = storyRepository.checkTermExistence(term, fieldType, storyId);
                if (!result.isEmpty()) {
                    Object[] row = result.get(0);
                    TFIDFScore existScore = createTFIDFScoreFromRow(row);
                    existScore.setStoryId(storyId);
                    existScore.setScore(tfIdfScore);
                    tfidfScoreRepository.save(existScore);
                }else {
                    TFIDFScore tfidfScoreEntity = new TFIDFScore();
                    tfidfScoreEntity.setTerm(term);
                    tfidfScoreEntity.setScore(tfIdfScore);
                    tfidfScoreEntity.setFieldType(fieldType);
                    tfidfScoreEntity.setStoryId(storyId);
                    tfidfScoreRepository.save(tfidfScoreEntity);
                }
            }
        }catch (Exception e){
            storyLogger.debug("Exception {}", e.getMessage());
        }
    }
    public TFIDFScore createTFIDFScoreFromRow(Object[] row) {
        TFIDFScore tfidfScore = new TFIDFScore();
        tfidfScore.setId((Integer) row[0]);
        tfidfScore.setFieldType((String) row[1]);
        tfidfScore.setScore((Double) row[2]);
        tfidfScore.setTerm((String) row[4]);
        return tfidfScore;
    }
}
