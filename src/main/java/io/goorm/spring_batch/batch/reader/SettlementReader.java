package io.goorm.spring_batch.batch.reader;

import io.goorm.spring_batch.domain.Trade;
import io.goorm.spring_batch.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementReader implements ItemReader<Trade> {
    
    private final TradeRepository tradeRepository;
    private Iterator<Trade> tradeIterator;
    private int currentPage = 0;
    private final int pageSize = 500;
    
    @Override
    public Trade read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        
        // 첫 번째 호출 시 데이터 로드
        if (tradeIterator == null) {
            loadSettlementData();
        }
        
        // 다음 정산 대상 거래 데이터 반환
        if (tradeIterator.hasNext()) {
            Trade trade = tradeIterator.next();
            log.debug("정산 대상 거래 데이터 읽기: {}", trade.getTradeId());
            return trade;
        }
        
        // 현재 페이지의 데이터가 끝났으면 다음 페이지 로드
        List<Trade> nextPageData = loadNextPage();
        if (!nextPageData.isEmpty()) {
            tradeIterator = nextPageData.iterator();
            return tradeIterator.next();
        }
        
        // 모든 데이터 처리 완료
        log.info("모든 정산 대상 거래 데이터 처리 완료");
        return null;
    }
    
    private void loadSettlementData() {
        log.info("정산 대상 거래 데이터 로드 시작");
        
        // 처리 대상: 확정 상태의 거래 데이터 (정산 미완료)
        Pageable pageable = PageRequest.of(currentPage, pageSize);
        List<Trade> trades = tradeRepository.findByStatus(Trade.TradeStatus.CONFIRMED);
        
        // 정산일이 오늘인 거래만 필터링
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow = today.plusDays(1);
        
        trades = trades.stream()
                .filter(trade -> trade.getSettlementDate() == null || 
                               (trade.getSettlementDate().isAfter(today) && trade.getSettlementDate().isBefore(tomorrow)))
                .toList();
        
        if (!trades.isEmpty()) {
            tradeIterator = trades.iterator();
            log.info("정산 대상 거래 데이터: {} 건", trades.size());
        } else {
            log.info("정산할 거래 데이터가 없습니다.");
        }
    }
    
    private List<Trade> loadNextPage() {
        currentPage++;
        Pageable pageable = PageRequest.of(currentPage, pageSize);
        List<Trade> trades = tradeRepository.findByStatus(Trade.TradeStatus.CONFIRMED);
        
        // 정산일이 오늘인 거래만 필터링
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow = today.plusDays(1);
        
        trades = trades.stream()
                .filter(trade -> trade.getSettlementDate() == null || 
                               (trade.getSettlementDate().isAfter(today) && trade.getSettlementDate().isBefore(tomorrow)))
                .toList();
        
        if (!trades.isEmpty()) {
            log.info("다음 페이지 정산 대상 거래 데이터 로드: {} 건", trades.size());
        }
        
        return trades;
    }
}
