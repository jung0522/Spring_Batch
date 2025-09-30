package io.goorm.spring_batch.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trades")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "trade_id", unique = true, nullable = false)
    private String tradeId; // 거래ID
    
    @Column(name = "account_number", nullable = false)
    private String accountNumber; // 계좌번호
    
    @Column(name = "stock_code", nullable = false)
    private String stockCode; // 종목코드
    
    @Column(name = "trade_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TradeType tradeType; // 거래유형 (BUY, SELL)
    
    @Column(name = "quantity", nullable = false)
    private Long quantity; // 수량
    
    @Column(name = "price", precision = 10, scale = 2, nullable = false)
    private BigDecimal price; // 단가
    
    @Column(name = "total_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalAmount; // 총거래금액
    
    @Column(name = "commission", precision = 10, scale = 2)
    private BigDecimal commission; // 수수료
    
    @Column(name = "tax", precision = 10, scale = 2)
    private BigDecimal tax; // 세금
    
    @Column(name = "trade_date", nullable = false)
    private LocalDateTime tradeDate; // 거래일시
    
    @Column(name = "settlement_date")
    private LocalDateTime settlementDate; // 정산일시
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TradeStatus status; // 거래상태
    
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
    
    public enum TradeType {
        BUY, SELL
    }
    
    public enum TradeStatus {
        PENDING,    // 대기
        CONFIRMED,  // 확정
        SETTLED,    // 정산완료
        CANCELLED   // 취소
    }
}
