package main.entity;

import jakarta.persistence.*;
import lombok.*;
import main.entity.support.PaymentChannel;
import main.entity.support.TransactionStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(nullable = false, name = "user_id")
    private UUID userId;

    @Column(nullable = false, precision = 19, scale = 2, name = "amount")
    private BigDecimal amount;

    @Column(nullable = false, length = 3, name = "currency")
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "status")
    private TransactionStatus status;

    @Column(nullable = false, name = "is_fraud")
    private Boolean isFraud;

    @Column(nullable = false, name = "timestamp")
    private Instant timestamp;

    @Column(name = "merchant_id")
    private String merchantId;

    @Column(name = "merchant_category_code")
    private String merchantCategoryCode;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "device_id")
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel")
    private PaymentChannel channel;

    @Embedded
    private TransactionLocation location;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", name = "metadata")
    private Map<String, Object> metadata;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private Instant createdAt;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RuleResult> ruleResults = new ArrayList<>();
}
