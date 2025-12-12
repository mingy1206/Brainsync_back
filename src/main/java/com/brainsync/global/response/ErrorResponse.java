package com.brainsync.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse extends BaseResponse {

    private final String code;
    private final String message;
    private final List<String> details;

    private ErrorResponse(String code, String message, List<String> details) {
        super(false);
        this.code = code;
        this.message = message;
        this.details = details;
    }

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, null);
    }

    public static ErrorResponse of(String code, String message, List<String> details) {
        return new ErrorResponse(code, message, details);
    }
}

