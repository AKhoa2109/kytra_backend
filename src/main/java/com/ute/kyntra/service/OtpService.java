package com.ute.kyntra.service;

import com.ute.kyntra.dto.request.OtpCreateRequest;
import com.ute.kyntra.enums.ErrorMessage;
import com.ute.kyntra.enums.OtpPurpose;
import com.ute.kyntra.model.Otp;
import com.ute.kyntra.model.User;
import com.ute.kyntra.repository.OtpRepository;
import com.ute.kyntra.repository.UserRepository;
import com.ute.kyntra.utils.ExceptionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {
    private static final Duration OTP_RESEND_COOLDOWN =  Duration.ofMinutes(2); // khoảng chờ tối thiểu giữa 2 lần gửi
    private static final Duration OTP_WINDOW =  Duration.ofMinutes(15); // cửa sổ thời gian để đếm số OTP
    private static final int OTP_MAX_PER_WINDOW = 5; // tối đa OTP trong khoảng tgian
    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final OtpEmailService otpEmailService;

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public OtpCreateRequest sendOtp(String email, String otpPurpose) {
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(()-> ExceptionUtil.notFound(ErrorMessage.USER_NOT_FOUND));

        String otpCode = generateOtp();

        Otp otp = Otp.builder()
                .otpCode(otpCode)
                .purpose(otpPurpose)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .verified(false)
                .user(user)
                .build();

        otpRepository.save(otp);

        otpEmailService.sendEmail(email,otpCode,OtpPurpose.valueOf(otpPurpose));

        return OtpCreateRequest.builder()
                .email(email)
                .otpCode(otpCode)
                .otpPurpose(OtpPurpose.valueOf(otpPurpose))
                .build();
    }

    public boolean canSendOtp(User user) {
        LocalDateTime now = LocalDateTime.now();

        // Đếm số mã OTP trong 15 phút
        LocalDateTime windowAgo = now.minus(OTP_WINDOW);
        int countInWindow = otpRepository.countByUserAndCreatedAtAfter(user, windowAgo);
        if (countInWindow >= OTP_MAX_PER_WINDOW) {
            return false;
        }

        // Lấy OTP mới nhất
        Optional<Otp> lastOtp = otpRepository.findTopByUserOrderByCreatedAtDesc(user);
        if (lastOtp.isPresent()) {
            LocalDateTime lastSent = lastOtp.get().getCreatedAt();
            if (Duration.between(lastSent, now).compareTo(OTP_RESEND_COOLDOWN) < 0) {
                return false;
            }
        }

        return true;
    }
}
