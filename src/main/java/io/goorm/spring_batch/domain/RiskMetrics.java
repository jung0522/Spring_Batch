package io.goorm.spring_batch.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "risk_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskMetrics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_number", nullable = false)
    private String accountNumber; // 계좌번호
    
    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate; // 계산일자
    
    @Column(name = "portfolio_value", precision = 15, scale = 2, nullable = false)
    private BigDecimal portfolioValue; // 포트폴리오 가치
    
    @Column(name = "var_1d", precision = 15, scale = 2)
    private BigDecimal var1d; // 1일 VaR (Value at Risk)
    
    @Column(name = "var_5d", precision = 15, scale = 2)
    private BigDecimal var5d; // 5일 VaR
    
    @Column(name = "var_10d", precision = 15, scale = 2)
    private BigDecimal var10d; // 10일 VaR
    
    @Column(name = "expected_shortfall", precision = 15, scale = 2)
    private BigDecimal expectedShortfall; // 기대부족분
    
    @Column(name = "volatility", precision = 8, scale = 4)
    private BigDecimal volatility; // 변동성
    
    @Column(name = "beta", precision = 8, scale = 4)
    private BigDecimal beta; // 베타
    
    @Column(name = "sharpe_ratio", precision = 8, scale = 4)
    private BigDecimal sharpeRatio; // 샤프 비율
    
    @Column(name = "max_drawdown", precision = 8, scale = 4)
    private BigDecimal maxDrawdown; // 최대 낙폭
    
    @Column(name = "concentration_risk", precision = 8, scale = 4)
    private BigDecimal concentrationRisk; // 집중도 리스크
    
    @Column(name = "liquidity_risk", precision = 8, scale = 4)
    private BigDecimal liquidityRisk; // 유동성 리스크
    
    @Column(name = "risk_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel; // 리스크 등급
    
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
    
    public enum RiskLevel {
        LOW,        // 낮음
        MEDIUM,     // 보통
        HIGH,       // 높음
        CRITICAL    // 위험
    }
}
