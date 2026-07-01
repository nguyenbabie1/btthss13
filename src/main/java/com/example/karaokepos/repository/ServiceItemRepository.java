package com.example.karaokepos.repository;

import com.example.karaokepos.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByBranchId(Long branchId);
}
