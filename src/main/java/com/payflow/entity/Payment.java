package com.payflow.entity;

import com.payflow.enums.PaymentMethod;
import com.payflow.enums.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 120)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "provider_payment_id", length = 100)
    private String providerPaymentId;

    @Column(name = "pix_code", columnDefinition = "TEXT")
    private String pixCode;

    @Column(nullable = false, unique = true, length = 80)
    private String reference;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Payment() {}

    public Payment(BigDecimal amount, String description, String reference) {
        this.amount = amount;
        this.description = description;
        this.reference = reference;
        this.currency = "BRL";
        this.method = PaymentMethod.PIX;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void updateProviderData(String providerPaymentId, String pixCode, PaymentStatus status) {
        this.providerPaymentId = providerPaymentId;
        this.pixCode = pixCode;
        this.status = status;
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getDescription() { return description; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public String getProviderPaymentId() { return providerPaymentId; }
    public String getPixCode() { return pixCode; }
    public String getReference() { return reference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
