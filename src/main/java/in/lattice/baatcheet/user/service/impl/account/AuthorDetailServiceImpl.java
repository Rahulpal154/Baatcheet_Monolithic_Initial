package in.lattice.baatcheet.user.service.impl.account;

import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.user.dto.TagDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AdminUserDetailDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AuthorDetailDTO;
import in.lattice.baatcheet.user.dto.accountDTO.StoryListDTO;
import in.lattice.baatcheet.user.dto.accountDTO.StoryTypeCardDTO;
import in.lattice.baatcheet.user.dto.admin.CommunityDataDto;
import in.lattice.baatcheet.user.dto.admin.UserListDTO;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.enums.CommunityEnum;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.enums.StoryStatus;
import in.lattice.baatcheet.user.enums.SubmissionStatus;
import in.lattice.baatcheet.user.repository.*;
import in.lattice.baatcheet.user.service.account.AuthorDetailService;
import in.lattice.baatcheet.user.service.account.UserStoryInteractionService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
@Service
public class AuthorDetailServiceImpl implements AuthorDetailService {
    private final AuthorsRepository authorsRepository;
    private final UserRepository userRepository;
    private final UserStoryInteractionService interactionService;
    private final SavedStoryRepository storyRepository;
    private final StoryReflectionRepository reflectionRepository;
    private final UserSubmissionRepository submissionRepository;
    public AuthorDetailServiceImpl(AuthorsRepository authorsRepository, UserRepository userRepository,
                                   UserStoryInteractionService interactionService, SavedStoryRepository storyRepository,
                                   StoryReflectionRepository reflectionRepository, UserSubmissionRepository submissionRepository){
        this.authorsRepository = authorsRepository;
        this.userRepository = userRepository;
        this.interactionService = interactionService;
        this.storyRepository = storyRepository;
        this.reflectionRepository = reflectionRepository;
        this.submissionRepository = submissionRepository;
    }
    @Override
    public AdminUserDetailDTO userDetail(int userId) {
        AdminUserDetailDTO authorDTO = new AdminUserDetailDTO();
        UserEntity author = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found"));
        authorDTO.setUserName(author.getUserName());
        authorDTO.setUserAge(author.getUserAge());
        authorDTO.setUserGenderId(author.getUserGenderId().ordinal());
        authorDTO.setUserGenderName(author.getUserGenderId().name());
        authorDTO.setUserEmail(author.getUserEmail());
        authorDTO.setUserMobile(author.getUserMobile());
        authorDTO.setIsParticipant(author.getIsParticipant());
        if (author.getLocationId() != null && author.getLocationId() != 0) {
            authorDTO.setLocationId(author.getLocationId() != null ? author.getLocationId() : 0);
            List<String> location = storyRepository.getLocation(author.getLocationId());
            int totalCount = 0;
            String[] elementsArray = null;
            for (String element : location) {
                elementsArray = element.split(",");
                totalCount += elementsArray.length;
            }
            if (totalCount == 3 && elementsArray != null && elementsArray.length > 0) {
                authorDTO.setCityId(Integer.parseInt(elementsArray[0]));
                authorDTO.setStateId(Integer.parseInt(elementsArray[1]));
                authorDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
                authorDTO.setCity(authorsRepository.getLocationName(Integer.parseInt(elementsArray[0])));
            }
            if (totalCount == 2) {
                authorDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
            }
        } else {
            authorDTO.setLocationId(author.getLocationId());
            authorDTO.setLocationName(author.getLocationName());
        }
        List<Object[]> communityList = authorsRepository.userCommunity(userId);
        List<CommunityDataDto> communityDTOList = new ArrayList<>();
        for (Object[] communityObject : communityList) {
            Byte byteValue = (Byte) communityObject[0];
            int communityId = byteValue.intValue();
            String communityName = CommunityEnum.values()[communityId].toString();
            CommunityDataDto communityDTO = CommunityDataDto.builder()
                    .communityId(communityId)
                    .communityName(communityName)
                    .build();
            communityDTOList.add(communityDTO);
        }
        authorDTO.setUserCommunity(communityDTOList);
        authorDTO.setStoryRead(interactionService.getReadCountForStory(userId));
        authorDTO.setQuestionnairesResponse(interactionService.getTotalReflectionCount(userId));
        authorDTO.setTotalReactionCount(interactionService.totalReactCount(userId));
        authorDTO.setHopefulReactionCount(storyRepository.getHopefulReactionCount(userId));
        authorDTO.setInspiringReactionCount(storyRepository.getInspiringReactionCount(userId));
        authorDTO.setHelpfulReactionCount(storyRepository.getHelpfulReactionCount(userId));
        authorDTO.setRelatableReactionCount(storyRepository.getRelatableReactionCount(userId));
        authorDTO.setEmotionalReactionCount(storyRepository.getEmotionalReactionCount(userId));
        authorDTO.setStoriesReflectedOn(reflectionRepository.getCountOfStoryReflectedOn(userId));
        int reflectionCount = reflectionRepository.getCountOfStoryReflectedOn(userId);
        if (reflectionCount > 0) {
            authorDTO.setReflectionStarted("Yes");
        } else {
            authorDTO.setReflectionStarted("No");
        }
        authorDTO.setStorySubmitted(submissionRepository.getSubmittedStoriesCount(userId));
        authorDTO.setPublishStoryCount(authorsRepository.publishStoryCount(userId));
        List<StoryTypeCardDTO> publishedStories = new ArrayList<>();
        List<Object[]> storyObjects = authorsRepository.publishStories(userId);
        for (Object[] storyObject : storyObjects) {
            String storyTitle = (String) storyObject[0];
            String storyDesc = (String) storyObject[1];
            Timestamp createdOn = (Timestamp) storyObject[2];
            Timestamp updatedOn = (Timestamp) storyObject[3];
            Byte byteValue = (Byte) storyObject[4];
            int intValue = byteValue.intValue();
            int storyId = (Integer) storyObject[5];
            StoryTypeCardDTO storyTypeCardDTO = StoryTypeCardDTO.builder()
                    .storyTitle(storyTitle)
                    .storyDesc(storyDesc)
                    .createdOn(createdOn != null ? createdOn.toLocalDateTime(): null)
                    .updatedOn(updatedOn != null ? updatedOn.toLocalDateTime(): null)
                    .storyStatus(StoryStatus.values()[intValue].name())
                    .id(storyId)
                    .build();
            publishedStories.add(storyTypeCardDTO);
        }
        authorDTO.setPublishedStories(publishedStories);
        List<StoryTypeCardDTO> submitterStories = new ArrayList<>();
        List<Object[]> submittedStoryObjects = authorsRepository.submittedStories(userId);
        for (Object[] storyObject : submittedStoryObjects) {
            String storyTitle = (String) storyObject[0];
            String storyDesc = (String) storyObject[1];
            Timestamp createdOn = (Timestamp) storyObject[2];
            Timestamp updatedOn = (Timestamp) storyObject[3];
            Byte byteValue = (Byte) storyObject[4];
            int intValue = byteValue.intValue();
            int submissionId = (Integer) storyObject[5];
            StoryTypeCardDTO storyTypeCardDTO = StoryTypeCardDTO.builder()
                    .storyTitle(storyTitle)
                    .storyDesc(storyDesc)
                    .createdOn(createdOn != null ? createdOn.toLocalDateTime(): null)
                    .updatedOn(updatedOn != null ? updatedOn.toLocalDateTime(): null)
                    .storyStatus(SubmissionStatus.values()[intValue].name())
                    .id(submissionId)
                    .build();
            submitterStories.add(storyTypeCardDTO);
        }
        authorDTO.setSubmittedStories(submitterStories);
        return authorDTO;
    }
    @Override
    public AuthorDetailDTO authorDetail(int authorId, String token) {
        AuthorDetailDTO authorDTO = new AuthorDetailDTO();
        Optional<Author> author = authorsRepository.findById(authorId);
        if (author.isPresent()) {
            authorDTO.setUserName(author.get().getAuthorName());
            authorDTO.setUserAvatar(author.get().getAuthorAvatar());
            authorDTO.setUserAge(author.get().getAuthorAge());
            authorDTO.setUserGenderId(author.get().getAuthorGenderId().ordinal());
            authorDTO.setUserGenderName(author.get().getAuthorGenderName());
            authorDTO.setEmail(author.get().getEmail());
            List<Object[]> communityList = authorsRepository.communityId(authorId);
            List<CommunityDataDto> communityDTOList = new ArrayList<>();
            for (Object[] communityObject : communityList) {
                Byte byteValue = (Byte) communityObject[0];
                int communityId = byteValue.intValue();
                String communityName = CommunityEnum.values()[communityId].toString();
                CommunityDataDto communityDTO = CommunityDataDto.builder()
                        .communityId(communityId)
                        .communityName(communityName)
                        .build();
                communityDTOList.add(communityDTO);
            }
            authorDTO.setAuthorCommunity(communityDTOList);

            if (author.get().getUserMobile() != null) {
                authorDTO.setUserMobile(author.get().getUserMobile());
            }
            if (author.get().getLocationId() != null && author.get().getLocationId() != 0) {
                List<String> location = storyRepository.getLocation(author.get().getLocationId());
                int totalCount = 0;
                String[] elementsArray = null;
                for (String element : location) {
                    elementsArray = element.split(",");
                    totalCount += elementsArray.length;
                }
                if (totalCount == 3 && elementsArray != null && elementsArray.length > 0) {
                    authorDTO.setCityId(Integer.parseInt(elementsArray[0]));
                    authorDTO.setStateId(Integer.parseInt(elementsArray[1]));
                    authorDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
                    authorDTO.setCity(authorsRepository.getLocationName(Integer.parseInt(elementsArray[0])));
                }
                if (totalCount == 2) {
                    authorDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
                }
            } else {
                authorDTO.setCityId(author.get().getAuthorCityId() != null ? author.get().getAuthorCityId() : 0);
                authorDTO.setStateId(author.get().getAuthorStateId() != null ? author.get().getAuthorStateId() : 0);
                authorDTO.setCity(author.get().getAuthorCityName());
                if (author.get().getAuthorStateId() != null) {
                    authorDTO.setState(authorsRepository.getLocationName(author.get().getAuthorStateId()));
                }
                if (author.get().getAuthorCityId() != null) {
                    authorDTO.setCity(authorsRepository.getLocationName(author.get().getAuthorCityId()));
                }
            }
            List<StoryListDTO> stories = new ArrayList<>();
            List<Object[]> storyObjects = authorsRepository.getStories(authorId);
            for (Object[] storyObject : storyObjects) {
                List<TagDTO> tags; // Declare tags list inside the loop
                List<Object[]> tagObjects = authorsRepository.getTags(authorId, (Integer) storyObject[5]);
                tags = new ArrayList<>(); // Clear tags list for each story
                for (Object[] tagObject : tagObjects) {
                    int tagId = (int) tagObject[0];
                    String tagDesc = (String) tagObject[1];
                    TagDTO tagDTO = TagDTO.builder()
                            .tagId(tagId)
                            .tagName(tagDesc)
                            .build();
                    tags.add(tagDTO);
                }
                String storyTitle = (String) storyObject[1];
                Timestamp createdOn = (Timestamp) storyObject[2];
                Timestamp updatedOn = (Timestamp) storyObject[3];
                Byte byteStoryStatus = (Byte) storyObject[4];
                int storyStatus = byteStoryStatus.intValue();
                int readTime = (int) storyObject[6];
                Byte byteOrglang = (Byte) storyObject[8];
                int originalLang = byteOrglang.intValue();
                List<String> languages = new ArrayList<>();
                for (Object[] langObject : authorsRepository.getStoryLanuages((int) storyObject[5])) {
                    Byte byteLang = (Byte) langObject[0];
                    int lang = byteLang.intValue();
                    if (originalLang == lang) {
                        languages.add(LanguageEnum.values()[lang] + " (O)");
                    } else {
                        languages.add(LanguageEnum.values()[lang] + " (T)");
                    }
                }
                StoryListDTO storyTypeCardDTO = StoryListDTO.builder()
                        .storyId((Integer) storyObject[5])
                        .storyTitle(storyTitle)
                        .languages(languages)
                        .createdOn(createdOn)
                        .updatedOn(updatedOn)
                        .storyStatus(storyStatus)
                        .readTime(readTime)
                        .tags(tags)
                        .build();
                stories.add(storyTypeCardDTO);
            }
            authorDTO.setStories(stories);
        }
        return authorDTO;
    }
    @Override
    public List<UserListDTO> getUserList() throws Exception {
        List<UserEntity> users = userRepository.findAll();

        Iterator<UserEntity> iterator = users.iterator();
        while(iterator.hasNext()) {
            UserEntity user = iterator.next();
            if(user.getUserEmail().equals("admin@gmail.com")) {
                iterator.remove();
                break;
            }
        }

        List<UserListDTO> userListDTOs = new ArrayList<>();
        for (UserEntity userEntity : users) {
            UserListDTO userListDTO = new UserListDTO();
            userListDTO.setUserId(userEntity.getUserId());
            userListDTO.setEmail(userEntity.getUserEmail());
            userListDTO.setMobile(userEntity.getUserMobile());
            userListDTO.setName(userEntity.getUserName());
            userListDTO.setIsParticipant(userEntity.getIsParticipant());
            userListDTO.setAuthorType(authorsRepository.authorType(userEntity.getUserId()) > 0);
            userListDTO.setReadStory(interactionService.getReadCountForStory(userEntity.getUserId()));
            userListDTO.setStorySubmitted(submissionRepository.getSubmittedStoriesCount(userEntity.getUserId()));
            userListDTO.setAge(userEntity.getUserAge());
            userListDTO.setGender(userEntity.getUserGenderId());
            List<Object[]> communityList = authorsRepository.userCommunity(userEntity.getUserId());
            List<CommunityDataDto> communityDTOList = new ArrayList<>();
            for (Object[] communityObject : communityList) {
                if (communityObject != null && communityObject[0] != null) {
                    Byte byteValue = (Byte) communityObject[0];
                    int communityId = byteValue.intValue();
                    String communityName = CommunityEnum.values()[communityId].toString();
                    CommunityDataDto communityDTO = CommunityDataDto.builder()
                            .communityId(communityId)
                            .communityName(communityName)
                            .build();
                    communityDTOList.add(communityDTO);
                }
            }
            userListDTO.setUserCommunity(communityDTOList);
            if (userEntity.getLocationId() != null && userEntity.getLocationId() != 0) {
                List<String> location = storyRepository.getLocation(userEntity.getLocationId());
                int totalCount = 0;
                String[] elementsArray = null;
                for (String element : location) {
                    elementsArray = element.split(",");
                    totalCount += elementsArray.length;
                }
                if (totalCount == 3 && elementsArray != null && elementsArray.length > 0) {
                    userListDTO.setAuthorCityId(Integer.parseInt(elementsArray[0]));
                    userListDTO.setAuthorStateId(Integer.parseInt(elementsArray[1]));
                    userListDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
                    userListDTO.setCity(authorsRepository.getLocationName(Integer.parseInt(elementsArray[0])));
                }
                if (totalCount == 2) {
                    userListDTO.setAuthorStateId(Integer.parseInt(elementsArray[1]));
                    userListDTO.setState(authorsRepository.getLocationName(Integer.parseInt(elementsArray[1])));
                }
            }
            userListDTOs.add(userListDTO);
        }
        return userListDTOs;
    }
}