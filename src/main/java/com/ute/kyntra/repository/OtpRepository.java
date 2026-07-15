package com.ute.kyntra.repository;

import com.ute.kyntra.model.Otp;
import com.ute.kyntra.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    int countByUserAndCreatedAtAfter(User user, LocalDateTime after); // dùng cho rate-limit

    Optional<Otp> findTopByUserOrderByCreatedAtDesc(User user); // lấy OTP mới nhất
}
