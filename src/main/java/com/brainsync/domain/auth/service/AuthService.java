package com.brainsync.domain.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brainsync.api.auth.dto.RefreshRequest;
import com.brainsync.api.auth.dto.TokenResponse;
import com.brainsync.api.auth.dto.UserLoginRequest;
import com.brainsync.api.auth.dto.UserRegisterRequest;
import com.brainsync.domain.auth.entity.User;
import com.brainsync.domain.auth.mapper.UserMapper;
import com.brainsync.domain.auth.repository.RefreshTokenRepository;
import com.brainsync.global.exception.EmailExistException;
import com.brainsync.global.exception.EntityNotFoundException;
import com.brainsync.global.exception.InvalidPasswordException;
import com.brainsync.global.exception.InvalidRefreshTokenException;
import com.brainsync.global.exception.InvalidTokenException;
import com.brainsync.global.exception.PasswordTooShortException;
import com.brainsync.global.exception.UserNotFoundException;
import com.brainsync.global.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

	private final UserMapper userMapper;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;


	/**
	 * 로그인: 이메일/비밀번호로 사용자 조회
	 */
	public TokenResponse login(UserLoginRequest request) {
        User user = userMapper.login(request.email());
        if (user == null) {
            throw new EntityNotFoundException("사용자를 찾을 수 없습니다: " + request.email());
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidPasswordException("비밀번호가 일치하지 않습니다.");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user.getId());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());
        storeRefreshToken(user.getId(), refreshToken);

        return new TokenResponse(accessToken, refreshToken);
    }
	
	public void logout(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!jwtTokenProvider.validateToken(token)) {
            throw new InvalidTokenException("Access Token이 유효하지 않습니다.");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        deleteRefreshToken(userId);
    }


	/**
	 * 회원가입: 새 사용자 저장
	 */
	public User register(UserRegisterRequest request) {
		// 이메일 중복 확인
		if (existsByEmail(request.email())) {
			throw new EmailExistException("중복된 이메일입니다.");
		}
		
		// 비밀번호 길이 검증
	    if (request.password() == null || request.password().length() < 8) {
	        throw new PasswordTooShortException("비밀번호는 8자리 이상이어야 합니다.");
	    }

		String encodedPassword = passwordEncoder.encode(request.password());

		User newUser = User.builder().name(request.name()).email(request.email()).password(encodedPassword).build();
		userMapper.insertUser(newUser);
		User savedUser = userMapper.login(newUser.getEmail());
		return savedUser;
	}

	/**
	 * 사용자 조회: JWT 기반 /me API에서 사용
	 */
	public User findById(Long userId) {
		User user = userMapper.findById(userId);
        if (user == null) {
            throw new UserNotFoundException("사용자를 찾을 수 없습니다. ID: " + userId);
        }
        return user;

	}

	public User update(Long userId, UserRegisterRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new UserNotFoundException("사용자를 찾을 수 없습니다. ID: " + userId);
        }

        // 이름 수정
        user.setName(request.name());

        // 비밀번호 수정 (옵션)
        if (request.password() != null && !request.password().isBlank()) {
            String encodedPassword = passwordEncoder.encode(request.password());
            user.setPassword(encodedPassword);
        }

        userMapper.updateUser(user);
        return user;
    }

	public TokenResponse refresh(RefreshRequest request) {
        // Refresh Token 유효성 검증
        if (!jwtTokenProvider.validateToken(request.refreshToken())) {
            throw new InvalidRefreshTokenException("Refresh Token이 유효하지 않습니다.");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(request.refreshToken());

        // 저장된 Refresh Token과 일치하는지 확인
        if (!isRefreshTokenValid(userId, request.refreshToken())) {
            throw new InvalidRefreshTokenException("저장된 Refresh Token과 일치하지 않습니다.");
        }

        // 새 토큰 발급
        String newAccessToken = jwtTokenProvider.createAccessToken(userId);
        String newRefreshToken = jwtTokenProvider.createRefreshToken(userId);

        // 새 Refresh Token 저장
        storeRefreshToken(userId, newRefreshToken);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }


	public boolean existsByEmail(String email) {
		User user = userMapper.login(email); // login은 email로 조회하는 메서드
		return user != null;
	}

	/**
	 * Refresh Token 저장 (Redis에 저장, 유효기간 7일)
	 */
	public void storeRefreshToken(Long userId, String refreshToken) {
		refreshTokenRepository.save(userId, refreshToken);
	}

	/**
	 * Refresh Token 검증 (Redis에 저장된 값과 비교)
	 */
	public boolean isRefreshTokenValid(Long userId, String refreshToken) {
		String savedToken = refreshTokenRepository.findByUserId(userId);
		return savedToken != null && savedToken.equals(refreshToken);
	}

	/**
	 * 로그아웃: Redis에서 Refresh Token 삭제
	 */
	public void deleteRefreshToken(Long userId) {
		refreshTokenRepository.delete(userId);
	}
}