package in.lattice.baatcheet.story.service.filter;
import in.lattice.baatcheet.story.dto.filter.FilterDTO;
import in.lattice.baatcheet.story.dto.filter.FilterPayloadDTO;
import in.lattice.baatcheet.story.dto.filter.TriggerListDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import java.util.List;
public interface FilterService {
    List<TriggerListDTO> triggers(int userId);
    ResponseEntity<FilterDTO> getFilteredStory(String token, FilterPayloadDTO filterPayload, int pageIndex, HttpServletRequest request, Integer visitorId);
}
