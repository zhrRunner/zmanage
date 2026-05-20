package wiki.zhr.zmanagebackend.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginUserVO {
    private Long id;
    private String username;
    private String displayName;
}
