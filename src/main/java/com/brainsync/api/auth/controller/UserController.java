package com.brainsync.api.auth.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
import com.brainsync.global.security.JwtTokenProvider;
import com.brainsync.global.util.SecurityUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

	private final AuthService service;
	private final JwtTokenProvider jwtTokenProvider;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	// 로그인
	@PostMapping("/login")
	public ApiResponse<TokenResponse> login(@Valid @RequestBody UserLoginRequest request) {
		User user = service.login(request.email());
		if (user == null) {
			throw new RuntimeException("사용자를 찾을 수 없습니다.");
		}

		// 입력한 비밀번호와 DB 해시 비교
		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new RuntimeException("비밀번호가 일치하지 않습니다.");
		}

		String accessToken = jwtTokenProvider.createAccessToken(user.getId());
		String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());
		service.storeRefreshToken(user.getId(), refreshToken);

		return ApiResponse.ok(new TokenResponse(accessToken, refreshToken));
	}

	// 로그아웃 (Refresh Token 삭제 중심)
	@PostMapping("/logout")
	public ApiResponse<Void> logout(@RequestHeader("Authorization") String authHeader) {
		String token = authHeader.replace("Bearer ", "");
		if (!jwtTokenProvider.validateToken(token)) {
			throw new RuntimeException("Access Token이 유효하지 않습니다.");
		}

		Long userId = jwtTokenProvider.getUserIdFromToken(token);
		service.deleteRefreshToken(userId);

		return ApiResponse.noContent();
	}

	// 회원가입 (비밀번호 해싱 적용 + 이메일 중복 체크)
	@PostMapping("/register")
	public ApiResponse<UserResponse> register(@Valid @RequestBody UserRegisterRequest request) {
		// 이메일 중복 확인
		if (service.existsByEmail(request.email())) {
			throw new RuntimeException("중복된 이메일입니다.");
		}

		String encodedPassword = passwordEncoder.encode(request.password());

		User newUser = User.builder().name(request.name()).email(request.email()).password(encodedPassword).build();

		User saved = service.register(newUser);
		return ApiResponse.ok(UserResponse.of(saved));
	}

	// 내 정보 조회
	@GetMapping("/me")
	public ApiResponse<UserResponse> me() {
		Long userId = SecurityUtil.getCurrentUserId();
		User user = service.findById(userId);
		if (user == null)
			throw new RuntimeException("사용자를 찾을 수 없습니다.");

		return ApiResponse.ok(UserResponse.of(user));
	}

	// 회원정보 수정 (이름 변경)
	@PostMapping("/update")
	public ApiResponse<UserResponse> update(@RequestBody UserRegisterRequest request) {
		Long userId = SecurityUtil.getCurrentUserId();
		User user = service.findById(userId);
		if (user == null) {
			throw new RuntimeException("사용자를 찾을 수 없습니다.");
		}

		// 이름만 수정
		user.setName(request.name());

		// 비밀번호 수정 (옵션)
		if (request.password() != null && !request.password().isBlank()) {
			String encodedPassword = passwordEncoder.encode(request.password());
			user.setPassword(encodedPassword);
		}

		User updated = service.update(user);

		return ApiResponse.ok(UserResponse.of(updated));
	}

	// Refresh Token으로 Access Token 재발급
	@PostMapping("/refresh")
	public ApiResponse<TokenResponse> refresh(@RequestBody RefreshRequest request) {
		if (!jwtTokenProvider.validateToken(request.refreshToken())) {
			throw new RuntimeException("Refresh Token이 유효하지 않습니다.");
		}

		Long userId = jwtTokenProvider.getUserIdFromToken(request.refreshToken());
		if (!service.isRefreshTokenValid(userId, request.refreshToken())) { // 타입 일관성 수정
			throw new RuntimeException("저장된 Refresh Token과 일치하지 않습니다.");
		}

		String newAccessToken = jwtTokenProvider.createAccessToken(userId);
		String newRefreshToken = jwtTokenProvider.createRefreshToken(userId);
		service.storeRefreshToken(userId, newRefreshToken);

		return ApiResponse.ok(new TokenResponse(newAccessToken, newRefreshToken));
	}
}