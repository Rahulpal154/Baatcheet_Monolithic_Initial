package in.lattice.baatcheet.user.service.account;
import in.lattice.baatcheet.user.dto.accountDTO.AdminUserDetailDTO;
import in.lattice.baatcheet.user.dto.accountDTO.AuthorDetailDTO;
import in.lattice.baatcheet.user.dto.admin.UserListDTO;
import in.lattice.baatcheet.user.entity.UserEntity;

import java.util.List;
public interface AuthorDetailService {
    AdminUserDetailDTO userDetail(int userId);
    AuthorDetailDTO authorDetail(int authorId, String token);
    List<UserListDTO> getUserList() throws Exception;
}
