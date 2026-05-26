package in.lattice.baatcheet.story.service;
import in.lattice.baatcheet.author.entity.Community;
import in.lattice.baatcheet.user.entity.CommunityUserMapping;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
public interface NotificationService {
    void sendNotification(String submissionType, String recipient, boolean isVisitor, long recipientMobile, String name);
    void sendAdminNotification(String submissionType, String recipient, boolean isVisitor, long recipientMobile,
                               String storyTitle, String authorName, int authorAge, List<CommunityUserMapping> authorCommunity,
                               String authorEmail, long authorPhoneNumber);
}
