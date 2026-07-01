package com.example.karaokepos.entity;

import com.example.karaokepos.enums.RoomSessionStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "room_sessions")
public class RoomSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "checked_in_by_user_id")
    private User checkedInBy;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "checked_out_by_user_id")
    private User checkedOutBy;
    @Column(nullable = false)
    private LocalDateTime actualCheckInTime;
    private LocalDateTime actualCheckOutTime;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private RoomSessionStatus status;
}
