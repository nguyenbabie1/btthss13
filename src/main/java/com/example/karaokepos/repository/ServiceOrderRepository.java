package com.example.karaokepos.repository;

import com.example.karaokepos.entity.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    List<ServiceOrder> findByRoomSessionId(Long roomSessionId);

    @Query("select coalesce(sum(o.totalAmount), 0) from ServiceOrder o where o.roomSession.id = :roomSessionId and o.status <> 'CANCELLED'")
    BigDecimal sumServiceAmountByRoomSessionId(@Param("roomSessionId") Long roomSessionId);
}
