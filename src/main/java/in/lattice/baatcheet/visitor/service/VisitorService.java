package in.lattice.baatcheet.visitor.service;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface VisitorService {
    ResponseEntity<Object> createVisitorId();
    ResponseEntity<Map<String, String>> updateLanguage(int visitorId, LanguageEnum newLanguage);
}
