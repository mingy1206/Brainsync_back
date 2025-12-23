package com.brainsync.api.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brainsync.api.auth.dto.RefreshRequest;
import com.brainsync.api.auth.dto.TokenResponse;
import com.brainsync.api.auth.dto.UserLoginRequest;
import com.brainsync.api.auth.dto.UserRegisterRequest;
import com.brainsync.api.auth.dto.UserResponse;
import com.brainsync.domain.auth.entity.User;
import com.brainsync.domain.auth.service.AuthService;
import com.brainsync.global.response.ApiResponse;
import com.brainsync.global.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

	private final AuthService service;

	// 로그인
	@PostMapping("/login")
	public ApiResponse<TokenResponse> login(@Valid @RequestBody UserLoginRequest request) {
		TokenResponse tokens = service.login(request);
	    return ApiResponse.ok(tokens);

	}

	// 로그아웃 (Refresh Token 삭제 중심)
	@PostMapping("/logout")
	public ApiResponse<Void> logout(@RequestHeader("Authorization") String authHeader) {

		service.logout(authHeader);
		return ApiResponse.noContent();
	}

	// 회원가입 (비밀번호 해싱 적용 + 이메일 중복 체크)
	@PostMapping("/register")
	public ApiResponse<UserResponse> register(@Valid @RequestBody UserRegisterRequest request) {
		User saved = service.register(request);
		return ApiResponse.ok(UserResponse.of(saved));
	}

	// 내 정보 조회
	@GetMapping("/me")
	public ApiResponse<UserResponse> me() {
		Long userId = SecurityUtil.getCurrentUserId();
		User user = service.findById(userId);

		return ApiResponse.ok(UserResponse.of(user));
	}

	// 회원정보 수정 (이름 변경)
	@PostMapping("/update")
	public ApiResponse<UserResponse> update(@RequestBody UserRegisterRequest request) {
	    Long userId = SecurityUtil.getCurrentUserId();
	    User updated = service.update(userId, request);
	    return ApiResponse.ok(UserResponse.of(updated));
	}


	// Refresh Token으로 Access Token 재발급
	@PostMapping("/refresh")
	public ApiResponse<TokenResponse> refresh(@RequestBody RefreshRequest request) {
	    TokenResponse tokens = service.refresh(request);
	    return ApiResponse.ok(tokens);
	}
}