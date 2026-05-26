package in.lattice.baatcheet.story.service.impl;
import in.lattice.baatcheet.author.entity.Community;
import in.lattice.baatcheet.story.service.EmailService;
import in.lattice.baatcheet.story.service.NotificationService;
import in.lattice.baatcheet.story.service.SmsService;
import in.lattice.baatcheet.user.entity.CommunityUserMapping;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class NotificationServiceImpl implements NotificationService {
    private final EmailService emailService;
    public NotificationServiceImpl(EmailService emailService){
        this.emailService = emailService;
    }
    @Override
    public void sendNotification(String submissionType, String recipient, boolean isVisitor, long recipientMobile, String name) {
        try {
            String userMessage = "<p>Dear <strong>" + name + ",</strong></p>" +
                    "<p>Thank you for trusting the It’s Ok To Talk platform with your story. Your courage in sharing means the world to us and helps foster a community of connection and support.</p>" +
                    "<p>We’re excited to confirm that we’ve received your submission! Here’s what happens next:</p>" +
                    "<ul>" +
                    "<li><strong>Review:</strong> Our team will review your story to ensure it aligns with our community guidelines.</li>" +
                    "<li><strong>Editing (if needed and with your permission):</strong> If any edits are necessary, we’ll reach out to you for collaboration.</li>" +
                    "<li><strong>Translation and audio conversion:</strong> Once edited, we’ll translate your story to English/Hindi as needed and create audio versions of both.</li>" +
                    "<li><strong>Publishing timeline:</strong> Your story will be published on our platform within 2–3 weeks from finalization.</li>" +
                    "</ul>" +
                    "<p>We’ll notify you as soon as your story is online.</p>" +
                    "<p>If you have any questions, don’t hesitate to reach out to us at <a href='mailto:stories@itsoktotalk.in'>stories@itsoktotalk.in</a> and a member of our team will get back to you.</p>" +
                    "<p>Thank you for being part of this movement. Together, we’re breaking the silence and spreading the message that <strong>#ItsOkBaatKaro</strong>.</p>" +
                    "<p>Warm regards,<br>The It’s Ok To Talk Team</p>";
            // Notify Submitter
            if (submissionType.equals("EMAIL")) {
                emailService.sendEmail(recipient, "Thank you for sharing your story with us!", userMessage);
            } else {
                throw new IllegalArgumentException("Invalid submission type");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    @Override
    public void sendAdminNotification(String submissionType, String recipient, boolean isVisitor, long recipientMobile,
                                      String storyTitle, String authorName, int authorAge, List<CommunityUserMapping> authorCommunity,
                                      String authorEmail, long authorPhoneNumber) {
        try {
            String adminEmail = "nishita@thelattice.in";
            String adminSubject = "New story submission on It’s Ok To Talk: " + storyTitle;
            String community = authorCommunity.isEmpty() ? "" : authorCommunity.get(0).getCommunityId().toString();
            Map<String, Object> authorDetail = new HashMap<>();
            authorDetail.put("title", storyTitle);
            authorDetail.put("name", authorName);
            authorDetail.put("age", authorAge);
            authorDetail.put("community", community);
            authorDetail.put("email", recipient);
            authorDetail.put("phoneNumber", authorPhoneNumber);

            // Send email to admin
            emailService.sendEmailAdmin(adminEmail, adminSubject, authorDetail);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
