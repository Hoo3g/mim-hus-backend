//package com.mimhus.order_module.adapter.out.notification;
//
//import com.mimhus.order_module.application.port.out.NotificationPort;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Component;
//
///**
// * Notification Adapter - Output Adapter
// * Gửi thông báo qua email, SMS, push notification, etc.
// */
//@Component
//public class NotificationAdapter implements NotificationPort {
//
//    private static final Logger log = LoggerFactory.getLogger(NotificationAdapter.class);
//
//    // Inject your notification services here (email, SMS, etc.)
//
//    @Override
//    public void notifyOrderCreated(String orderId, String posterId) {
//        log.info("Notification: Order {} created by poster {}", orderId, posterId);
//        // TODO: Send actual notification
//        // emailService.sendOrderCreatedEmail(posterId, orderId);
//    }
//
//    @Override
//    public void notifyApplicationSubmitted(String applicationId, String orderId, String posterId) {
//        log.info("Notification: Application {} submitted to order {}. Notifying poster {}",
//                 applicationId, orderId, posterId);
//        // TODO: Send actual notification
//        // emailService.sendNewApplicationEmail(posterId, orderId, applicationId);
//    }
//
//    @Override
//    public void notifyApplicationApproved(String applicationId, String applicantId) {
//        log.info("Notification: Application {} approved. Notifying applicant {}",
//                 applicationId, applicantId);
//        // TODO: Send actual notification
//        // emailService.sendApplicationApprovedEmail(applicantId, applicationId);
//    }
//
//    @Override
//    public void notifyApplicationRejected(String applicationId, String applicantId, String reason) {
//        log.info("Notification: Application {} rejected. Notifying applicant {}. Reason: {}",
//                 applicationId, applicantId, reason);
//        // TODO: Send actual notification
//        // emailService.sendApplicationRejectedEmail(applicantId, applicationId, reason);
//    }
//}