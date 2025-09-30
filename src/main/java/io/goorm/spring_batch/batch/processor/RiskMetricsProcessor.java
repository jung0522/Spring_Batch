package io.goorm.spring_batch.batch.processor;

import io.goorm.spring_batch.domain.Portfolio;
import io.goorm.spring_batch.domain.RiskMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class RiskMetricsProcessor implements ItemProcessor<Portfolio, RiskMetrics> {
    
    private final Random random = new Random();
    
    @Override
    public RiskMetrics process(Portfolio portfolio) throws Exception {
        log.debug("리스크 메트릭 계산 시작: {} - {}", portfolio.getAccountNumber(), portfolio.getStockCode());
        
        try {
            RiskMetrics riskMetrics = RiskMetrics.builder()
                    .accountNumber(portfolio.getAccountNumber())
                    .calculationDate(LocalDate.now())
                    .portfolioValue(portfolio.getMarketValue())
                    .build();
            
            // 1. VaR 계산 (Value at Risk)
            calculateVaR(riskMetrics, portfolio);
            
            // 2. 변동성 계산
            calculateVolatility(riskMetrics, portfolio);
            
            // 3. 베타 계산
            calculateBeta(riskMetrics, portfolio);
            
            // 4. 샤프 비율 계산
            calculateSharpeRatio(riskMetrics, portfolio);
            
            // 5. 최대 낙폭 계산
            calculateMaxDrawdown(riskMetrics, portfolio);
            
            // 6. 집중도 리스크 계산
            calculateConcentrationRisk(riskMetrics, portfolio);
            
            // 7. 유동성 리스크 계산
            calculateLiquidityRisk(riskMetrics, portfolio);
            
            // 8. 리스크 등급 결정
            determineRiskLevel(riskMetrics);
            
            log.debug("리스크 메트릭 계산 완료: {} - {}", portfolio.getAccountNumber(), portfolio.getStockCode());
            return riskMetrics;
            
        } catch (Exception e) {
            log.error("리스크 메트릭 계산 실패: {} - {}, 오류: {}", 
                     portfolio.getAccountNumber(), portfolio.getStockCode(), e.getMessage());
            throw e;
        }
    }
    
    private void calculateVaR(RiskMetrics riskMetrics, Portfolio portfolio) {
        // VaR 계산 (95% 신뢰구간, 1일, 5일, 10일)
        BigDecimal portfolioValue = portfolio.getMarketValue();
        BigDecimal volatility = new BigDecimal("0.02"); // 2% 일일 변동성 가정
        
        // 1일 VaR (95% 신뢰구간 = 1.645 * 변동성)
        BigDecimal var1d = portfolioValue.multiply(volatility).multiply(new BigDecimal("1.645"));
        riskMetrics.setVar1d(var1d);
        
        // 5일 VaR (제곱근 법칙 적용)
        BigDecimal var5d = var1d.multiply(new BigDecimal(Math.sqrt(5)));
        riskMetrics.setVar5d(var5d);
        
        // 10일 VaR
        BigDecimal var10d = var1d.multiply(new BigDecimal(Math.sqrt(10)));
        riskMetrics.setVar10d(var10d);
        
        // 기대부족분 (Expected Shortfall) - VaR의 1.2배로 가정
        BigDecimal expectedShortfall = var1d.multiply(new BigDecimal("1.2"));
        riskMetrics.setExpectedShortfall(expectedShortfall);
    }
    
    private void calculateVolatility(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 변동성 계산 (실제로는 과거 데이터를 기반으로 계산)
        // 여기서는 시뮬레이션 값 사용
        BigDecimal volatility = new BigDecimal("0.02").add(
                new BigDecimal(random.nextGaussian() * 0.005)
        ).setScale(4, RoundingMode.HALF_UP);
        
        riskMetrics.setVolatility(volatility);
    }
    
    private void calculateBeta(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 베타 계산 (시장 대비 민감도)
        // 실제로는 시장 지수와의 상관관계를 계산
        BigDecimal beta = new BigDecimal("1.0").add(
                new BigDecimal(random.nextGaussian() * 0.3)
        ).setScale(4, RoundingMode.HALF_UP);
        
        riskMetrics.setBeta(beta);
    }
    
    private void calculateSharpeRatio(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 샤프 비율 계산 (초과수익률 / 변동성)
        BigDecimal riskFreeRate = new BigDecimal("0.03"); // 3% 무위험 수익률
        BigDecimal expectedReturn = new BigDecimal("0.08"); // 8% 기대수익률
        BigDecimal excessReturn = expectedReturn.subtract(riskFreeRate);
        
        BigDecimal sharpeRatio = excessReturn.divide(riskMetrics.getVolatility(), 4, RoundingMode.HALF_UP);
        riskMetrics.setSharpeRatio(sharpeRatio);
    }
    
    private void calculateMaxDrawdown(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 최대 낙폭 계산 (실제로는 과거 데이터를 기반으로 계산)
        BigDecimal maxDrawdown = new BigDecimal("0.15").add(
                new BigDecimal(random.nextGaussian() * 0.05)
        ).setScale(4, RoundingMode.HALF_UP);
        
        riskMetrics.setMaxDrawdown(maxDrawdown);
    }
    
    private void calculateConcentrationRisk(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 집중도 리스크 계산 (단일 종목 집중도)
        // 실제로는 포트폴리오 전체를 분석해야 함
        BigDecimal concentrationRisk = new BigDecimal("0.3").add(
                new BigDecimal(random.nextGaussian() * 0.1)
        ).setScale(4, RoundingMode.HALF_UP);
        
        riskMetrics.setConcentrationRisk(concentrationRisk);
    }
    
    private void calculateLiquidityRisk(RiskMetrics riskMetrics, Portfolio portfolio) {
        // 유동성 리스크 계산 (거래량 기반)
        // 실제로는 거래량과 시장 깊이를 분석
        BigDecimal liquidityRisk = new BigDecimal("0.1").add(
                new BigDecimal(random.nextGaussian() * 0.05)
        ).setScale(4, RoundingMode.HALF_UP);
        
        riskMetrics.setLiquidityRisk(liquidityRisk);
    }
    
    private void determineRiskLevel(RiskMetrics riskMetrics) {
        // 리스크 등급 결정
        BigDecimal var1d = riskMetrics.getVar1d();
        BigDecimal portfolioValue = riskMetrics.getPortfolioValue();
        
        // VaR가 포트폴리오 가치의 5% 이상이면 HIGH, 10% 이상이면 CRITICAL
        BigDecimal varRatio = var1d.divide(portfolioValue, 4, RoundingMode.HALF_UP);
        
        if (varRatio.compareTo(new BigDecimal("0.10")) >= 0) {
            riskMetrics.setRiskLevel(RiskMetrics.RiskLevel.CRITICAL);
        } else if (varRatio.compareTo(new BigDecimal("0.05")) >= 0) {
            riskMetrics.setRiskLevel(RiskMetrics.RiskLevel.HIGH);
        } else if (varRatio.compareTo(new BigDecimal("0.02")) >= 0) {
            riskMetrics.setRiskLevel(RiskMetrics.RiskLevel.MEDIUM);
        } else {
            riskMetrics.setRiskLevel(RiskMetrics.RiskLevel.LOW);
        }
    }
}
