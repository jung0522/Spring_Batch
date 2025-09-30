package io.goorm.spring_batch.batch.processor;

import io.goorm.spring_batch.domain.Trade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementProcessor implements ItemProcessor<Trade, Trade> {
    
    @Override
    public Trade process(Trade trade) throws Exception {
        log.debug("정산 처리 시작: {}", trade.getTradeId());
        
        try {
            // 1. 정산 데이터 검증
            validateSettlementData(trade);
            
            // 2. 정산 금액 계산
            calculateSettlementAmount(trade);
            
            // 3. 정산 일시 설정
            setSettlementDateTime(trade);
            
            // 4. 정산 상태 업데이트
            trade.setStatus(Trade.TradeStatus.SETTLED);
            trade.setUpdatedAt(LocalDateTime.now());
            
            log.debug("정산 처리 완료: {}", trade.getTradeId());
            return trade;
            
        } catch (Exception e) {
            log.error("정산 처리 실패: {}, 오류: {}", trade.getTradeId(), e.getMessage());
            // 정산 실패 시 거래 상태를 취소로 변경
            trade.setStatus(Trade.TradeStatus.CANCELLED);
            throw e;
        }
    }
    
    private void validateSettlementData(Trade trade) {
        // 정산 데이터 유효성 검증
        if (trade.getStatus() != Trade.TradeStatus.CONFIRMED) {
            throw new IllegalArgumentException("정산 대상은 확정된 거래여야 합니다.");
        }
        
        if (trade.getTotalAmount() == null || trade.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException("총 거래금액이 유효하지 않습니다.");
        }
        
        if (trade.getAccountNumber() == null || trade.getAccountNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("계좌번호는 필수입니다.");
        }
        
        if (trade.getStockCode() == null || trade.getStockCode().trim().isEmpty()) {
            throw new IllegalArgumentException("종목코드는 필수입니다.");
        }
    }
    
    private void calculateSettlementAmount(Trade trade) {
        // 정산 금액 계산
        // 매수: 총거래금액 + 수수료 + 세금
        // 매도: 총거래금액 - 수수료 - 세금
        
        if (trade.getTradeType() == Trade.TradeType.BUY) {
            // 매수 거래: 계좌에서 차감
            log.debug("매수 거래 정산: 계좌에서 {} 원 차감", trade.getTotalAmount());
        } else {
            // 매도 거래: 계좌에 입금
            log.debug("매도 거래 정산: 계좌에 {} 원 입금", trade.getTotalAmount());
        }
        
        // 실제 정산 시스템과의 연동 로직
        // 1. 은행 시스템 연동
        // 2. 증권사 시스템 연동
        // 3. 정산소 시스템 연동
    }
    
    private void setSettlementDateTime(Trade trade) {
        // 정산 일시 설정
        LocalDateTime now = LocalDateTime.now();
        trade.setSettlementDate(now);
        
        // 정산 시간대별 처리
        int hour = now.getHour();
        if (hour >= 9 && hour < 15) {
            // 장중 정산
            log.debug("장중 정산 처리: {}", trade.getTradeId());
        } else if (hour >= 15 && hour < 18) {
            // 장후 정산
            log.debug("장후 정산 처리: {}", trade.getTradeId());
        } else {
            // 야간 정산
            log.debug("야간 정산 처리: {}", trade.getTradeId());
        }
    }
}
