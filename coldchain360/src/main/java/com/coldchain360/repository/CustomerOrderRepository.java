package com.coldchain360.repository; import com.coldchain360.entity.CustomerOrder; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder,Long>{Optional<CustomerOrder> findByOrderNumber(String n); List<CustomerOrder> findAllByOrderByCreatedAtDesc();}
