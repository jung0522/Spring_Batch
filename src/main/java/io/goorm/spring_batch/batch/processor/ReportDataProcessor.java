package io.goorm.spring_batch.batch.processor;

import io.goorm.spring_batch.domain.Trade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportDataProcessor implements ItemProcessor<Trade, String> {
    
    @Override
    public String process(Trade trade) throws Exception {
        log.debug("리포트 데이터 처리 시작: {}", trade.getTradeId());
        
        try {
            // 1. 거래 데이터 검증
            validateTradeData(trade);
            
            // 2. 리포트 데이터 포맷팅
            String reportData = formatReportData(trade);
            
            log.debug("리포트 데이터 처리 완료: {}", trade.getTradeId());
            return reportData;
            
        } catch (Exception e) {
            log.error("리포트 데이터 처리 실패: {}, 오류: {}", trade.getTradeId(), e.getMessage());
            throw e;
        }
    }
    
    private void validateTradeData(Trade trade) {
        // 거래 데이터 유효성 검증
        if (trade.getStatus() != Trade.TradeStatus.SETTLED) {
            throw new IllegalArgumentException("리포트 대상은 정산 완료된 거래여야 합니다.");
        }
        
        if (trade.getSettlementDate() == null) {
            throw new IllegalArgumentException("정산일시는 필수입니다.");
        }
        
        if (trade.getTotalAmount() == null || trade.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException("총 거래금액이 유효하지 않습니다.");
        }
    }
    
    private String formatReportData(Trade trade) {
        // 리포트 데이터 포맷팅
        StringBuilder reportData = new StringBuilder();
        
        // CSV 형식으로 리포트 데이터 생성
        reportData.append(trade.getTradeId()).append(",");
        reportData.append(trade.getAccountNumber()).append(",");
        reportData.append(trade.getStockCode()).append(",");
        reportData.append(trade.getTradeType()).append(",");
        reportData.append(trade.getQuantity()).append(",");
        reportData.append(trade.getPrice()).append(",");
        reportData.append(trade.getTotalAmount()).append(",");
        reportData.append(trade.getCommission()).append(",");
        reportData.append(trade.getTax()).append(",");
        reportData.append(trade.getTradeDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append(",");
        reportData.append(trade.getSettlementDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append(",");
        reportData.append(trade.getStatus()).append(",");
        
        // 추가 리포트 정보
        reportData.append(calculateTradeProfit(trade)).append(",");
        reportData.append(getTradeCategory(trade)).append(",");
        reportData.append(getRiskLevel(trade));
        
        return reportData.toString();
    }
    
    private BigDecimal calculateTradeProfit(Trade trade) {
        // 거래 손익 계산 (실제로는 포트폴리오 데이터와 연동)
        if (trade.getTradeType() == Trade.TradeType.SELL) {
            // 매도 거래의 경우 손익 계산
            // 실제 구현에서는 평균단가와 비교하여 계산
            return BigDecimal.ZERO; // 임시값
        }
        return BigDecimal.ZERO;
    }
    
    private String getTradeCategory(Trade trade) {
        // 거래 카테고리 분류
        BigDecimal totalAmount = trade.getTotalAmount();
        
        if (totalAmount.compareTo(new BigDecimal("10000000")) >= 0) {
            return "대형거래";
        } else if (totalAmount.compareTo(new BigDecimal("1000000")) >= 0) {
            return "중형거래";
        } else {
            return "소형거래";
        }
    }
    
    private String getRiskLevel(Trade trade) {
        // 거래 리스크 레벨 분류
        BigDecimal totalAmount = trade.getTotalAmount();
        
        if (totalAmount.compareTo(new BigDecimal("50000000")) >= 0) {
            return "고위험";
        } else if (totalAmount.compareTo(new BigDecimal("10000000")) >= 0) {
            return "중위험";
        } else {
            return "저위험";
        }
    }
}
