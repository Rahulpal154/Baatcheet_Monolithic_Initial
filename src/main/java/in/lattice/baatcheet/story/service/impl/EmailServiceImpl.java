package in.lattice.baatcheet.story.service.impl;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import in.lattice.baatcheet.story.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.sendgrid.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
@Service
public class EmailServiceImpl implements EmailService {
    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;
    private static final Logger smsLogger = LoggerFactory.getLogger(EmailServiceImpl.class);
    @Override
    public String sendEmail(String toEmail, String subject, String body) {
        Email from = new Email("nishita@thelattice.in"); // Use a verified email address
        Email to = new Email(toEmail);
        Content content = new Content("text/html", body);
        Mail mail = new Mail(from, subject, to, content);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);
            smsLogger.info("Email sent with status code: {} and Response body: {}", response.getStatusCode(), response.getBody());
            return "Email sent with status code: " + response.getStatusCode();
        } catch (IOException ex) {
            smsLogger.error("Email not sent because of this Error: {}", ex.getMessage());
            return "Error while sending email: " + ex.getMessage();
        }
    }
    @Override
    public String sendEmailAdmin(String toEmail, String subject, Map<String, Object> authorDetail) {
        String htmlTemplate = loadHtmlTemplate();
        String populatedHtml = populateTemplate(htmlTemplate, authorDetail);

        Email from = new Email("nishita@thelattice.in");
        Email to = new Email(toEmail);
        Content content = new Content("text/html", populatedHtml);
        Mail mail = new Mail(from, subject, to, content);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);
            smsLogger.info("Email sent with status code: {}. Response body: {}", response.getStatusCode(), response.getBody());
            return "Email sent with status code: " + response.getStatusCode();
        } catch (IOException ex) {
            smsLogger.error("Email not sent because of this error: {}", ex.getMessage());
            return "Error while sending email: " + ex.getMessage();
        }
    }
    private String loadHtmlTemplate() {
        String resourcePath = "templates/email-template.html";
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath);
            assert inputStream != null;
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Error loading email template: " + "email-template.html", e);
        }
    }
    private String populateTemplate(String template, Map<String, Object> placeholders) {
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            String value = (entry.getValue() != null) ? entry.getValue().toString() : "";
            template = template.replace("${" + entry.getKey() + "}", value);
        }
        return template;
    }

}
