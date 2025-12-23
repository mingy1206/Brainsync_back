package com.brainsync.global.exception;

public class EmailExistException extends RuntimeException{
	public EmailExistException(String message) {
        super(message);
    }
}
