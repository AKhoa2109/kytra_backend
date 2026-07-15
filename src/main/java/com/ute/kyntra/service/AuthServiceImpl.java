package com.ute.kyntra.service;

import com.ute.kyntra.dto.UserPrincipal;
import com.ute.kyntra.dto.request.RegisterRequest;
import com.ute.kyntra.dto.response.UserInfoResponse;
import com.ute.kyntra.enums.ErrorMessage;
import com.ute.kyntra.enums.OtpPurpose;
import com.ute.kyntra.enums.Role;
import com.ute.kyntra.mapper.UserMapper;
import com.ute.kyntra.model.RefreshToken;
import com.ute.kyntra.model.User;
import com.ute.kyntra.model.UserCredential;
import com.ute.kyntra.repository.RefreshTokenRepository;
import com.ute.kyntra.repository.UserRepository;
import com.ute.kyntra.utils.ExceptionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserInfoResponse register(RegisterRequest request) {
        Optional<User> userOtp = userRepository.findByEmail(request.getEmail());

        if(userOtp.isPresent()) {
            User existingUser = userOtp.get();
            if (Boolean.FALSE.equals(existingUser.getIsDeleted())) {
                // user đã active
                throw ExceptionUtil.badRequest(ErrorMessage.USER_EXISTED);
            }

            // Giới hạn số lần gửi mail
            if (!otpService.canSendOtp(existingUser)) {
                log.warn(String.format("OTP send to much"));
                throw ExceptionUtil.badRequest(ErrorMessage.OTP_SEND_TO_MUCH);
            }

            // user tồn tại nhưng chưa active → gửi lại OTP, không tạo user mới
            otpService.sendOtp(request.getEmail(), OtpPurpose.REGISTER.name());
            log.info(String.format("Registered user: %s", request.getEmail()));
            return userMapper.toUserResponse(existingUser);
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .role(Role.USER)
                .build();

        UserCredential credential = UserCredential.builder()
                .user(user)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .failedLoginAttempts(0)
                .build();

        user.setCredentials(credential);
        User savedUser = userRepository.save(user);

        UserPrincipal principal = new UserPrincipal(savedUser);

        String accessToken = jwtService.generateToken(principal);
        String refreshTokenValue = jwtService.generateRefreshToken(principal);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .refreshToken(refreshTokenValue)
                .expiredAt(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        UserInfoResponse response = userMapper.toUserResponse(savedUser);
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshTokenValue);

        return response;
    }
}
