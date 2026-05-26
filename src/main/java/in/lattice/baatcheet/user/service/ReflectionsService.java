package in.lattice.baatcheet.user.service;
import in.lattice.baatcheet.user.dto.ReflectionDTO;
import in.lattice.baatcheet.user.entity.StoryBasedReflections;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
public interface ReflectionsService {
    ReflectionDTO addReflections(ReflectionDTO reflections, int storyId, String token, HttpServletRequest request);
    List<ReflectionDTO> getReflections(int userId, int storyId, String token);
    StoryBasedReflections findById(int id);
}
