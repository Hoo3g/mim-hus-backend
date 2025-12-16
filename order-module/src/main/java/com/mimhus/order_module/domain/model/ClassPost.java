//package com.mimhus.order_module.domain.model;
//
//import com.mimhus.order_module.domain.enums.PostStatus;
//import com.mimhus.order_module.domain.exception.InvalidPostStateException;
//import com.mimhus.order_module.domain.valueobjects.Address;
//import com.mimhus.order_module.domain.valueobjects.BudgetRange;
//import com.mimhus.shared_kernel.domain.id.UserId;
//import lombok.Builder;
//import lombok.Getter;
//import java.time.Instant;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Getter
//@Builder
//public class ClassPost {
//
//    private final UUID id;
//    private final UserId posterId;
//    private String title;
//    private String subject;
//    private String grade;
//    private String requirements;
//    private BudgetRange budgetRange;
//    private Address location;
//    private PostStatus status;
//    private final Instant createdAt;
//    private Instant updatedAt;
//
//    private final List<Application> applications = new ArrayList<>();
//
//    public ClassPost(UserId posterId, String title, String subject, String grade,
//                     String requirements, BudgetRange budgetRange, Address location) {
//        this.id = UUID.randomUUID();
//        this.posterId = posterId;
//        this.title = title;
//        this.subject = subject;
//        this.grade = grade;
//        this.requirements = requirements;
//        this.budgetRange = budgetRange;
//        this.location = location;
//        this.status = PostStatus.OPEN;
//        this.createdAt = Instant.now();
//        this.updatedAt = Instant.now();
//    }
//
//    /** Người khác apply vào bài đăng này */
//    public void addApplication(Application application) {
//        if (this.status != PostStatus.OPEN) {
//            throw new InvalidPostStateException("Không thể nhận hồ sơ khi bài đăng đã đóng hoặc đã được chọn.");
//        }
//        this.applications.add(application);
//        this.updatedAt = Instant.now();
//    }
//
//    /** Chủ bài đăng chọn người phù hợp */
//    public Application acceptApplication(UserId applicantId) {
//        if (this.status != PostStatus.OPEN) {
//            throw new InvalidPostStateException("Không thể chọn hồ sơ khi bài đăng không còn mở.");
//        }
//
//        Application selected = this.applications.stream()
//                .filter(a -> a.getApplicantId().equals(applicantId))
//                .findFirst()
//                .orElseThrow(() -> new IllegalArgumentException("Application không tồn tại."));
//
//        selected.markAccepted();
//        this.status = PostStatus.MATCHED;
//        this.updatedAt = Instant.now();
//        return selected;
//    }
//
//    /** Chủ bài đăng hủy hoặc hoàn thành lớp */
//    public void markCompleted() {
//        this.status = PostStatus.COMPLETED;
//        this.updatedAt = Instant.now();
//    }
//
//    public void cancel() {
//        this.status = PostStatus.CANCELLED;
//        this.updatedAt = Instant.now();
//    }
//
//    /** Kiểm tra xem user có phải là chủ bài đăng không */
//    public boolean isPostedBy(UserId userId) {
//        return this.posterId.equals(userId);
//    }
//
//    /** Kiểm tra bài đăng còn mở để apply hay không */
//    public boolean isOpen() {
//        return this.status == PostStatus.OPEN;
//    }
//}
