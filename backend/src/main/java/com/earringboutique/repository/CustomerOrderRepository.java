package com.earringboutique.repository;

import com.earringboutique.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByOrderNumber(String orderNumber);
    Optional<CustomerOrder> findByRazorpayOrderId(String razorpayOrderId);
    List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
