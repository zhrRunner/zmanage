package wiki.zhr.zmanagebackend.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import wiki.zhr.zmanagebackend.dto.LoginRequest;
import wiki.zhr.zmanagebackend.entity.User;
import wiki.zhr.zmanagebackend.mapper.UserMapper;
import wiki.zhr.zmanagebackend.vo.LoginUserVO;

@Service
@RequiredArgsConstructor
public class AuthService {
    public static final String LOGIN_USER = "LOGIN_USER";
    private final UserMapper userMapper;

    public LoginUserVO login(LoginRequest request, HttpSession session) {
        if (request.getUsername() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("请输入账号和密码");
        }
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("账号或密码不正确");
        }
        LoginUserVO vo = new LoginUserVO(user.getId(), user.getUsername(), user.getDisplayName());
        session.setAttribute(LOGIN_USER, vo);
        return vo;
    }

    public LoginUserVO current(HttpSession session) {
        Object user = session.getAttribute(LOGIN_USER);
        return user instanceof LoginUserVO ? (LoginUserVO) user : null;
    }
}
