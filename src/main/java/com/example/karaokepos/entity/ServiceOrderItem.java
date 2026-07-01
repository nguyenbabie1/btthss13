package com.example.karaokepos.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "service_order_items")
public class ServiceOrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "service_order_id", nullable = false)
    private ServiceOrder serviceOrder;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "service_item_id", nullable = false)
    private ServiceItem serviceItem;
    @Column(nullable = false)
    private Integer quantity;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal lineTotal;
    private String note;
}
