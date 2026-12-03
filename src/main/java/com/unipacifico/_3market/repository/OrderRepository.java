package com.unipacifico._3market.repository;

import com.unipacifico._3market.model.Order;
import com.unipacifico._3market.model.User;
import com.unipacifico._3market.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT SUM(o.total) FROM Order o WHERE o.status IN ('PAGADO', 'ENVIADO', 'ENTREGADO')")
    BigDecimal sumTotalByCompletedOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") OrderStatus status);
}

