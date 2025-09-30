package io.goorm.spring_batch.batch.processor;

import io.goorm.spring_batch.domain.Trade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TradeDataProcessor implements ItemProcessor<Trade, Trade> {
    
    @Override
    public Trade process(Trade trade) throws Exception {
        log.debug("거래 데이터 처리 시작: {}", trade.getTradeId());
        
        try {
            // 1. 거래 데이터 검증
            validateTrade(trade);
            
            // 2. 수수료 계산
            calculateCommission(trade);
            
            // 3. 세금 계산
            calculateTax(trade);
            
            // 4. 총 거래금액 재계산
            recalculateTotalAmount(trade);
            
            // 5. 거래 상태를 확정으로 변경
            trade.setStatus(Trade.TradeStatus.CONFIRMED);
            trade.setUpdatedAt(LocalDateTime.now());
            
            log.debug("거래 데이터 처리 완료: {}", trade.getTradeId());
            return trade;
            
        } catch (Exception e) {
            log.error("거래 데이터 처리 실패: {}, 오류: {}", trade.getTradeId(), e.getMessage());
            trade.setStatus(Trade.TradeStatus.CANCELLED);
            throw e;
        }
    }
    
    private void validateTrade(Trade trade) {
        // 거래 데이터 유효성 검증
        if (trade.getQuantity() <= 0) {
            throw new IllegalArgumentException("거래 수량은 0보다 커야 합니다.");
        }
        
        if (trade.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("거래 단가는 0보다 커야 합니다.");
        }
        
        if (trade.getAccountNumber() == null || trade.getAccountNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("계좌번호는 필수입니다.");
        }
        
        if (trade.getStockCode() == null || trade.getStockCode().trim().isEmpty()) {
            throw new IllegalArgumentException("종목코드는 필수입니다.");
        }
    }
    
    private void calculateCommission(Trade trade) {
        // 수수료 계산 로직 (거래금액의 0.015%)
        BigDecimal totalAmount = trade.getPrice().multiply(BigDecimal.valueOf(trade.getQuantity()));
        BigDecimal commission = totalAmount.multiply(new BigDecimal("0.00015"));
        
        // 최소 수수료 1,000원, 최대 수수료 100,000원
        commission = commission.max(new BigDecimal("1000"));
        commission = commission.min(new BigDecimal("100000"));
        
        trade.setCommission(commission);
    }
    
    private void calculateTax(Trade trade) {
        // 매도 거래에 대해서만 증권거래세 계산 (거래금액의 0.23%)
        if (trade.getTradeType() == Trade.TradeType.SELL) {
            BigDecimal totalAmount = trade.getPrice().multiply(BigDecimal.valueOf(trade.getQuantity()));
            BigDecimal tax = totalAmount.multiply(new BigDecimal("0.0023"));
            trade.setTax(tax);
        } else {
            trade.setTax(BigDecimal.ZERO);
        }
    }
    
    private void recalculateTotalAmount(Trade trade) {
        // 총 거래금액 = (단가 × 수량) + 수수료 + 세금
        BigDecimal baseAmount = trade.getPrice().multiply(BigDecimal.valueOf(trade.getQuantity()));
        BigDecimal totalAmount = baseAmount.add(trade.getCommission()).add(trade.getTax());
        
        trade.setTotalAmount(totalAmount);
    }
}
