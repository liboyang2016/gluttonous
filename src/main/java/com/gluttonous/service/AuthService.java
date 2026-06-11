package com.gluttonous.service;

import com.gluttonous.dto.AuthResponse;
import com.gluttonous.dto.LoginRequest;
import com.gluttonous.dto.RegisterRequest;
import com.gluttonous.dto.UserResponse;
import com.gluttonous.dto.WxLoginRequest;
import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.LoginProvider;
import com.gluttonous.model.SessionToken;
import com.gluttonous.model.User;
import com.gluttonous.model.UserRole;
import com.gluttonous.repository.SessionTokenRepository;
import com.gluttonous.repository.UserRepository;
import com.gluttonous.support.TokenSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final SessionTokenRepository sessionTokenRepository;
    private final WeChatClient weChatClient;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final long tokenTtlHours;

    public AuthService(
            UserRepository userRepository,
            SessionTokenRepository sessionTokenRepository,
            WeChatClient weChatClient,
            @Value("${app.auth.token-ttl-hours:168}") long tokenTtlHours
    ) {
        this.userRepository = userRepository;
        this.sessionTokenRepository = sessionTokenRepository;
        this.weChatClient = weChatClient;
        this.tokenTtlHours = tokenTtlHours;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }
        User user = new User(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.phone(),
                LoginProvider.PASSWORD,
                null,
                null
        );
        userRepository.save(user);
        return issueAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return issueAuthResponse(user);
    }

    @Transactional
    public AuthResponse wxLogin(WxLoginRequest request) {
        WeChatSession session = weChatClient.code2Session(request.code());
        User user = userRepository.findByWxOpenId(session.openId())
                .map(existing -> {
                    existing.updateWeChatIdentity(session.unionId());
                    return existing;
                })
                .orElseGet(() -> userRepository.save(new User(
                        "wx_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12),
                        null,
                        null,
                        LoginProvider.WECHAT,
                        session.openId(),
                        session.unionId()
                )));
        // session_key 生产环境应保存到 Redis/加密存储中，用于手机号/开放数据解密；当前业务 token 不向小程序暴露 session_key。
        return issueAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public User requireUser(String authorization) {
        String token = TokenSupport.extractBearerToken(authorization);
        if (token == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        SessionToken sessionToken = sessionTokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "登录状态无效，请重新登录"));
        if (sessionToken.isExpired()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "登录状态已过期，请重新登录");
        }
        return userRepository.findById(sessionToken.getUser().getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "登录用户不存在，请重新登录"));
    }

    @Transactional(readOnly = true)
    public User requireAdmin(String authorization) {
        User user = requireUser(authorization);
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
        return user;
    }

    private AuthResponse issueAuthResponse(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        sessionTokenRepository.save(new SessionToken(token, user, LocalDateTime.now().plusHours(tokenTtlHours)));
        return new AuthResponse(token, UserResponse.from(user));
    }
}
