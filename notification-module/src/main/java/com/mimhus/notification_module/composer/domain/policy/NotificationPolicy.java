package com.mimhus.notification_module.composer.domain.policy;

import com.mimhus.notification_module.composer.domain.model.Recipient;

import java.util.List;
import java.util.Map;

public interface NotificationPolicy {
    /**
     * Xác định danh sách người nhận dựa trên event data
     */
    List<Recipient> resolveRecipients(Map<String, Object> eventData);
    
    /**
     * Chuẩn bị dữ liệu để binding vào template
     */
    Map<String, String> prepareTemplateData(Map<String, Object> eventData);
    
    /**
     * Xác định template ID cho policy này
     */
    String getTemplateId();
    
    /**
     * Xác định các channel gửi (EMAIL, SMS, WEB)
     */
    List<String> getChannels();
}
