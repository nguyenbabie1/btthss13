package com.example.karaokepos.repository;

import com.example.karaokepos.entity.RoomSession;
import com.example.karaokepos.enums.RoomSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomSessionRepository extends JpaRepository<RoomSession, Long> {
    Optional<RoomSession> findByRoomIdAndStatus(Long roomId, RoomSessionStatus status);
    List<RoomSession> findByBookingId(Long bookingId);
}
