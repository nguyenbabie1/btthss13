package com.example.karaokepos.repository;

import com.example.karaokepos.entity.Invoice;
import com.example.karaokepos.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByRoomSessionId(Long roomSessionId);

    @Query("select coalesce(sum(i.totalAmount), 0) from Invoice i where i.status = :status and i.issuedAt >= :from and i.issuedAt < :to")
    BigDecimal revenueBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to, @Param("status") InvoiceStatus status);

    @Query("select coalesce(sum(i.totalAmount), 0) from Invoice i where i.status = :status and i.roomSession.room.branch.id = :branchId and i.issuedAt >= :from and i.issuedAt < :to")
    BigDecimal revenueByBranchBetween(@Param("branchId") Long branchId, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to, @Param("status") InvoiceStatus status);
}
