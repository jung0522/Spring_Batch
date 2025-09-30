package io.goorm.spring_batch.batch.writer;

import io.goorm.spring_batch.domain.RiskMetrics;
import io.goorm.spring_batch.repository.RiskMetricsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class RiskMetricsWriter implements ItemWriter<RiskMetrics> {
    
    private final RiskMetricsRepository riskMetricsRepository;
    
    @Override
    public void write(Chunk<? extends RiskMetrics> chunk) throws Exception {
        log.info("리스크 메트릭 저장 시작: {} 건", chunk.size());
        
        try {
            // 배치로 리스크 메트릭 저장
            riskMetricsRepository.saveAll(chunk.getItems());
            
            log.info("리스크 메트릭 저장 완료: {} 건", chunk.size());
            
            // 저장된 리스크 메트릭에 대한 후처리
            for (RiskMetrics riskMetrics : chunk.getItems()) {
                postProcessRiskMetrics(riskMetrics);
            }
            
        } catch (Exception e) {
            log.error("리스크 메트릭 저장 실패: {}", e.getMessage());
            throw e;
        }
    }
    
    private void postProcessRiskMetrics(RiskMetrics riskMetrics) {
        // 리스크 메트릭 저장 후 처리 로직
        log.debug("리스크 메트릭 후처리: {} - {}", riskMetrics.getAccountNumber(), riskMetrics.getCalculationDate());
        
        // 1. 고위험 계좌 알림 (HIGH, CRITICAL 등급)
        if (riskMetrics.getRiskLevel() == RiskMetrics.RiskLevel.HIGH || 
            riskMetrics.getRiskLevel() == RiskMetrics.RiskLevel.CRITICAL) {
            sendRiskAlert(riskMetrics);
        }
        
        // 2. 리스크 임계값 초과 체크
        checkRiskThresholds(riskMetrics);
        
        // 3. 리스크 트렌드 분석 (선택적)
        // analyzeRiskTrend(riskMetrics);
    }
    
    private void sendRiskAlert(RiskMetrics riskMetrics) {
        log.warn("고위험 계좌 알림: 계좌번호={}, 리스크등급={}, VaR={}", 
                riskMetrics.getAccountNumber(), 
                riskMetrics.getRiskLevel(), 
                riskMetrics.getVar1d());
        
        // 실제 구현에서는 알림 시스템 연동
        // - 이메일 발송
        // - SMS 발송
        // - 시스템 알림
        // - 리스크 관리자 대시보드 업데이트
    }
    
    private void checkRiskThresholds(RiskMetrics riskMetrics) {
        // 리스크 임계값 체크
        BigDecimal portfolioValue = riskMetrics.getPortfolioValue();
        BigDecimal var1d = riskMetrics.getVar1d();
        
        // VaR 임계값 체크 (포트폴리오 가치의 5%)
        BigDecimal varThreshold = portfolioValue.multiply(new BigDecimal("0.05"));
        if (var1d.compareTo(varThreshold) > 0) {
            log.warn("VaR 임계값 초과: 계좌번호={}, VaR={}, 임계값={}", 
                    riskMetrics.getAccountNumber(), var1d, varThreshold);
        }
        
        // 변동성 임계값 체크 (3%)
        BigDecimal volatilityThreshold = new BigDecimal("0.03");
        if (riskMetrics.getVolatility().compareTo(volatilityThreshold) > 0) {
            log.warn("변동성 임계값 초과: 계좌번호={}, 변동성={}, 임계값={}", 
                    riskMetrics.getAccountNumber(), riskMetrics.getVolatility(), volatilityThreshold);
        }
        
        // 집중도 리스크 임계값 체크 (50%)
        BigDecimal concentrationThreshold = new BigDecimal("0.5");
        if (riskMetrics.getConcentrationRisk().compareTo(concentrationThreshold) > 0) {
            log.warn("집중도 리스크 임계값 초과: 계좌번호={}, 집중도={}, 임계값={}", 
                    riskMetrics.getAccountNumber(), riskMetrics.getConcentrationRisk(), concentrationThreshold);
        }
    }
}
