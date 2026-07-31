package com.aquagreen.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="customers") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(unique=true, length=20) private String customerCode; // e.g. AGA001
    @Column(nullable=false) private String name;
    @Column(nullable=false,length=15) private String mobile;
    private String email;
    private String address;
    private String city;
    private String gstNumber;
    private String customerType;
    @Builder.Default private Boolean active = true;
    // Editable now (no longer updatable=false) so the "Customer since" date can
    // be corrected/backdated from the admin UI; defaults to now on create.
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate(){ if(createdAt==null) createdAt=LocalDateTime.now(); updatedAt=LocalDateTime.now(); mobile=com.aquagreen.util.MobileUtil.normalize(mobile); }
    @PreUpdate protected void onUpdate(){ updatedAt=LocalDateTime.now(); mobile=com.aquagreen.util.MobileUtil.normalize(mobile); }
}
