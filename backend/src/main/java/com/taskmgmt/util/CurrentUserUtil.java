package com.taskmgmt.util;

import com.taskmgmt.security.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class CurrentUserUtil {

    private final JwtTokenUtil jwtTokenUtil;

    public Long getCurrentUserId() {
        HttpServletRequest request = getCurrentRequest();
        String token = extractToken(request);
        if (token != null) {
            return jwtTokenUtil.extractUserId(token);
        }
        return null;
    }

    public String getCurrentRole() {
        HttpServletRequest request = getCurrentRequest();
        String token = extractToken(request);
        if (token != null) {
            return jwtTokenUtil.extractRole(token);
        }
        return null;
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new RuntimeException("无法获取当前请求");
        }
        return attributes.getRequest();
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
