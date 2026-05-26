package in.lattice.baatcheet.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EditorRequestDto {

    private String editorFullName;
    private String editorEmail;

}
