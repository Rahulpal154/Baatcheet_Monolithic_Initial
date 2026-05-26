package in.lattice.baatcheet.misc.controller;


import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.misc.dto.MergeDTO;
import in.lattice.baatcheet.misc.dto.TagListDTO;
import in.lattice.baatcheet.misc.dto.TagsDTO;
import in.lattice.baatcheet.misc.entity.Tags;
import in.lattice.baatcheet.misc.service.TagsService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@CrossOrigin
public class TagsController {
    private final TagsService tagsService;
    private final ObservationRegistry observationRegistry;
    public TagsController(TagsService tagsService, ObservationRegistry observationRegistry){
        this.tagsService = tagsService;
        this.observationRegistry = observationRegistry;
    }
    @GetMapping("/all")
    public ResponseEntity<List<Tags>> getAllActiveAndInactiveTags(){
        Observation observation = Observation.createNotStarted("FetchAllTags", observationRegistry);
        return observation.observe(() -> {
            List<Tags> list = tagsService.getAllTags();
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @GetMapping
    public ResponseEntity<List<Tags>> getAllTags(){
        Observation observation = Observation.createNotStarted("FetchAllActiveTags", observationRegistry);
        return observation.observe(() -> {
            List<Tags> list = tagsService.getAllActiveTags();
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @PostMapping
    public ResponseEntity<Tags> addTag(@Valid @RequestBody TagsDTO tagDTO){
        Observation observation = Observation.createNotStarted("AddTags", observationRegistry);
        return observation.observe(() -> {
            Tags tags = tagsService.addTags(tagDTO);
            if (tags != null)
                return ResponseEntity.status(HttpStatus.CREATED).body(tags);
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        });
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tags> getTag(@PathVariable int id){
        Observation observation = Observation.createNotStarted("FetchTagById", observationRegistry);
        return observation.observe(() -> {
            Tags tag = tagsService.getTag(id);
            return ResponseEntity.status(HttpStatus.OK).body(tag);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateTag(@Valid @RequestBody TagsDTO tagsDTO, @PathVariable int id){
        Observation observation = Observation.createNotStarted("UpdateTag", observationRegistry);
        return observation.observe(() -> {
            Tags tags = tagsService.updateTag(tagsDTO, id);
            if (tags != null)
                return ResponseEntity.status(HttpStatus.OK).body("Updated");
            else
                return ResponseEntity.status(HttpStatus.OK).body("tag id not found");
        });
    }

    @PatchMapping("/deactivate/{id}")
    public ResponseEntity<ApiResponse> deactivate(@PathVariable int id){
        Observation observation = Observation.createNotStarted("DeactivateTag", observationRegistry);
        return observation.observe(() -> tagsService.activateOrDeactivate(id, false));
    }
    @PatchMapping("/activate/{id}")
    public ResponseEntity<ApiResponse> activate(@PathVariable int id){
        Observation observation = Observation.createNotStarted("ActivateTag", observationRegistry);
        return observation.observe(() -> tagsService.activateOrDeactivate(id, true));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<TagListDTO>> getTagsForAdmin(@RequestHeader("Authorization") String token){
        Observation observation = Observation.createNotStarted("GetTagsForAdmin", observationRegistry);
        return observation.observe(() -> {
            List<TagListDTO> tags = tagsService.getTagsForAdmin(token);
            return ResponseEntity.status(HttpStatus.OK).body(tags);
        });
    }

    @DeleteMapping("/{tagId}")
    public ResponseEntity<Tags> deleteTagById(@RequestHeader("Authorization") String token, @PathVariable int tagId){
        Observation observation = Observation.createNotStarted("DeleteTag", observationRegistry);
        return observation.observe(() -> {
            Tags tag = tagsService.deleteTagById(tagId, token);
            return ResponseEntity.status(HttpStatus.OK).body(tag);
        });
    }

    @PostMapping("/merge")
    public ResponseEntity<Tags> mergeTags(@RequestBody MergeDTO mergeTag){
        Observation observation = Observation.createNotStarted("MergeTags", observationRegistry);
        return observation.observe(() -> {
            Tags mergedTag = tagsService.mergeTags(mergeTag);
            return ResponseEntity.status(HttpStatus.OK).body(mergedTag);
        });
    }


}
