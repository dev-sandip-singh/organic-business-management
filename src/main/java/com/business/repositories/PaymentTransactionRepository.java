package com.business.repositories;

import com.business.entities.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    
    // Find by order ID
    PaymentTransaction findByOrderId(String orderId);
    
    // Find by transaction ID
    PaymentTransaction findByTransactionId(String transactionId);
    
    // Find all transactions for a user
    List<PaymentTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find all transactions with status
    List<PaymentTransaction> findByStatus(String status);
    
    // Find all transactions ordered by date
    List<PaymentTransaction> findAllByOrderByCreatedAtDesc();
    
    // Find by user and status
    List<PaymentTransaction> findByUserIdAndStatus(Long userId, String status);
}