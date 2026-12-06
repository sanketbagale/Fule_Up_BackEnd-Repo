package com.dietplatform.repository;

import com.dietplatform.entity.CustomerOrder;
import com.dietplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByUserOrderByIdDesc(User user);
    List<CustomerOrder> findAllByOrderByIdDesc();
}
