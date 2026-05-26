package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.user.dto.request.EditorRequestDto;
import in.lattice.baatcheet.user.entity.Editor;
import in.lattice.baatcheet.user.repository.EditorRepository;
import in.lattice.baatcheet.user.service.EditorService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EditorServiceImpl implements EditorService {
    private final EditorRepository editorRepository;
    @Autowired
    public EditorServiceImpl(EditorRepository editorRepository){
        this.editorRepository = editorRepository;
    }

    @Override
    public Editor addEditor(EditorRequestDto editorRequestDto) {
        Editor editor = new Editor();
        editor.setEditorName(editorRequestDto.getEditorFullName());
        editor.setEditorEmail(editorRequestDto.getEditorEmail());
        editor.setActive(true);
        editor.setAdmin(false);
        editor.setCreatedAt(LocalDateTime.now());
        return editorRepository.save(editor);
    }

    @Override
    public List<Editor> getEditors(String token) {
        return this.editorRepository.findAll();
    }

    @Override
    public Optional<Editor> getEditors(String token, Integer editorId) {
        return this.editorRepository.findById(editorId);
    }

    @Override
    public void updateEditorStatus(int editorId, boolean newStatus) {
        Editor editorEntity = this.editorRepository.findById(editorId).orElseThrow(()->new EntityNotFoundException("Editor not found with ID: " + editorId));
        editorEntity.setActive(newStatus);
        this.editorRepository.save(editorEntity);
    }
}
