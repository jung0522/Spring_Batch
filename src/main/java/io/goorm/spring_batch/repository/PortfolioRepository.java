package io.goorm.spring_batch.repository;

import io.goorm.spring_batch.domain.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    
    List<Portfolio> findByAccountNumber(String accountNumber);
    
    Portfolio findByAccountNumberAndStockCode(String accountNumber, String stockCode);
    
    @Query("SELECT p FROM Portfolio p WHERE p.accountNumber = :accountNumber AND p.quantity > 0")
    List<Portfolio> findActivePositionsByAccount(@Param("accountNumber") String accountNumber);
    
    @Query("SELECT SUM(p.marketValue) FROM Portfolio p WHERE p.accountNumber = :accountNumber")
    Long getTotalMarketValueByAccount(@Param("accountNumber") String accountNumber);
    
    @Query("SELECT SUM(p.unrealizedPnl) FROM Portfolio p WHERE p.accountNumber = :accountNumber")
    Long getTotalUnrealizedPnlByAccount(@Param("accountNumber") String accountNumber);
    
    @Query("SELECT p FROM Portfolio p WHERE p.unrealizedPnl < :threshold")
    List<Portfolio> findLossPositions(@Param("threshold") Long threshold);
}
