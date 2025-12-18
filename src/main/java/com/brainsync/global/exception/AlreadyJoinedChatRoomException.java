package com.brainsync.global.exception;

public class AlreadyJoinedChatRoomException extends RuntimeException {
    public AlreadyJoinedChatRoomException(String message) {
        super(message);
    }
}

