package com.mimhus.notification_module.sender.adapter.out;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class TwilioSmsSender {
    private final String accountSid;
    private final String authToken;
    private final String fromNumber;
    
    public TwilioSmsSender() {
        // Load from configuration
        this.accountSid = System.getenv("TWILIO_ACCOUNT_SID");
        this.authToken = System.getenv("TWILIO_AUTH_TOKEN");
        this.fromNumber = System.getenv("TWILIO_FROM_NUMBER");
        
        if (accountSid != null && authToken != null) {
            Twilio.init(accountSid, authToken);
        }
    }
    
    public void send(String to, String body) {
        try {
            Message message = Message.creator(
                new PhoneNumber(to),
                new PhoneNumber(fromNumber),
                body
            ).create();
            
            System.out.println("SMS sent with SID: " + message.getSid());
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to send SMS to: " + to, e);
        }
    }
}
