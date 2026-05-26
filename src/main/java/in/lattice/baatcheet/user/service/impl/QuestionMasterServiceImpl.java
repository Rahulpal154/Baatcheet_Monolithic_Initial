package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.user.dto.QuestionOptionDTO;
import in.lattice.baatcheet.user.dto.QuestionResponseDTO;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.QuestionOption;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.user.repository.QuestionMasterRepository;
import in.lattice.baatcheet.user.repository.QuestionOptionRepository;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.user.service.QuestionMasterService;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static in.lattice.baatcheet.constants.ErrorMessage.VISITOR_NOT_FOUND_EXCEPTION;

@Service
public class QuestionMasterServiceImpl implements QuestionMasterService {
    private final QuestionMasterRepository questionMasterRepository;
    private final QuestionOptionRepository optionRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtils;
    private final VisitorRepository visitorRepository;
    public QuestionMasterServiceImpl(UserRepository userRepository, QuestionOptionRepository optionRepository
    , QuestionMasterRepository questionMasterRepository, JwtUtil jwtUtils, VisitorRepository visitorRepository){
        this.userRepository = userRepository;
        this.questionMasterRepository = questionMasterRepository;
        this.optionRepository = optionRepository;
        this.jwtUtils = jwtUtils;
        this.visitorRepository = visitorRepository;
    }

    @Override
    public QuestionMaster createQuestionMaster(QuestionMaster questionMaster) {
        return questionMasterRepository.save(questionMaster);
    }

    @Override
    public List<QuestionResponseDTO> getQuestionMaster(String token, int module, Integer visitorId) {
        List<QuestionResponseDTO> questionResponseDTO = new ArrayList<>();
        int preferredLanguage = LanguageEnum.ENGLISH.ordinal();
        UserEntity user = null;
        if (token != null) {
            user = userRepository.findById(Integer.parseInt(jwtUtils.extractUserId(token)))
                    .orElseThrow(() -> new EntityNotFoundException("User not exist"));
        }

        if(user!=null){
            preferredLanguage = user.getLanguageEnum().ordinal();
        }
        else if(visitorId!=null){
            Visitor visitor = visitorRepository.findById(visitorId)
                    .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));

            preferredLanguage = visitor.getLanguageEnum().ordinal();
        }

        List<QuestionMaster> questionMasterList = questionMasterRepository.findAllByQuestionModuleEnum(module);
        for (QuestionMaster questionMaster : questionMasterList) {
            List<QuestionOption> questionOptionList = optionRepository.findByQuestionMaster(questionMaster);
            List<QuestionOptionDTO> questionOptionDTO = questionOptionList.stream().map(questionOption -> QuestionOptionDTO.builder()
                    .optionId(questionOption.getOptionId())
                    .questionId(questionOption.getQuestionMaster().getQuestionId())
                    .optionText(questionOption.getOptionText())
                    .build()).toList();

            String questionText = (preferredLanguage == LanguageEnum.HINDI.ordinal())
                    ? questionMaster.getQuestionTextHi()
                    : questionMaster.getQuestionTextEn();

            questionResponseDTO.add(QuestionResponseDTO.builder()
                    .questionId(questionMaster.getQuestionId())
                    .questionModule(questionMaster.getQuestionModule().ordinal())
                    .questionText(questionText)
                    .questionType(questionMaster.getQuestionType().ordinal())
                    .optionsList(questionOptionDTO)
                    .build());
        }
        return questionResponseDTO;
    }
}
