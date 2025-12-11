package com.brainsync.api.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserLoginRequest(
		@Schema(description = "사용자 이메일", example = "minsu@example.com")
		@Email(message = "이메일 형식이 아닙니다.") 
		@NotBlank(message = "이메일은 필수입니다.")
		String email,

		@Schema(description = "사용자 비밀번호", example = "password123")
		@NotBlank(message = "비밀번호는 필수입니다.")
		String password) {
}