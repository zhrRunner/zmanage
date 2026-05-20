package wiki.zhr.zmanagebackend.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import wiki.zhr.zmanagebackend.dto.LoginRequest;
import wiki.zhr.zmanagebackend.service.AuthService;
import wiki.zhr.zmanagebackend.vo.ApiResponse;
import wiki.zhr.zmanagebackend.vo.LoginUserVO;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginUserVO> login(@RequestBody LoginRequest request, HttpSession session) {
        return ApiResponse.ok(authService.login(request, session));
    }

    @GetMapping("/me")
    public ApiResponse<LoginUserVO> me(HttpSession session) {
        return ApiResponse.ok(authService.current(session));
    }

    @PostMapping("/logout")
    public ApiResponse<Boolean> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.ok(true);
    }
}
