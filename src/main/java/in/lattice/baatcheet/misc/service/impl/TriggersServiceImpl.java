package in.lattice.baatcheet.misc.service.impl;

import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.misc.constants.Constants;
import in.lattice.baatcheet.misc.dto.*;
import in.lattice.baatcheet.misc.entity.Triggers;
import in.lattice.baatcheet.misc.repository.TriggersRepository;
import in.lattice.baatcheet.misc.service.TriggersService;
import in.lattice.baatcheet.story.dto.StoryMetaDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import in.lattice.baatcheet.story.service.StoryService;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TriggersServiceImpl implements TriggersService {

    private final TriggersRepository triggersRepository;
    private final StoryService storyService;

    public TriggersServiceImpl(TriggersRepository triggersRepository, StoryService storyService) {
        this.triggersRepository = triggersRepository;
        this.storyService = storyService;
    }

    @Override
    public List<Triggers> getAllActiveAndInactiveTriggers() {
        return triggersRepository.findAll();
    }

    @Override
    public Triggers addTriggers(TriggersDTO triggersDTO) {
        Triggers trigger = Triggers.builder().triggerId(triggersDTO.getTriggerId())
                .triggerName(triggersDTO.getTriggerName()).triggerNameHi(triggersDTO.getTriggerNameHi()).build();
        return triggersRepository.save(trigger);

    }

    @Override
    public Triggers getTrigger(int id) {
        return this.triggersRepository.findById(id).orElseThrow(()->new ResourceNotFoundException(Constants.TRIGGER_DOES_NOT_EXIST));
    }

    @Override
    public Triggers updateTrigger(TriggersDTO triggersDTO, Integer id) {
        Triggers trigger = triggersRepository.findById(id).orElseThrow(()->new ResourceNotFoundException(Constants.TRIGGER_DOES_NOT_EXIST));
        if (trigger!=null) {
            trigger.setTriggerName(triggersDTO.getTriggerName());
            trigger.setTriggerNameHi(triggersDTO.getTriggerNameHi());
            triggersRepository.save(trigger);
        }
        return trigger;
    }

    @Override
    public ResponseEntity<ApiResponse> activateOrDeactivate(int id, boolean value) {
        Triggers trigger = triggersRepository.findById(id).orElse(null);
        if (trigger==null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Trigger not found"));
        }
        trigger.setIsActive(value);
        triggersRepository.save(trigger);
        if (!value)
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse("trigger deactivated"));
        else
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse("trigger Activated"));
    }


    @Override
    public List<Triggers> getAllActiveTriggers() {
        return triggersRepository.findAllByIsActive(true);
    }

    @Override
    public List<TriggerListDTO> getTriggersForAdmin(String token) {
        List<Triggers> triggers = triggersRepository.findAllByIsActive(true);
        List<TriggerListDTO> triggerList = new ArrayList<>();

        List<StoryMetaDTO> storyList = storyService.getStoryMetaList(token);

        if (storyList!=null && !storyList.isEmpty()) {
            for (Triggers trigger :triggers){
                List<StoryResponse> stories = getStoriesByTriggerId(trigger.getTriggerId(),storyList);
                triggerList.add(TriggerListDTO.builder().triggerId(trigger.getTriggerId()).triggerName(trigger.getTriggerName())
                        .triggerNameHi(trigger.getTriggerNameHi()).storyCount(stories.size()).stories(stories).build());
            }
        }
        return triggerList;
    }

    @Override
    @Transactional
    public Triggers deleteTriggerById(int triggerId, String token) {
        Triggers trigger = triggersRepository.findById(triggerId).orElseThrow(()->new ResourceNotFoundException(Constants.TRIGGER_DOES_NOT_EXIST));

        List<StoryMetaDTO> storyList = storyService.getStoryMetaList(token);

        if (storyList!=null && !storyList.isEmpty()){
            List<StoryResponse> storyListByTag = getStoriesByTriggerId(triggerId,storyList);
            if (!storyListByTag.isEmpty()){
                throw new InvalidInputException("Trigger cannot be deleted");
            }
        }
        triggersRepository.delete(trigger);
        return trigger;
    }

    @Override
    public Triggers mergeTriggers(MergeDTO mergeDTO) {
        if (mergeDTO.getTriggersToMerge()==null){
            throw new InvalidInputException("Please provide triggers");
        }
        if (mergeDTO.getNewTriggerName()==null){
            throw new InvalidInputException("Provide new triggerName");
        }
        if (mergeDTO.getNewTriggerNameHi()==null){
            throw new InvalidInputException("Provide new triggerName");
        }

        //check if trigger exists
        List<Triggers> triggersList = mergeDTO.getTriggersToMerge().stream().map( triggerId ->
                triggersRepository.findById(triggerId).orElseThrow(()-> new ResourceNotFoundException(Constants.TRIGGER_DOES_NOT_EXIST))).toList();
        Triggers newTrigger = triggersRepository.save(Triggers.builder().triggerName(mergeDTO.getNewTriggerName())
                .triggerNameHi(mergeDTO.getNewTriggerNameHi()).build());

        //gets storyId list for the triggerIds
        List<Integer> storyIdList = triggersRepository.findStoryWithTriggerIds(mergeDTO.getTriggersToMerge());

        //removes the old triggers from stories
        AtomicInteger max = new AtomicInteger(triggersRepository.findMaxId());
        storyIdList.forEach(storyId -> triggersRepository.removeTriggersFromStory(storyId,mergeDTO.getTriggersToMerge()));

        //insert newly created trigger into stories of old triggers
        storyIdList.forEach(storyId -> triggersRepository.insertTriggerIntoStory(max.incrementAndGet(),newTrigger.getTriggerId(),storyId));

        // set trigger inactive
        for (Triggers trigger : triggersList){
            trigger.setIsActive(false);
            triggersRepository.save(trigger);
        }
        return newTrigger;
    }

    private List<StoryResponse> getStoriesByTriggerId(int triggerId,List<StoryMetaDTO> list){
        List<StoryResponse> stories = new ArrayList<>();
        if (!list.isEmpty()){
            for (StoryMetaDTO storyMetaDTO : list){
                if (storyMetaDTO.getTriggers()!=null) {
                    Optional<TriggerDTO> tag = storyMetaDTO.getTriggers().stream().filter(triggersDTO -> triggersDTO.getTriggerId() == triggerId).findFirst();
                    if (tag.isPresent()) {
                        stories.add(StoryResponse.builder().storyId(storyMetaDTO.getStoryId()).storyTitle(storyMetaDTO.getStoryTitle()).build());
                    }
                }
            }
        }
        return stories;
    }

}
