package com.earringboutique.repository;

import com.earringboutique.model.CustomerAddress;
import com.earringboutique.model.CustomerUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
    List<CustomerAddress> findByCustomerOrderByIsDefaultDescIdAsc(CustomerUser customer);
    Optional<CustomerAddress> findByIdAndCustomer(Long id, CustomerUser customer);
}
