package in.lattice.baatcheet.user.service;

import in.lattice.baatcheet.user.dto.NoteDTO;
import in.lattice.baatcheet.user.dto.PromptDTO;
import in.lattice.baatcheet.user.dto.noteDTO.ReflectionMetricsDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.Map;
public interface NoteService {
    PromptDTO createUpdateNoteOrPrompt(PromptDTO notePromptDTO, HttpServletRequest request);
    NoteDTO getUserNotes(int userId);
    ResponseEntity<Map<String, String>> deleteNotePromptById(int promptId);
    ReflectionMetricsDTO getReflectionMetrics(String token);
}
