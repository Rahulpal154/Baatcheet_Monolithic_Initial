package in.lattice.baatcheet.user.controller;

import in.lattice.baatcheet.user.dto.request.EditorRequestDto;
import in.lattice.baatcheet.user.entity.Editor;
import in.lattice.baatcheet.user.service.EditorService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/editors")
@CrossOrigin
public class EditorController {
    private final EditorService editorService;
    private final ObservationRegistry observationRegistry;
    public EditorController(EditorService editorService, ObservationRegistry observationRegistry){
        this.editorService = editorService;
        this.observationRegistry = observationRegistry;
    }

    @PostMapping
    public ResponseEntity<Editor> addEditor(@RequestBody EditorRequestDto editorRequestDto){
        Observation observation = Observation.createNotStarted("AddEditor", observationRegistry);
        return observation.observe(() -> ResponseEntity.ok().body(editorService.addEditor(editorRequestDto)));
    }

    @GetMapping
    public ResponseEntity<Object> getEditors(@RequestHeader("Authorization") String token) {
        Observation observation = Observation.createNotStarted("FetchEditors", observationRegistry);
        return observation.observe(() -> {
            List<Editor> editors = this.editorService.getEditors(token);
            return ResponseEntity.status(HttpStatus.OK).body(editors);
        });
    }

    @GetMapping("/{editorId}")
    public ResponseEntity<Object> getEditors(@RequestHeader("Authorization") String token, @PathVariable("editorId") Integer editorId) {
        Observation observation = Observation.createNotStarted("FetchEditor", observationRegistry);
        return observation.observe(() -> {
            Optional<Editor> editor = this.editorService.getEditors(token, editorId);
            if (editor.isPresent())
                return ResponseEntity.status(HttpStatus.OK).body(editor);
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Editor not found");
        });
    }

    @PatchMapping()
    public ResponseEntity<Map<String, String>> updateEditorStatus(@RequestHeader("Authorization") String token,@RequestBody Editor editorEntity) {
        Observation observation = Observation.createNotStarted("UpdateEditorStatus", observationRegistry);
        return observation.observe(() -> {
            this.editorService.updateEditorStatus(editorEntity.getEditorId(), editorEntity.isActive());
            String responseMsg = editorEntity.isActive() ? "Editor is now active" : "Editor is now inactive";
            Map<String, String> responseBody = new HashMap<>();
            responseBody.put("message", responseMsg);
            return ResponseEntity.ok().body(responseBody);
        });
    }

}
