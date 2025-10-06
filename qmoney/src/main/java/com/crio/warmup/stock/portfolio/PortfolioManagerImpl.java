
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;

import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {

  private RestTemplate restTemplate;
  private String apiToken = "0e6fec80a31016786ffd7687f1623e4439574d8d";
  private StockQuotesService stockQuoteService;



  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility
  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  protected PortfolioManagerImpl(StockQuotesService stockQuoteService) {
    this.stockQuoteService = stockQuoteService;
  }


  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF

  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades, LocalDate endDate) throws StockQuoteServiceException {
    
    List<AnnualizedReturn> annualizedReturnsList = new ArrayList<>();

    for(PortfolioTrade tr: portfolioTrades) {
      annualizedReturnsList.add(extracted(endDate, tr));
    }

    return annualizedReturnsList.stream().sorted(getComparator()).collect(Collectors.toList());

  }
  
  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturnParallel(List<PortfolioTrade> portfolioTrades, LocalDate endDate, int numThreads) throws InterruptedException, StockQuoteServiceException {

    ExecutorService threadPool = Executors.newFixedThreadPool(numThreads);
    List<Future<AnnualizedReturn>> futures = new ArrayList<>();
    List<AnnualizedReturn> annualizedReturnsList = new ArrayList<>();

    for(PortfolioTrade tr: portfolioTrades) {
      Future<AnnualizedReturn> annualizedReturnFuture = threadPool.submit(() -> extracted(endDate, tr));
      futures.add(annualizedReturnFuture);
    }

    for(Future<AnnualizedReturn> future: futures) {
      
      try {

        annualizedReturnsList.add(future.get());

      } catch(ExecutionException e) {

        Throwable cause = e.getCause();
        throw new StockQuoteServiceException("Exception Occured in Stock Quote Service API:", cause);

      } catch(InterruptedException e) {

        throw e;
      }
    }
    threadPool.shutdown();
    return annualizedReturnsList.stream().sorted(getComparator()).collect(Collectors.toList());
    
  }

  private AnnualizedReturn extracted(LocalDate endDate, PortfolioTrade tr) throws StockQuoteServiceException {
    List<Candle> candlesForTrade;
    try {
      candlesForTrade = stockQuoteService.getStockQuote(tr.getSymbol(), tr.getPurchaseDate(), endDate);
      return calculateAnnualizedReturns(endDate, tr, getOpeningPriceOnStartDate(candlesForTrade), getClosingPriceOnEndDate(candlesForTrade));
      
    } catch (JsonProcessingException e) {
      e.printStackTrace();
      throw new RuntimeException(e);
    }
  }

  private Double getOpeningPriceOnStartDate(List<Candle> candles) {
     
    return candles.size() != 0 ? candles.get(0).getOpen() : 0.0;
  }
     


  private Double getClosingPriceOnEndDate(List<Candle> candles) {

     return candles.size() != 0 ? candles.get(candles.size()-1).getClose() : 0.0;
  }

  private AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {

      if(trade.getPurchaseDate().isAfter(endDate))
        throw new RuntimeException("End date is before the stock purchase date!");
      Double totalReturns = (sellPrice - buyPrice)/buyPrice;
      Double numOfYears = trade.getPurchaseDate().until(endDate, ChronoUnit.DAYS) / 365.25;
      Double annualizedReturns = Math.pow((sellPrice/buyPrice), (1/numOfYears)) - 1;
        
      return new AnnualizedReturn(trade.getSymbol(), annualizedReturns, totalReturns);
  }

  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
      ParameterizedTypeReference<List<TiingoCandle>> responseType = new ParameterizedTypeReference<List<TiingoCandle>>() {};
      List<TiingoCandle> candles = restTemplate.exchange(
        buildUri(symbol, from, to), 
        HttpMethod.GET, 
        null, 
        responseType
        ).getBody();

      List<Candle> candlesList = new ArrayList<>(candles);
      return candlesList;
  }

  private String getApiToken() {
    return this.apiToken;
  }

  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
       String uriTemplate = "https://api.tiingo.com/tiingo/daily/"+symbol+"/prices?startDate="+startDate.toString()+"&endDate="+endDate.toString()+"&token="+getApiToken();

      return uriTemplate;
  }

  // ¶TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Modify the function #getStockQuote and start delegating to calls to
  //  stockQuoteService provided via newly added constructor of the class.
  //  You also have a liberty to completely get rid of that function itself, however, make sure
  //  that you do not delete the #getStockQuote function.

}
