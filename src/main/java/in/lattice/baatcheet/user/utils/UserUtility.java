package in.lattice.baatcheet.user.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.lattice.baatcheet.user.dto.MediaLinksDTO;
import in.lattice.baatcheet.user.dto.QuestionMasterDTO;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.repository.QuestionMasterRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserUtility {

    private final QuestionMasterRepository questionMasterRepository;
    private final UserRepository userRepository;
    public UserUtility(QuestionMasterRepository questionMasterRepository, UserRepository userRepository){
        this.questionMasterRepository = questionMasterRepository;
        this.userRepository = userRepository;
    }

    public List<QuestionMasterDTO> getUnansweredPredefinedQuestions(int questionModule, Integer userId, int preferredLanguage) {
        // iterate through question master
        List<QuestionMasterDTO> questionList = new ArrayList<>();
        if(userId != null) {
            List<QuestionMaster> questionMasterList = questionMasterRepository.findAllUnansweredPredefinedQuestionByModule(questionModule);
            UserEntity user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User does not exist"));
            for (QuestionMaster questionMaster : questionMasterList) {
                questionList.add(QuestionMasterDTO.builder()
                        .questionId(questionMaster.getQuestionId())
                        .questionModule(questionMaster.getQuestionModule().ordinal())
                        .questionType(questionMaster.getQuestionType().ordinal())
                        .questionText(user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                                questionMaster.getQuestionTextHi() : questionMaster.getQuestionTextEn())
                        .placeholderText(user.getLanguageEnum().equals(LanguageEnum.HINDI) ?
                                questionMaster.getPlaceholderTextHi() : questionMaster.getPlaceholderTextEn())
                        .build()
                );
            }
        }else{
            List<QuestionMaster> questionMasterList = questionMasterRepository.findAllUnansweredPredefinedQuestionByModule(questionModule);
            for (QuestionMaster questionMaster : questionMasterList) {
                questionList.add(QuestionMasterDTO.builder()
                        .questionId(questionMaster.getQuestionId())
                        .questionModule(questionMaster.getQuestionModule().ordinal())
                        .questionType(questionMaster.getQuestionType().ordinal())
                        .questionText(preferredLanguage == LanguageEnum.HINDI.ordinal() ?
                                questionMaster.getQuestionTextHi() : questionMaster.getQuestionTextEn())
                        .placeholderText(preferredLanguage == LanguageEnum.HINDI.ordinal() ?
                                questionMaster.getPlaceholderTextHi() : questionMaster.getPlaceholderTextEn())
                        .build()
                );
            }
        }
        return questionList;
    }

    public  <T> T convertToType(Object value, Class<T> targetType) {
        if (targetType.isInstance(value)) {
            return targetType.cast(value);
        } else if (Byte.class.isAssignableFrom(value.getClass()) && Integer.class.isAssignableFrom(targetType)) {
            // Convert Byte to Integer
            return targetType.cast(((Byte) value).intValue());
        } else {
            throw new IllegalArgumentException("Unsupported conversion from " + value.getClass() + " to " + targetType);
        }
    }

    public List<MediaLinksDTO> convertToMediaLinkJSON(String mediaLink) {
        List<MediaLinksDTO> mediaLinksDTOList = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            if (mediaLink != null)
                mediaLinksDTOList = objectMapper.readValue(mediaLink, new TypeReference<List<MediaLinksDTO>>() {});
        } catch (JsonProcessingException jpe) {
            jpe.printStackTrace();
        }
        return mediaLinksDTOList;
    }
    public String convertMediaLinkToString(List<MediaLinksDTO> list){
        try {
            return new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(list);
        }
        catch (JsonProcessingException jpe){
            jpe.printStackTrace();
        }
        return "";
    }

    public String findPlaceHolderText(Integer userId, int module){
        List<Object[]> baseNoteText = questionMasterRepository.findPlaceHolderText(module);
        Byte language =  userRepository.getUserLanguage(userId);
        for (Object[] baseNote : baseNoteText){
            if (LanguageEnum.ENGLISH.ordinal()==language)
                return convertToType(baseNote[0],String.class);
            else
                return convertToType(baseNote[1],String.class);
        }
        return "";
    }
}
