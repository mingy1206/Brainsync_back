package com.brainsync.domain.chatting.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ChatRoomStateType {
    WAITING("WAITING"),     // 대기 중
    PROGRESS("PROGRESS"),  // 진행 중
    DONE("DONE");          // 완료됨

    private final String value; // DB 저장용 값
}
