package in.lattice.baatcheet.visitor.dto;

import in.lattice.baatcheet.user.enums.LanguageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VisitorDTO {

    private int visitorId;
    private LanguageEnum languageEnum;

}
