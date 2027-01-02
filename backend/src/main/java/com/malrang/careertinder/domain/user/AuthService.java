package com.malrang.careertinder.domain.user;

import com.malrang.careertinder.domain.user.dto.*;
import com.malrang.careertinder.global.exception.BusinessException;
import com.malrang.careertinder.global.exception.ErrorCode;
import com.malrang.careertinder.global.jwt.JwtTokenProvider;
import com.malrang.careertinder.global.jwt.TokenBlacklist;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklist tokenBlacklist;

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }
        User user = new User(request.email(), passwordEncoder.encode(request.password()), request.name());
        return new SignupResponse(userRepository.save(user).getId());
    }

    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        return issueTokens(user.getId());
    }

    public TokenResponse reissue(ReissueRequest request) {
        String refreshToken = request.refreshToken();
        if (!jwtTokenProvider.isValid(refreshToken, JwtTokenProvider.TYPE_REFRESH)
                || tokenBlacklist.contains(refreshToken)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        Long userId = jwtTokenProvider.getUserId(refreshToken);
        // 쓴 리프레시 토큰은 다시 못 쓰게 막는다
        tokenBlacklist.add(refreshToken, jwtTokenProvider.getExpiration(refreshToken));
        return issueTokens(userId);
    }

    public void logout(String accessToken) {
        tokenBlacklist.add(accessToken, jwtTokenProvider.getExpiration(accessToken));
    }

    private TokenResponse issueTokens(Long userId) {
        return new TokenResponse(
                jwtTokenProvider.createAccessToken(userId),
                jwtTokenProvider.createRefreshToken(userId));
    }
}
