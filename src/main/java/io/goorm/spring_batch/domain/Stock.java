package io.goorm.spring_batch.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stocks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "stock_code", unique = true, nullable = false)
    private String stockCode; // 종목코드 (예: 005930)
    
    @Column(name = "stock_name", nullable = false)
    private String stockName; // 종목명 (예: 삼성전자)
    
    @Column(name = "current_price", precision = 10, scale = 2)
    private BigDecimal currentPrice; // 현재가
    
    @Column(name = "previous_close", precision = 10, scale = 2)
    private BigDecimal previousClose; // 전일종가
    
    @Column(name = "market_cap")
    private Long marketCap; // 시가총액
    
    @Column(name = "volume")
    private Long volume; // 거래량
    
    @Column(name = "sector")
    private String sector; // 업종
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
