package com.brainsync.domain.auth.service;

import com.brainsync.domain.auth.entity.User;
import com.brainsync.domain.auth.mapper.UserMapper;
import com.brainsync.domain.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserMapper userMapper;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * 로그인: 이메일/비밀번호로 사용자 조회
     */
    public User login(String email) {
        return userMapper.login(email);
    }

    /**
     * 회원가입: 새 사용자 저장
     */
    public User register(User user) {
        userMapper.insertUser(user);
        return user;
    }

    /**
     * 사용자 조회: JWT 기반 /me API에서 사용
     */
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public User update(User user) {
        userMapper.updateUser(user);
        return user;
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