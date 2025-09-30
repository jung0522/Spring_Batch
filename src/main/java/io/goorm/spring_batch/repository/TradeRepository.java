package io.goorm.spring_batch.repository;

import io.goorm.spring_batch.domain.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    
    List<Trade> findByAccountNumber(String accountNumber);
    
    List<Trade> findByStockCode(String stockCode);
    
    List<Trade> findByTradeDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Trade> findByStatus(Trade.TradeStatus status);
    
    @Query("SELECT t FROM Trade t WHERE t.accountNumber = :accountNumber AND t.tradeDate BETWEEN :startDate AND :endDate")
    List<Trade> findByAccountAndDateRange(@Param("accountNumber") String accountNumber, 
                                         @Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Trade t WHERE t.stockCode = :stockCode AND t.tradeDate BETWEEN :startDate AND :endDate")
    List<Trade> findByStockAndDateRange(@Param("stockCode") String stockCode, 
                                       @Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(t.totalAmount) FROM Trade t WHERE t.accountNumber = :accountNumber AND t.tradeDate BETWEEN :startDate AND :endDate")
    Long getTotalTradeAmountByAccountAndDateRange(@Param("accountNumber") String accountNumber, 
                                                 @Param("startDate") LocalDateTime startDate, 
                                                 @Param("endDate") LocalDateTime endDate);
}
