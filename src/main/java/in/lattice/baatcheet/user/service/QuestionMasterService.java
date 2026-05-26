package in.lattice.baatcheet.user.service;

import in.lattice.baatcheet.user.dto.QuestionResponseDTO;
import in.lattice.baatcheet.user.entity.QuestionMaster;

import java.util.List;

public interface QuestionMasterService {
    QuestionMaster createQuestionMaster(QuestionMaster questionMaster);

    List<QuestionResponseDTO> getQuestionMaster(String token, int module, Integer visitorId);
}
