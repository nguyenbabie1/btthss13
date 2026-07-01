package com.example.karaokepos.entity;

import com.example.karaokepos.enums.ActiveStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "room_types")
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false)
    private Integer capacity;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal hourlyRate;
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private ActiveStatus status;
}
