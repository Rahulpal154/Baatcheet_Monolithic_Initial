package in.lattice.baatcheet.misc.service.impl;

import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.misc.constants.Constants;
import in.lattice.baatcheet.misc.dto.*;
import in.lattice.baatcheet.misc.entity.Tags;
import in.lattice.baatcheet.misc.repository.TagRepository;
import in.lattice.baatcheet.misc.service.TagsService;
import in.lattice.baatcheet.story.dto.StoryMetaDTO;
import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.service.StoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TagsServiceImpl implements TagsService {
    @Autowired
    @Lazy
    private StoryService storyService;
    @Autowired
    private TagRepository tagRepository;
    @Override
    public List<Tags> getAllTags() {
        return tagRepository.findAll();
    }

    @Override
    public Tags addTags(TagsDTO tagsDTO) {
        Tags tags =  Tags.builder().tagName(tagsDTO.getTagName()).tagNameHi(tagsDTO.getTagNameHi()).build();
        return this.tagRepository.save(tags);

    }

    @Override
    public Tags getTag(int id) {
        return this.tagRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException(Constants.TAG_DOES_NOT_EXIT));
    }

    @Override
    public Tags updateTag(TagsDTO tagsDTO, int id) {
        Tags tags = tagRepository.findById(id).orElse(null);
        if (tags!=null) {
            tags.setTagName(tagsDTO.getTagName());
            tags.setTagNameHi(tagsDTO.getTagNameHi());
            tagRepository.save(tags);
        }
        return tags;
    }
    @Override
    public ResponseEntity<ApiResponse> activateOrDeactivate(int id, boolean value) {
        Tags tag = tagRepository.findById(id).orElse(null);
        if (tag==null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Tag not found"));
        }
        tag.setIsActive(value);
        tagRepository.save(tag);
        if (value)
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse("Tag deactivated"));
        else
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse("Tag activated"));
    }

    @Override
    public List<Tags> getAllActiveTags() {
        return tagRepository.findAllByIsActive(true);
    }

    @Override
    public List<TagListDTO> getTagsForAdmin(String token) {
        List<Tags> tags = tagRepository.findAllByIsActive(true);
        List<TagListDTO> tagList = new ArrayList<>();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        HttpEntity<String> httpEntity = new HttpEntity<>(headers);

        List<StoryMetaDTO> storyList = storyService.getStoryMetaList(token);

        if (storyList!=null && !storyList.isEmpty()) {

            for (Tags tag :tags){
                List<StoryResponse> stories = getStoriesByTagId(tag.getTagId(),storyList);
                tagList.add(TagListDTO.builder().tagId(tag.getTagId()).tagName(tag.getTagName()).tagNameHi(tag.getTagNameHi())
                        .storyCount(stories.size()).stories(stories).build());
            }
        }
        return tagList;
    }

    @Override
    @Transactional
    public Tags deleteTagById(int tagId, String token) {
        Tags tag = tagRepository.findById(tagId).orElseThrow(()->new ResourceNotFoundException(Constants.TAG_DOES_NOT_EXIT));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        HttpEntity<String> httpEntity = new HttpEntity<>(headers);

        List<StoryMetaDTO> storyList = storyService.getStoryMetaList(token);

        if (storyList!=null && !storyList.isEmpty()){
           List<StoryResponse> storyListByTag = getStoriesByTagId(tagId,storyList);
            if (!storyListByTag.isEmpty()){
                throw new InvalidInputException("Tag cannot be deleted");
            }
        }
        tagRepository.delete(tag);
        return tag;
    }

    @Override
    @Transactional
    public Tags mergeTags(MergeDTO mergeTag) {
        if (mergeTag.getTagsToMerge()==null){
            throw new InvalidInputException("Please provide tags");
        }
        if (mergeTag.getNewTagName()==null){
            throw new InvalidInputException("Provide new tagName");
        }
        if (mergeTag.getNewTagNameHi()==null){
            throw new InvalidInputException("Provide new tagName for Hindi");
        }
        //check if tag exists
        List<Tags> tagList = mergeTag.getTagsToMerge().stream().map( tagId ->
                tagRepository.findById(tagId).orElseThrow(()-> new ResourceNotFoundException(Constants.TAG_DOES_NOT_EXIT))).toList();
        Tags newTag = tagRepository.save(Tags.builder().tagName(mergeTag.getNewTagName()).tagNameHi(mergeTag.getNewTagNameHi()).build());

        //gets storyId list for the tagIds
        List<Integer> storyIdList = tagRepository.findStoryWithTagIds(mergeTag.getTagsToMerge());

        //removes the old tags from stories
        AtomicInteger max = new AtomicInteger(tagRepository.findMaxId());
        storyIdList.forEach(storyId -> tagRepository.removeTagsFromStory(storyId,mergeTag.getTagsToMerge()));

        //insert newly created tag into stories of old tags
        storyIdList.forEach(storyId -> tagRepository.insertTagIntoStory(max.incrementAndGet(),newTag.getTagId(),storyId));

        // set tag inactive
        for (Tags tag : tagList){
            tag.setIsActive(false);
            tagRepository.save(tag);
        }

        return newTag;
    }

    private List<StoryResponse> getStoriesByTagId(int tagId,List<StoryMetaDTO> list){
        List<StoryResponse> stories = new ArrayList<>();
        if (!list.isEmpty()){
            for (StoryMetaDTO storyMetaDTO : list){
                if (storyMetaDTO.getTags()!=null) {
                    Optional<TagDTO> tag = storyMetaDTO.getTags().stream().filter(tagsDTO -> tagsDTO.getTagId() == tagId).findFirst();
                    if (tag.isPresent()) {
                        stories.add(StoryResponse.builder().storyId(storyMetaDTO.getStoryId()).storyTitle(storyMetaDTO.getStoryTitle()).build());
                    }
                }
            }
        }
        return stories;
    }

}
