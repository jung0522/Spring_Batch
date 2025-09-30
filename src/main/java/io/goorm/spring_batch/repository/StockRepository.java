package io.goorm.spring_batch.repository;

import io.goorm.spring_batch.domain.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    
    Optional<Stock> findByStockCode(String stockCode);
    
    List<Stock> findBySector(String sector);
    
    @Query("SELECT s FROM Stock s WHERE s.volume > :minVolume ORDER BY s.volume DESC")
    List<Stock> findHighVolumeStocks(@Param("minVolume") Long minVolume);
    
    @Query("SELECT s FROM Stock s WHERE s.marketCap > :minMarketCap ORDER BY s.marketCap DESC")
    List<Stock> findLargeCapStocks(@Param("minMarketCap") Long minMarketCap);
}
