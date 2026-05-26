package in.lattice.baatcheet.story.service;
import java.util.Map;
public interface EmailService {
    String sendEmail(String toEmail, String subject, String body);
    String sendEmailAdmin(String toEmail, String subject, Map<String, Object> variables);
}
