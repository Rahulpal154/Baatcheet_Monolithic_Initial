package in.lattice.baatcheet.visitor.service.impl;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.misc.service.impl.MediaServiceImpl;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.visitor.entity.Visitor;
import in.lattice.baatcheet.visitor.repository.VisitorRepository;
import in.lattice.baatcheet.visitor.service.VisitorService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

import static in.lattice.baatcheet.constants.ErrorMessage.*;

@Service
public class VisitorServiceImpl implements VisitorService {
    private final VisitorRepository visitorRepository;
    private static final Logger logger = LoggerFactory.getLogger(VisitorServiceImpl.class);
    public VisitorServiceImpl(VisitorRepository visitorRepository) {
        this.visitorRepository = visitorRepository;
    }
    @Override
    public ResponseEntity<Object> createVisitorId(){
        Map<String, Object> map = new HashMap<>();
        try {
            String visitorId = UUID.randomUUID().toString();
            Visitor visitor = new Visitor();
            visitor.setVisitorId(visitorId);
            visitor.setLanguageEnum(LanguageEnum.ENGLISH);
            visitorRepository.save(visitor);
            map.put("id", visitor.getId());
            map.put("visitorId", visitor.getVisitorId());
            map.put("preferred_language",visitor.getLanguageEnum().ordinal());
            map.put(ErrorMessage.MESSAGE_VAR, "Visitor id successfully created");
            return ResponseEntity.status(HttpStatus.CREATED).body(map);
        }catch (Exception e){
            map.put(ErrorMessage.MESSAGE_VAR, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
        }
    }
    @Scheduled(cron = "0 0 0 * * ?")
    public void deleteInactiveVisitors() {
        LocalDate cutoffDate = LocalDate.now().minusDays(3);
        List<Visitor> inactiveVisitors = visitorRepository.findInactiveVisitors(cutoffDate);
        for (Visitor visitor : inactiveVisitors) {
            deleteVisitorById(visitor.getId());
            logger.info("Visitor deleted with id :{}",visitor.getId());
        }
    }
    public ResponseEntity<Object> deleteVisitorById(int visitorId) {
        Map<String, Object> map = new HashMap<>();
        try {
            Optional<Visitor> visitorOptional = visitorRepository.findById(visitorId);
            if (visitorOptional.isPresent()) {
                Optional<List<Object>> availableTriggers = visitorRepository.checkAvailableTriggerForVisitor(visitorOptional.get().getVisitorId());
                availableTriggers.ifPresent(triggersArray ->
                        Arrays.stream(new Object[]{triggersArray})
                                .filter(Object[].class::isInstance)
                                .map(Object[].class::cast)
                                .filter(triggerArray -> triggerArray.length > 1)
                                .forEach(triggerArray -> {
                                    Object valueAtIndex1 = triggerArray[1];
                                    visitorRepository.deleteTriggerUsingVisitorId(visitorOptional.get().getVisitorId(), (Integer) valueAtIndex1);
                                })
                );
                Optional<List<Object>> availableStory = visitorRepository.checkAvailableStoryForVisitor(visitorOptional.get().getVisitorId());
                availableStory.ifPresent(storiesArray ->
                            Arrays.stream(new Object[]{storiesArray})
                                    .filter(Object[].class::isInstance)
                                    .map(Object[].class::cast)
                                    .filter(storyArray -> storyArray.length > 1)
                                    .forEach(triggerArray -> {
                                        Object valueAtIndex1 = triggerArray[1];
                                        visitorRepository.deleteMarkAsReadForVisitor(visitorOptional.get().getVisitorId(), (Integer) valueAtIndex1);
                                    })
                    );
                visitorRepository.delete(visitorOptional.get());
                map.put(ErrorMessage.MESSAGE_VAR, "Visitor successfully deleted");
                return ResponseEntity.status(HttpStatus.OK).body(map);
            } else {
                map.put("Error", "Visitor not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
            }
        } catch (Exception e) {
            map.put("Error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
        }
    }

    @Override
    public ResponseEntity<Map<String, String>> updateLanguage(int visitorId, LanguageEnum newLanguage) {

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new EntityNotFoundException(VISITOR_NOT_FOUND_EXCEPTION + visitorId));
        // Update the status field
        visitor.setLanguageEnum(newLanguage);
        // Save the updated submission
        visitorRepository.save(visitor);

        Map<String, String> response = new HashMap<>();
        response.put(MESSAGE_VAR, "Language updated successfully to "+visitor.getLanguageEnum());

        return ResponseEntity.ok().body(response);

    }


}
