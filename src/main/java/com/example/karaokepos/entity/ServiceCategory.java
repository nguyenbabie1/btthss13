package com.example.karaokepos.entity;

import com.example.karaokepos.enums.ActiveStatus;
import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "service_categories")
public class ServiceCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private ActiveStatus status;
}
