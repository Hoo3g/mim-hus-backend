package com.mimhus.notification_module.composer.domain.service;

import com.mimhus.notification_module.composer.domain.model.Template;
import lombok.Getter;

import java.util.Map;

public class TemplateResolver {

    public ResolvedTemplate resolve(Template template, Map<String, String> data) {
        String subject = template.getContent().renderSubject(data);
        String bodyText = template.getContent().renderBodyText(data);
        String bodyHtml = template.getContent().renderBodyHtml(data);

        return new ResolvedTemplate(subject, bodyText, bodyHtml);
    }

    @Getter
    public static class ResolvedTemplate {
        private final String subject;
        private final String bodyText;
        private final String bodyHtml;

        public ResolvedTemplate(String subject, String bodyText, String bodyHtml) {
            this.subject = subject;
            this.bodyText = bodyText;
            this.bodyHtml = bodyHtml;
        }

    }
}