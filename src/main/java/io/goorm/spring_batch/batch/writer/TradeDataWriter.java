package io.goorm.spring_batch.batch.writer;

import io.goorm.spring_batch.domain.Trade;
import io.goorm.spring_batch.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TradeDataWriter implements ItemWriter<Trade> {
    
    private final TradeRepository tradeRepository;
    
    @Override
    public void write(Chunk<? extends Trade> chunk) throws Exception {
        log.info("거래 데이터 저장 시작: {} 건", chunk.size());
        
        try {
            // 배치로 거래 데이터 저장
            tradeRepository.saveAll(chunk.getItems());
            
            log.info("거래 데이터 저장 완료: {} 건", chunk.size());
            
            // 저장된 거래 데이터에 대한 후처리
            for (Trade trade : chunk.getItems()) {
                postProcessTrade(trade);
            }
            
        } catch (Exception e) {
            log.error("거래 데이터 저장 실패: {}", e.getMessage());
            throw e;
        }
    }
    
    private void postProcessTrade(Trade trade) {
        // 거래 완료 후 처리 로직
        log.debug("거래 후처리: {}", trade.getTradeId());
        
        // 1. 거래 알림 발송 (선택적)
        // sendTradeNotification(trade);
        
        // 2. 실시간 시장 데이터 업데이트 (선택적)
        // updateMarketData(trade);
        
        // 3. 리스크 모니터링 (선택적)
        // triggerRiskMonitoring(trade);
    }
}
