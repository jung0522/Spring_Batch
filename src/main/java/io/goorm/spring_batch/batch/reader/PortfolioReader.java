package io.goorm.spring_batch.batch.reader;

import io.goorm.spring_batch.domain.Portfolio;
import io.goorm.spring_batch.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PortfolioReader implements ItemReader<Portfolio> {
    
    private final PortfolioRepository portfolioRepository;
    private Iterator<Portfolio> portfolioIterator;
    private int currentPage = 0;
    private final int pageSize = 100;
    
    @Override
    public Portfolio read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        
        // 첫 번째 호출 시 데이터 로드
        if (portfolioIterator == null) {
            loadPortfolioData();
        }
        
        // 다음 포트폴리오 데이터 반환
        if (portfolioIterator.hasNext()) {
            Portfolio portfolio = portfolioIterator.next();
            log.debug("포트폴리오 데이터 읽기: {} - {}", portfolio.getAccountNumber(), portfolio.getStockCode());
            return portfolio;
        }
        
        // 현재 페이지의 데이터가 끝났으면 다음 페이지 로드
        List<Portfolio> nextPageData = loadNextPage();
        if (!nextPageData.isEmpty()) {
            portfolioIterator = nextPageData.iterator();
            return portfolioIterator.next();
        }
        
        // 모든 데이터 처리 완료
        log.info("모든 포트폴리오 데이터 처리 완료");
        return null;
    }
    
    private void loadPortfolioData() {
        log.info("포트폴리오 데이터 로드 시작");
        
        // 처리 대상: 보유수량이 0보다 큰 포트폴리오
        Pageable pageable = PageRequest.of(currentPage, pageSize);
        List<Portfolio> portfolios = portfolioRepository.findAll();
        
        // 보유수량이 0보다 큰 포트폴리오만 필터링
        portfolios = portfolios.stream()
                .filter(p -> p.getQuantity() > 0)
                .toList();
        
        if (!portfolios.isEmpty()) {
            portfolioIterator = portfolios.iterator();
            log.info("처리 대상 포트폴리오 데이터: {} 건", portfolios.size());
        } else {
            log.info("처리할 포트폴리오 데이터가 없습니다.");
        }
    }
    
    private List<Portfolio> loadNextPage() {
        currentPage++;
        Pageable pageable = PageRequest.of(currentPage, pageSize);
        List<Portfolio> portfolios = portfolioRepository.findAll();
        
        // 보유수량이 0보다 큰 포트폴리오만 필터링
        portfolios = portfolios.stream()
                .filter(p -> p.getQuantity() > 0)
                .toList();
        
        if (!portfolios.isEmpty()) {
            log.info("다음 페이지 포트폴리오 데이터 로드: {} 건", portfolios.size());
        }
        
        return portfolios;
    }
}
