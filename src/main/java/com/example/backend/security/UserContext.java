package com.example.backend.security;
import com.example.backend.exception.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
public class UserContext {
    public static LoginUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser loginUser)) {
            throw new BizException(401, "用户未登录");
        }
        return loginUser;
    }
    public static Long getUserId() {
        return getCurrentUser().userId();
    }
    public static String getRole() {
        return getCurrentUser().role();
    }
}