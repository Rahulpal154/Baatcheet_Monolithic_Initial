package in.lattice.baatcheet.story.util;

import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import in.lattice.baatcheet.story.enums.RegionalLanguage;
import in.lattice.baatcheet.story.repository.StoryRepository;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static in.lattice.baatcheet.constants.ErrorMessage.AUTHOR_NOT_FOUND_ERROR;
import static in.lattice.baatcheet.constants.ErrorMessage.USER_NOT_FOUND_ERROR;
@Component
public class Utility {
    @Autowired
    private AuthorRepository authorRepository;
    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtils;
    @Autowired
    private StoryRepository storyRepository;

    public TagDTO getTag(int id, String token, int preferredLanguage) {
        try {
            String userIdString=null;
            if(token!=null){
                userIdString= jwtUtils.extractUserId(token);
            }
            if (token!=null && userIdString == null) {
                throw new IllegalArgumentException("User ID is null");
            }

            Integer userLanguage = preferredLanguage;
            if(userIdString!=null) {
                int userId = Integer.parseInt(userIdString);
                userLanguage = Integer.valueOf(storyRepository.getUserLanguage(userId));
            }


            String tagName;
            if (userLanguage.equals(RegionalLanguage.HINDI.ordinal())) {
                tagName = storyRepository.getHindiTagName(id);
            } else {
                tagName = storyRepository.getTagName(id);
            }

            return TagDTO.builder().tagId(id).tagName(tagName).build();
        } catch (IllegalArgumentException e) {
            return TagDTO.builder().tagId(id).tagName("Unknown").build();
        }
    }


    public TriggerDTO getTrigger(int id, String token, int preferredLanguage){
        int userLanguage=preferredLanguage;
        if(token!=null){
            int userId = Integer.parseInt(jwtUtils.extractUserId(token));
            userLanguage = storyRepository.getUserLanguage(userId).intValue();
        }
        String triggerName;
        if (userLanguage == RegionalLanguage.HINDI.ordinal())
            triggerName = storyRepository.getHindiTriggerName(id);
        else
            triggerName = storyRepository.getTriggerName(id);

        return TriggerDTO.builder().triggerId(id).triggerName(triggerName).build();
    }

    public List<TagDTO> getTagList(List<Integer> tagIds, String token, int preferredLanguage){
        List<TagDTO> tagList = new ArrayList<>();
        for (Integer id : tagIds){
            TagDTO dto = getTag(id, token, preferredLanguage);
            tagList.add(dto);
        }
        return tagList;
    }
    public List<TriggerDTO> getTriggerList(List<Integer> triggerIds, String token, int preferredLanguage){
        List<TriggerDTO> triggerList = new ArrayList<>();
        for (Integer id : triggerIds){
            TriggerDTO dto = getTrigger(id, token, preferredLanguage);
            triggerList.add(dto);
        }
        return triggerList;
    }

    public Author getAuthorDTO(int authorId){
        return authorRepository.findById(authorId).orElseThrow(()-> new EntityNotFoundException(AUTHOR_NOT_FOUND_ERROR+authorId));
    }

    public UserEntity getUserDTO(int userId){
        return userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR+ userId));
    }
}
