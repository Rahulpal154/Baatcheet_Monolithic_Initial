package in.lattice.baatcheet.misc.service;


import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.misc.dto.MergeDTO;
import in.lattice.baatcheet.misc.dto.TagListDTO;
import in.lattice.baatcheet.misc.dto.TagsDTO;
import in.lattice.baatcheet.misc.entity.Tags;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TagsService {
    List<Tags> getAllTags();

    Tags addTags(TagsDTO tagsDTO);

    Tags getTag(int id);

    Tags updateTag(TagsDTO tagsDTO, int id);

    ResponseEntity<ApiResponse> activateOrDeactivate(int id, boolean value);

    List<Tags> getAllActiveTags();

    List<TagListDTO> getTagsForAdmin(String token);

    Tags deleteTagById(int tagId, String token);

    Tags mergeTags(MergeDTO mergeTag);
}
