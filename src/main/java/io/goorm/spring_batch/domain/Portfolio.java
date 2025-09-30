package io.goorm.spring_batch.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Portfolio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_number", nullable = false)
    private String accountNumber; // 계좌번호
    
    @Column(name = "stock_code", nullable = false)
    private String stockCode; // 종목코드
    
    @Column(name = "quantity", nullable = false)
    private Long quantity; // 보유수량
    
    @Column(name = "average_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal averagePrice; // 평균단가
    
    @Column(name = "current_price", precision = 10, scale = 2)
    private BigDecimal currentPrice; // 현재가
    
    @Column(name = "market_value", precision = 15, scale = 2)
    private BigDecimal marketValue; // 평가금액
    
    @Column(name = "unrealized_pnl", precision = 15, scale = 2)
    private BigDecimal unrealizedPnl; // 평가손익
    
    @Column(name = "realized_pnl", precision = 15, scale = 2)
    private BigDecimal realizedPnl; // 실현손익
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
    }
}
