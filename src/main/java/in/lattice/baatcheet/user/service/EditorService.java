package in.lattice.baatcheet.user.service;

import in.lattice.baatcheet.user.dto.request.EditorRequestDto;
import in.lattice.baatcheet.user.entity.Editor;

import java.util.List;
import java.util.Optional;

public interface EditorService {

    public Editor addEditor(EditorRequestDto editorRequestDto);

    public List<Editor> getEditors(String token);

    public Optional<Editor> getEditors(String token, Integer editorId);

    void updateEditorStatus(int editorId, boolean newStatus);
}
