package com.example.karaokepos.repository;

import com.example.karaokepos.entity.Room;
import com.example.karaokepos.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByBranchId(Long branchId);
    List<Room> findByBranchIdAndStatus(Long branchId, RoomStatus status);
}
