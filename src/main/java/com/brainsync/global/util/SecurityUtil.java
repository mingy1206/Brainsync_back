package com.brainsync.global.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
public class SecurityUtil {

    /**
     * 현재 인증된 사용자의 ID를 반환합니다.
     * @return 사용자 ID (Long)
     * @throws IllegalStateException 인증되지 않은 사용자인 경우
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        log.debug("Authentication: {}", authentication);

        if (authentication == null) {
            log.warn("Authentication is null");
            throw new IllegalStateException("인증되지 않은 사용자입니다.");
        }

        if (!authentication.isAuthenticated()) {
            log.warn("Authentication is not authenticated");
            throw new IllegalStateException("인증되지 않은 사용자입니다.");
        }

        Object principal = authentication.getPrincipal();
        log.debug("Principal type: {}, value: {}", principal.getClass().getName(), principal);

        if (principal.equals("anonymousUser")) {
            log.warn("Anonymous user");
            throw new IllegalStateException("인증되지 않은 사용자입니다.");
        }

        if (principal instanceof Long) {
            return (Long) principal;
        }

        // String으로 저장된 경우 Long으로 변환 시도
        if (principal instanceof String) {
            try {
                return Long.valueOf((String) principal);
            } catch (NumberFormatException e) {
                log.error("Failed to parse principal as Long: {}", principal);
                throw new IllegalStateException("유효하지 않은 인증 정보입니다.");
            }
        }

        log.error("Principal is not Long or String: {}", principal.getClass().getName());
        throw new IllegalStateException("유효하지 않은 인증 정보입니다. Principal type: " + principal.getClass().getName());
    }

    /**
     * 사용자가 인증되어 있는지 확인합니다.
     * @return 인증 여부
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
               authentication.isAuthenticated() &&
               !authentication.getPrincipal().equals("anonymousUser");
    }
}

