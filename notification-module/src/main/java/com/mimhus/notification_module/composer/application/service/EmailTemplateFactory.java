package com.mimhus.notification_module.composer.application.service;

import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class EmailTemplateFactory {

    private static final String TEMPLATE_BASE_PATH = "templates/email/";

    public String loadTemplate(String templateName) {
        try {
            var resource = new ClassPathResource(TEMPLATE_BASE_PATH + templateName + ".html");
            try (var inputStream = resource.getInputStream()) {
                return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("⚠️ Không tìm thấy template: " + templateName + " — dùng inline fallback.");
            return getInlineTemplate(templateName);
        }
    }

    private String getInlineTemplate(String templateName) {
        return switch (templateName) {
            case "otp" -> "<h1>OTP Template</h1>";
            case "class-posted" -> "<h1>New Class Posted</h1>";
            default -> "<p>Default email content</p>";
        };
    }
}
