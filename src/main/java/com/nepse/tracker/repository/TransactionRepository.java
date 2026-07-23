package com.nepse.tracker.repository;

import com.nepse.tracker.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByPortfolioId(Long portfolioId);

    List<Transaction> findByPortfolioIdOrderByTransactionDateAsc(Long portfolioId);
    @Modifying
    @Transactional
    @Query("DELETE FROM Transaction t WHERE t.portfolio.id = :portfolioId AND t.stockSymbol = :symbol")
    void forceDeleteStock(@Param("portfolioId") Long portfolioId, @Param("symbol") String symbol);
}