package com.mimhus.notification_module.composer.domain.model;

import com.mimhus.notification_module.composer.enums.TemplateType;
import lombok.Getter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class TemplateContent {
    private final String subject;
    private final String bodyText;
    private final String bodyHtml;
    private final Map<String, String> defaultPlaceholders;
    private final TemplateType type;

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(\\w+)\\}\\}");

    public TemplateContent(String subject, String bodyText, String bodyHtml) {
        this(subject, bodyText, bodyHtml, new HashMap<>());
    }

    public TemplateContent(String subject, String bodyText, String bodyHtml,
                           Map<String, String> defaultPlaceholders) {
        this.subject = Objects.requireNonNull(subject, "Subject cannot be null");
        this.bodyText = Objects.requireNonNull(bodyText, "Body text cannot be null");
        this.bodyHtml = bodyHtml != null ? bodyHtml : bodyText;
        this.defaultPlaceholders = new HashMap<>(defaultPlaceholders);
        this.type = bodyHtml != null && !bodyHtml.equals(bodyText)
                ? TemplateType.HTML
                : TemplateType.TEXT;
    }

    public TemplateContent(String subject, String bodyText) {
        this(subject, bodyText, bodyText, new HashMap<>());
    }

    public String renderSubject(Map<String, String> data) {
        return render(subject, data);
    }

    public String renderBodyText(Map<String, String> data) {
        return render(bodyText, data);
    }

    public String renderBodyHtml(Map<String, String> data) {
        return render(bodyHtml, data);
    }

    private String render(String template, Map<String, String> data) {
        if (template == null) {
            return "";
        }

        Map<String, String> mergedData = new HashMap<>(defaultPlaceholders);
        mergedData.putAll(data);

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String placeholder = matcher.group(1);
            String value = mergedData.getOrDefault(placeholder, "{{" + placeholder + "}}");
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    public Map<String, String> extractVariables() {
        Set<String> variables = new HashSet<>();
        extractFromTemplate(subject, variables);
        extractFromTemplate(bodyText, variables);
        if (bodyHtml != null && !bodyHtml.equals(bodyText)) {
            extractFromTemplate(bodyHtml, variables);
        }

        Map<String, String> result = new HashMap<>();
        for (String var : variables) {
            result.put(var, "");
        }
        return result;
    }

    private void extractFromTemplate(String template, Set<String> collector) {
        if (template == null) return;
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        while (matcher.find()) {
            collector.add(matcher.group(1));
        }
    }

    public boolean isHtml() {
        return type == TemplateType.HTML;
    }

    public boolean hasAllRequiredVariables(Map<String, String> data) {
        Map<String, String> required = extractVariables();
        for (String var : required.keySet()) {
            if (!data.containsKey(var) || data.get(var) == null) {
                return false;
            }
        }
        return true;
    }

    public List<String> getMissingVariables(Map<String, String> data) {
        Map<String, String> required = extractVariables();
        List<String> missing = new ArrayList<>();

        for (String var : required.keySet()) {
            if (!data.containsKey(var) || data.get(var) == null || data.get(var).isEmpty()) {
                missing.add(var);
            }
        }

        return missing;
    }

    public TemplateContent withDefaultPlaceholders(Map<String, String> newDefaults) {
        return new TemplateContent(subject, bodyText, bodyHtml, newDefaults);
    }

    public Map<String, String> getDefaultPlaceholders() {
        return new HashMap<>(defaultPlaceholders);
    }

    public String getBody() {
        return bodyText;
    }

    public String getHtmlBody() {
        return bodyHtml;
    }

    @Override
    public String toString() {
        return "TemplateContent{" +
                "subject='" + subject + '\'' +
                ", type=" + type +
                ", hasHtml=" + isHtml() +
                ", variables=" + extractVariables().keySet() +
                '}';
    }
}