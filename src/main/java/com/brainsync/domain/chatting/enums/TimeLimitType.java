package com.brainsync.domain.chatting.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimeLimitType {
    TEN_MIN("10"),
    THIRTY_MIN("30"),
    SIXTY_MIN("60");

    private final String value; // DB에 저장될 문자열 값
}
