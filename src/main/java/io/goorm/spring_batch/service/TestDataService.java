package io.goorm.spring_batch.service;

import io.goorm.spring_batch.domain.*;
import io.goorm.spring_batch.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestDataService {
    
    private final StockRepository stockRepository;
    private final TradeRepository tradeRepository;
    private final PortfolioRepository portfolioRepository;
    private final RiskMetricsRepository riskMetricsRepository;
    
    private final Random random = new Random();
    
    @Transactional
    public void generateTestData() {
        log.info("테스트 데이터 생성 시작");
        
        // 1. 주식 데이터 생성
        generateStockData();
        
        // 2. 거래 데이터 생성
        generateTradeData();
        
        // 3. 포트폴리오 데이터 생성
        generatePortfolioData();
        
        // 4. 리스크 메트릭 데이터 생성
        generateRiskMetricsData();
        
        log.info("테스트 데이터 생성 완료");
    }
    
    private void generateStockData() {
        log.info("주식 데이터 생성 중...");
        
        List<Stock> stocks = new ArrayList<>();
        String[] stockCodes = {"005930", "000660", "035420", "207940", "005380", "006400", "051910", "068270", "035720", "000270"};
        String[] stockNames = {"삼성전자", "SK하이닉스", "NAVER", "삼성바이오로직스", "현대차", "삼성SDI", "LG화학", "셀트리온", "카카오", "기아"};
        String[] sectors = {"전기전자", "전기전자", "서비스업", "의료정밀", "운수장비", "전기전자", "화학", "의료정밀", "서비스업", "운수장비"};
        
        for (int i = 0; i < stockCodes.length; i++) {
            Stock stock = Stock.builder()
                    .stockCode(stockCodes[i])
                    .stockName(stockNames[i])
                    .currentPrice(new BigDecimal(50000 + random.nextInt(100000)))
                    .previousClose(new BigDecimal(50000 + random.nextInt(100000)))
                    .marketCap(1000000000000L + (long) random.nextInt(500000000))
                    .volume(1000000L + random.nextInt(100000))
                    .sector(sectors[i])
                    .build();
            
            stocks.add(stock);
        }
        
        stockRepository.saveAll(stocks);
        log.info("주식 데이터 생성 완료: {} 건", stocks.size());
    }
    
    private void generateTradeData() {
        log.info("거래 데이터 생성 중...");
        
        List<Trade> trades = new ArrayList<>();
        String[] accountNumbers = {"1234567890", "2345678901", "3456789012", "4567890123", "5678901234"};
        String[] stockCodes = {"005930", "000660", "035420", "207940", "005380"};
        
        for (int i = 0; i < 100; i++) {
            Trade trade = Trade.builder()
                    .tradeId("TRADE" + String.format("%06d", i + 1))
                    .accountNumber(accountNumbers[random.nextInt(accountNumbers.length)])
                    .stockCode(stockCodes[random.nextInt(stockCodes.length)])
                    .tradeType(random.nextBoolean() ? Trade.TradeType.BUY : Trade.TradeType.SELL)
                    .quantity(1L + random.nextInt(100))
                    .price(new BigDecimal(10000 + random.nextInt(100000)))
                    .totalAmount(BigDecimal.ZERO) // 프로세서에서 계산됨
                    .commission(BigDecimal.ZERO) // 프로세서에서 계산됨
                    .tax(BigDecimal.ZERO) // 프로세서에서 계산됨
                    .tradeDate(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .settlementDate(null) // 정산 시 설정됨
                    .status(Trade.TradeStatus.PENDING)
                    .build();
            
            trades.add(trade);
        }
        
        tradeRepository.saveAll(trades);
        log.info("거래 데이터 생성 완료: {} 건", trades.size());
    }
    
    private void generatePortfolioData() {
        log.info("포트폴리오 데이터 생성 중...");
        
        List<Portfolio> portfolios = new ArrayList<>();
        String[] accountNumbers = {"1234567890", "2345678901", "3456789012", "4567890123", "5678901234"};
        String[] stockCodes = {"005930", "000660", "035420", "207940", "005380"};
        
        for (String accountNumber : accountNumbers) {
            for (String stockCode : stockCodes) {
                if (random.nextBoolean()) { // 50% 확률로 포트폴리오 생성
                    Portfolio portfolio = Portfolio.builder()
                            .accountNumber(accountNumber)
                            .stockCode(stockCode)
                            .quantity(1L + random.nextInt(1000))
                            .averagePrice(new BigDecimal(10000 + random.nextInt(100000)))
                            .currentPrice(new BigDecimal(10000 + random.nextInt(100000)))
                            .marketValue(BigDecimal.ZERO) // 계산됨
                            .unrealizedPnl(BigDecimal.ZERO) // 계산됨
                            .realizedPnl(BigDecimal.ZERO)
                            .build();
                    
                    portfolios.add(portfolio);
                }
            }
        }
        
        portfolioRepository.saveAll(portfolios);
        log.info("포트폴리오 데이터 생성 완료: {} 건", portfolios.size());
    }
    
    private void generateRiskMetricsData() {
        log.info("리스크 메트릭 데이터 생성 중...");
        
        List<RiskMetrics> riskMetricsList = new ArrayList<>();
        String[] accountNumbers = {"1234567890", "2345678901", "3456789012", "4567890123", "5678901234"};
        
        for (String accountNumber : accountNumbers) {
            RiskMetrics riskMetrics = RiskMetrics.builder()
                    .accountNumber(accountNumber)
                    .calculationDate(java.time.LocalDate.now().minusDays(1))
                    .portfolioValue(new BigDecimal(10000000 + random.nextInt(100000000)))
                    .var1d(new BigDecimal(100000 + random.nextInt(1000000)))
                    .var5d(new BigDecimal(200000 + random.nextInt(2000000)))
                    .var10d(new BigDecimal(300000 + random.nextInt(3000000)))
                    .expectedShortfall(new BigDecimal(120000 + random.nextInt(1200000)))
                    .volatility(new BigDecimal("0.02").add(new BigDecimal(random.nextGaussian() * 0.01)))
                    .beta(new BigDecimal("1.0").add(new BigDecimal(random.nextGaussian() * 0.3)))
                    .sharpeRatio(new BigDecimal("1.5").add(new BigDecimal(random.nextGaussian() * 0.5)))
                    .maxDrawdown(new BigDecimal("0.15").add(new BigDecimal(random.nextGaussian() * 0.05)))
                    .concentrationRisk(new BigDecimal("0.3").add(new BigDecimal(random.nextGaussian() * 0.1)))
                    .liquidityRisk(new BigDecimal("0.1").add(new BigDecimal(random.nextGaussian() * 0.05)))
                    .riskLevel(RiskMetrics.RiskLevel.values()[random.nextInt(RiskMetrics.RiskLevel.values().length)])
                    .build();
            
            riskMetricsList.add(riskMetrics);
        }
        
        riskMetricsRepository.saveAll(riskMetricsList);
        log.info("리스크 메트릭 데이터 생성 완료: {} 건", riskMetricsList.size());
    }
}
