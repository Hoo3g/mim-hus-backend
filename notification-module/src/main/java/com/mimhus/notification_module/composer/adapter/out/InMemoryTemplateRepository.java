package com.mimhus.notification_module.composer.adapter.out;

import com.mimhus.notification_module.composer.application.service.EmailTemplateFactory;
import com.mimhus.notification_module.composer.domain.model.Template;
import com.mimhus.notification_module.composer.application.port.out.TemplateRepository;
import com.mimhus.notification_module.composer.enums.PolicyType;
import com.mimhus.notification_module.composer.domain.model.TemplateContent;
import com.mimhus.notification_module.composer.valueobjects.TemplateId;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTemplateRepository implements TemplateRepository {

    private final EmailTemplateFactory templateFactory;

    private final Map<TemplateId, Template> templates = new ConcurrentHashMap<>();
    private final Map<String, Template> templatesByName = new ConcurrentHashMap<>();
    private final Map<PolicyType, Template> templatesByPolicy = new ConcurrentHashMap<>();
    
    public InMemoryTemplateRepository(EmailTemplateFactory templateFactory) {
        this.templateFactory = templateFactory;
        initializeDefaultTemplates();
    }
    
    @Override
    public Optional<Template> findById(TemplateId id) {
        return Optional.ofNullable(templates.get(id));
    }
    
    @Override
    public Optional<Template> findByName(String name) {
        return Optional.ofNullable(templatesByName.get(name));
    }
    
    @Override
    public Optional<Template> findByPolicyType(PolicyType policyType) {
        return Optional.ofNullable(templatesByPolicy.get(policyType));
    }
    
    @Override
    public void save(Template template) {
        templates.put(template.getId(), template);
        templatesByName.put(template.getName(), template);
        templatesByPolicy.put(template.getPolicyType(), template);
    }

    private void initializeDefaultTemplates() {
        TemplateContent classPostedContent = new TemplateContent(
                "🎓 Lớp học mới: {{subject}} - {{grade}}",
                "Xin chào {{studentName}},\n\n" +
                        "Có một lớp học mới phù hợp với bạn:\n\n" +
                        "Môn học: {{subject}}\n" +
                        "Khối: {{grade}}\n" +
                        "Địa điểm: {{location}}\n" +
                        "Lịch học: {{schedule}}\n" +
                        "Học phí: {{fee}} VNĐ/buổi\n" +
                        "Phụ huynh: {{companyName}} - {{companyPhone}}\n\n" +
                        "Trân trọng,\nStudent Center Team",
                templateFactory.loadTemplate("class-post")
        );

        Template classPostedTemplate = new Template(
                TemplateId.of("class-posted-notification"),
                "class-posted-notification",
                classPostedContent,
                PolicyType.CLASS_POSTED
        );
        save(classPostedTemplate);

        TemplateContent otpContent = new TemplateContent(
                "🔐 Mã xác thực OTP - Student Center",
                // Plain text
                "Mã OTP của bạn là: {{otpCode}}\n\n" +
                        "Có hiệu lực trong {{expiryMinutes}} phút.\n" +
                        "Không chia sẻ mã này với bất kỳ ai!",
                // HTML
                templateFactory.loadTemplate("otp")
        );

        Template otpTemplate = new Template(
                TemplateId.of("otp-requested"),
                "otp-requested",
                otpContent,
                PolicyType.OTP_REQUESTED
        );
        save(otpTemplate);

        TemplateContent enrollmentContent = new TemplateContent(
                "✅ Đăng ký lớp học thành công",
                "Chúc mừng! Bạn đã được nhận lớp {{className}}",
                templateFactory.loadTemplate("enrollment-confirmed")
        );

        Template enrollmentTemplate = new Template(
                TemplateId.of("enrollment-confirmed"),
                "enrollment-confirmed",
                enrollmentContent,
                PolicyType.CLASS_POSTED // hoặc tạo PolicyType mới
        );
        save(enrollmentTemplate);
    }
}