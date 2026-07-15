package com.ute.kyntra.dto.request;

import com.ute.kyntra.enums.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpCreateRequest {
  @NotBlank(message = "EMAIL_REQUIRED")
  @Email(message = "EMAIL_INVALID")
  String email;

  @NotBlank(message = "OTP_REQUIRED")
  String otpCode;

  OtpPurpose otpPurpose;
}
