package com.simtrading.order.repository;

import com.simtrading.common.enums.OrderStatus;
import com.simtrading.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE "
            + "(:status IS NULL OR o.status = :status) "
            + "AND (:userId IS NULL OR o.userId = :userId)")
    Page<Order> findWithFilters(@Param("status") OrderStatus status,
                                @Param("userId") Long userId,
                                Pageable pageable);
}
