package io.goorm.spring_batch.batch.writer;

import io.goorm.spring_batch.domain.Trade;
import io.goorm.spring_batch.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementWriter implements ItemWriter<Trade> {
    
    private final TradeRepository tradeRepository;
    
    @Override
    public void write(Chunk<? extends Trade> chunk) throws Exception {
        log.info("정산 데이터 저장 시작: {} 건", chunk.size());
        
        try {
            // 배치로 정산 데이터 저장
            tradeRepository.saveAll(chunk.getItems());
            
            log.info("정산 데이터 저장 완료: {} 건", chunk.size());
            
            // 저장된 정산 데이터에 대한 후처리
            for (Trade trade : chunk.getItems()) {
                postProcessSettlement(trade);
            }
            
            // 정산 통계 생성
            generateSettlementStatistics(chunk.getItems());
            
        } catch (Exception e) {
            log.error("정산 데이터 저장 실패: {}", e.getMessage());
            throw e;
        }
    }
    
    private void postProcessSettlement(Trade trade) {
        // 정산 완료 후 처리 로직
        log.debug("정산 후처리: {}", trade.getTradeId());
        
        // 1. 정산 완료 알림 발송
        sendSettlementNotification(trade);
        
        // 2. 포트폴리오 업데이트 트리거
        triggerPortfolioUpdate(trade);
        
        // 3. 정산 내역 기록
        recordSettlementHistory(trade);
    }
    
    private void sendSettlementNotification(Trade trade) {
        // 정산 완료 알림 발송
        log.info("정산 완료 알림: 거래ID={}, 계좌번호={}, 종목코드={}, 거래유형={}, 정산금액={}", 
                trade.getTradeId(), 
                trade.getAccountNumber(), 
                trade.getStockCode(), 
                trade.getTradeType(), 
                trade.getTotalAmount());
        
        // 실제 구현에서는 알림 시스템 연동
        // - SMS 발송
        // - 이메일 발송
        // - 앱 푸시 알림
        // - 고객 포털 알림
    }
    
    private void triggerPortfolioUpdate(Trade trade) {
        // 포트폴리오 업데이트 트리거
        log.debug("포트폴리오 업데이트 트리거: {}", trade.getTradeId());
        
        // 실제 구현에서는 포트폴리오 업데이트 배치 작업 트리거
        // - 비동기 처리
        // - 메시지 큐 활용
        // - 이벤트 기반 처리
    }
    
    private void recordSettlementHistory(Trade trade) {
        // 정산 내역 기록
        log.debug("정산 내역 기록: {}", trade.getTradeId());
        
        // 실제 구현에서는 정산 내역 테이블에 기록
        // - 정산 일시
        // - 정산 금액
        // - 정산 상태
        // - 오류 정보 (있는 경우)
    }
    
    private void generateSettlementStatistics(List<? extends Trade> trades) {
        // 정산 통계 생성
        long totalCount = trades.size();
        long buyCount = trades.stream().filter(t -> t.getTradeType() == Trade.TradeType.BUY).count();
        long sellCount = trades.stream().filter(t -> t.getTradeType() == Trade.TradeType.SELL).count();
        
        log.info("=== 정산 통계 ===");
        log.info("총 정산 건수: {} 건", totalCount);
        log.info("매수 정산: {} 건", buyCount);
        log.info("매도 정산: {} 건", sellCount);
        log.info("정산 완료 시간: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
}
