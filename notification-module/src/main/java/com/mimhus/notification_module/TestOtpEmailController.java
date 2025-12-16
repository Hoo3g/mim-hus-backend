package com.mimhus.notification_module;

import com.mimhus.notification_module.sender.adapter.out.SmtpEmailSender;
import org.springframework.web.bind.annotation.*;
import java.util.Random;

@RestController
@RequestMapping("/api/test/otp")
public class TestOtpEmailController {

    private final SmtpEmailSender emailSender;
    private final Random random = new Random();

    public TestOtpEmailController(SmtpEmailSender emailSender) {
        this.emailSender = emailSender;
    }

    /**
     * API test gửi OTP đơn giản
     * URL: http://localhost:8082/api/test/otp/send?email=user@gmail.com
     */
    @GetMapping("/send")
    public String sendTestOtp(@RequestParam("email") String email) {
        try {
            // Tạo OTP ngẫu nhiên 6 số
            String otpCode = String.format("%06d", random.nextInt(1000000));

            // Tạo nội dung email
            String subject = "Mã xác thực OTP - Student Platform";
            String body = createOtpEmailBody(otpCode);

            // Gửi email
            emailSender.send(email, subject, body);

            return String.format(
                    "✅ OTP email đã gửi thành công!\n\n" +
                            "📧 Gửi đến: %s\n" +
                            "🔢 Mã OTP: %s\n\n" +
                            "➡️  Hãy kiểm tra email của bạn!",
                    email, otpCode
            );

        } catch (Exception e) {
            return "❌ Lỗi gửi email: " + e.getMessage();
        }
    }

    /**
     * Tạo nội dung email OTP
     */
    private String createOtpEmailBody(String otpCode) {
        return String.format(
                "Xin chào,\n\n" +
                        "Mã xác thực OTP của bạn là:\n\n" +
                        "━━━━━━━━━━━━━━━━━\n" +
                        "     %s\n" +
                        "━━━━━━━━━━━━━━━━━\n\n" +
                        "Mã này có hiệu lực trong 5 phút.\n" +
                        "⚠️  Không chia sẻ mã này với bất kỳ ai!\n\n" +
                        "Nếu bạn không yêu cầu mã này, vui lòng bỏ qua email.\n\n" +
                        "Trân trọng,\n" +
                        "Student Platform Team\n" +
                        "━━━━━━━━━━━━━━━━━\n" +
                        "📧 Email: support@mim-hus.com\n" +
                        "🌐 Website: https://mim-hus.com",
                otpCode
        );
    }

    /**
     * Test với OTP cố định (để dễ test)
     */
    @GetMapping("/send-fixed")
    public String sendFixedOtp(@RequestParam String email) {
        try {
            String otpCode = "123456"; // OTP cố định để test
            String subject = "Mã xác thực OTP - Student Platform";
            String body = createOtpEmailBody(otpCode);

            emailSender.send(email, subject, body);

            return String.format(
                    "✅ OTP test đã gửi!\n" +
                            "📧 Email: %s\n" +
                            "🔢 OTP: %s\n\n" +
                            "Check email ngay!",
                    email, otpCode
            );

        } catch (Exception e) {
            return "❌ Lỗi: " + e.getMessage();
        }
    }
}