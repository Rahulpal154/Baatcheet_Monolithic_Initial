package in.lattice.baatcheet.user.service;
import in.lattice.baatcheet.common.MyStoryDto;
import in.lattice.baatcheet.user.dto.*;
import in.lattice.baatcheet.user.entity.*;
import in.lattice.baatcheet.user.enums.SubmissionStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
public interface TellStoryService {
    QuestionOptionDTO createOption(QuestionOptionDTO questionOption);
    List<QuestionOptionDTO> getAllOptions();
    AuthorDTO getAuthorById(int authorId, String token);
    SubmissionDTO addBasicDetails(UserSubmissionDTO userSubmissionDTO, int submissionId, String token, HttpServletRequest request);
    List<SubmissionAdminDTO> getAllSubmissionForAdmin(String token);
    SubmissionAdminDTO getSubmissionByIdForAdmin(int submissionId,String token);
    List<SubmissionDTO> getAllSubmission(String token);
    SubmissionDTO getSubmissionById(int submissionId, String token, HttpServletRequest request);
    FeedbackDTO addFeedback(FeedbackDTO feedback, int submissionId, String token, Integer visitorId);
    void deletePromptById(int promptId);
    ResponseEntity<List<SubmissionPromptDTO>> getAllPrompts();
    @Transactional
    void updateStatus(int submissionId, SubmissionStatus newStatus);

    ByteArrayInputStream generateWordDocument(SubmissionDTO submissionDTO, ReportDTO baseUrl) throws IOException;

    @Transactional
    SubmissionDTO copyMyNotesToUserSubmission(String token, NoteDTO noteDTO);

    SubmissionDTO getSubmissionByUserId(String token, HttpServletRequest request, Integer visitorId);
    SubmissionDTO fetchSubmissionByUserId(String token, int submissionId, HttpServletRequest request, Integer userId, Integer visitorId);

    ResponseEntity<Object> submitStory(String token, int submissionId, HttpServletRequest request);

    List<SubmissionPromptDTO> reorderSubmissionPrompts(List<SubmissionPromptDTO> prompts);

    SubmissionDTO createUserSubmission(String token, HttpServletRequest request, MyStoryDto myStoryDto, Integer visitorId);
    ResponseEntity<Map<String, String>> checkExistenceOfSubmission(String token);
    void deleteSubmissionPrompt(String token);
    ResponseEntity<Object> draftStory(String token, int submissionId, HttpServletRequest request);
    SubmissionDTO getSubmissionByIdForUser(int submissionId, String token, HttpServletRequest request);
}
