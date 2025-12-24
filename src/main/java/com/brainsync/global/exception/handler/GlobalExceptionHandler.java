package com.brainsync.global.exception.handler;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.brainsync.global.exception.AlreadyJoinedChatRoomException;
import com.brainsync.global.exception.ChatRoomNotStartedException;
import com.brainsync.global.exception.EmailExistException;
import com.brainsync.global.exception.EntityNotFoundException;
import com.brainsync.global.exception.ExceptionCode;
import com.brainsync.global.exception.InvalidPasswordException;
import com.brainsync.global.exception.InvalidRefreshTokenException;
import com.brainsync.global.exception.InvalidTokenException;
import com.brainsync.global.exception.PasswordTooShortException;
import com.brainsync.global.exception.UserNotFoundException;
import com.brainsync.global.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 채팅방 시작 전 접근 예외
     */
    @ExceptionHandler(ChatRoomNotStartedException.class)
    public ResponseEntity<ErrorResponse> handleChatRoomNotStartedException(
            ChatRoomNotStartedException exception,
            HttpServletRequest request) {
        log.info("ChatRoomNotStartedException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(ExceptionCode.CHAT_ROOM_NOT_STARTED.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.CHAT_ROOM_NOT_STARTED.getCode(),
                        ExceptionCode.CHAT_ROOM_NOT_STARTED.getMessage(),
                        List.of(exception.getMessage())
                ));
    }

    /**
     * 이미 참여 중인 채팅방 예외
     */
    @ExceptionHandler(AlreadyJoinedChatRoomException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyJoinedChatRoomException(
            AlreadyJoinedChatRoomException exception,
            HttpServletRequest request) {
        log.info("AlreadyJoinedChatRoomException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(ExceptionCode.ALREADY_JOINED_CHAT_ROOM.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.ALREADY_JOINED_CHAT_ROOM.getCode(),
                        ExceptionCode.ALREADY_JOINED_CHAT_ROOM.getMessage(),
                        List.of(exception.getMessage())
                ));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(
            EntityNotFoundException exception,
            HttpServletRequest request) {
        log.info("EntityNotFoundException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(ExceptionCode.RESOURCE_NOT_FOUND.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.RESOURCE_NOT_FOUND.getCode(),
                        ExceptionCode.RESOURCE_NOT_FOUND.getMessage(),
                        List.of(exception.getMessage())));
    }

    /**
     * IllegalArgumentException 처리 (리소스 없음)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException exception,
            HttpServletRequest request) {
        log.info("IllegalArgumentException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(ExceptionCode.INVALID_REQUEST.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.INVALID_REQUEST.getCode(),
                        ExceptionCode.INVALID_REQUEST.getMessage(),
                        List.of(exception.getMessage())
                ));
    }

    /**
     * IllegalStateException 처리 (인증 오류 등)
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(
            IllegalStateException exception,
            HttpServletRequest request) {
        log.info("IllegalStateException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());

        // 인증 관련 오류인 경우 UNAUTHORIZED 반환
        if (exception.getMessage().contains("인증")) {
            return ResponseEntity.status(ExceptionCode.UNAUTHORIZED_EXCEPTION.getStatus())
                    .body(ErrorResponse.of(
                            ExceptionCode.UNAUTHORIZED_EXCEPTION.getCode(),
                            ExceptionCode.UNAUTHORIZED_EXCEPTION.getMessage(),
                            List.of(exception.getMessage())
                    ));
        }

        return ResponseEntity.status(ExceptionCode.INVALID_REQUEST.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.INVALID_REQUEST.getCode(),
                        ExceptionCode.INVALID_REQUEST.getMessage(),
                        List.of(exception.getMessage())
                ));
    }

    /**
     * Validation 예외 처리 (@Valid)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
    	// 첫 번째 필드 에러 메시지 가져오기
        String errorMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("입력값 검증에 실패했습니다.");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("VALIDATION_FAILED", errorMessage));

    }
    
    @ExceptionHandler(EmailExistException.class)
    public ResponseEntity<ErrorResponse> handleEmailExistException(
    		EmailExistException exception,
            HttpServletRequest request) {
        log.info("EmailExistException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(
                        "DUPLICATE_EMAIL",
                        exception.getMessage()
                ));
    }
    
    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPasswordException(
            InvalidPasswordException exception,
            HttpServletRequest request) {
        log.info("InvalidPasswordException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("INVALID_PASSWORD", exception.getMessage()));
    }
    
    @ExceptionHandler(PasswordTooShortException.class)
    public ResponseEntity<ErrorResponse> handlePasswordTooShortException(
            PasswordTooShortException exception,
            HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("PASSWORD_TOO_SHORT", exception.getMessage()));
    }
    
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTokenException(
            InvalidTokenException exception,
            HttpServletRequest request) {
        log.info("InvalidTokenException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("INVALID_TOKEN", exception.getMessage()));
    }
    
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(
            UserNotFoundException exception,
            HttpServletRequest request) {
        log.info("UserNotFoundException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("USER_NOT_FOUND", exception.getMessage()));
    }
    
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRefreshTokenException(
            InvalidRefreshTokenException exception,
            HttpServletRequest request) {
        log.info("InvalidRefreshTokenException 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.of("INVALID_REFRESH_TOKEN", exception.getMessage()));
    }
    

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception exception,
            HttpServletRequest request) {
        log.error("Exception 발생: {}, URI: {}", exception.getMessage(), request.getRequestURI(), exception);
        return ResponseEntity.status(ExceptionCode.INTERNAL_SERVER_ERROR.getStatus())
                .body(ErrorResponse.of(
                        ExceptionCode.INTERNAL_SERVER_ERROR.getCode(),
                        ExceptionCode.INTERNAL_SERVER_ERROR.getMessage(),
                        List.of(exception.getMessage())
                ));
    }
}

