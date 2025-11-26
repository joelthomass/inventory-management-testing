package com.iiitb.inventorymanagement.repository;

import com.iiitb.inventorymanagement.model.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    List<StockTransaction> findByProductId(Long productId);

    List<StockTransaction> findByType(StockTransaction.TransactionType type);

    List<StockTransaction> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);

    List<StockTransaction> findByPerformedBy(String performedBy);
}