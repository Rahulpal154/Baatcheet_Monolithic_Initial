package in.lattice.baatcheet.misc.dto;

import lombok.Data;
import lombok.*;
@Data
public class MediaLinksDTO {
    @Getter
    @Setter
    private String linkText;
    @Getter
    @Setter
    private String linkUrl;
}
