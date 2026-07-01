package com.example.karaokepos.entity;

import com.example.karaokepos.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "invoices")
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "room_session_id", nullable = false, unique = true)
    private RoomSession roomSession;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "promotion_id")
    private Promotion promotion;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "created_by_user_id")
    private User createdBy;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal roomAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal serviceAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal surchargeAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private InvoiceStatus status;
    @Column(nullable = false)
    private LocalDateTime issuedAt;
}
