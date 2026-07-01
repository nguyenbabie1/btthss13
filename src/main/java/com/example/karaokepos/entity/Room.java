package com.example.karaokepos.entity;

import com.example.karaokepos.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "rooms")
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;
    @Column(nullable = false, length = 50)
    private String roomCode;
    @Column(nullable = false, length = 100)
    private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private RoomStatus status;
}
