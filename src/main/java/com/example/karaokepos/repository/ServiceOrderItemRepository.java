package com.example.karaokepos.repository;

import com.example.karaokepos.entity.ServiceOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderItemRepository extends JpaRepository<ServiceOrderItem, Long> {
}
