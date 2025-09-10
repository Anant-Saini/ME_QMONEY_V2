package com.crio.warmup.stock;


import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.crio.warmup.stock.portfolio.PortfolioManager;
import com.crio.warmup.stock.portfolio.PortfolioManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.core.net.SocketPerformancePreferences;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;


public class PortfolioManagerApplication {

  /* -------------------------------------- Milestone 1 ---------------------------------------------------------------------------------- */

  public static List<String> mainReadFile(String[] args) throws IOException, URISyntaxException {
    File tradesFile = resolveFileFromResources(args[0]);
    List<String> symbolList = new ArrayList<String>();
    PortfolioTrade[] trades = getObjectMapper().readValue(tradesFile, PortfolioTrade[].class);
    for(PortfolioTrade tr: trades) {
      symbolList.add(tr.getSymbol());
    }
     return symbolList;
  }

  private static void printJsonObject(Object object) throws IOException {
    Logger logger = Logger.getLogger(PortfolioManagerApplication.class.getCanonicalName());
    ObjectMapper mapper = new ObjectMapper();
    logger.info(mapper.writeValueAsString(object));
  }

  private static File resolveFileFromResources(String filename) throws URISyntaxException {
    return Paths.get(
        Thread.currentThread().getContextClassLoader().getResource(filename).toURI()).toFile();
  }

  private static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }

  public static List<String> debugOutputs() {

     String valueOfArgument0 = "trades.json";
     String resultOfResolveFilePathArgs0 = "/home/crio-user/workspace/anantsaini-india-ME_QMONEY_V2/qmoney/bin/main/trades.json";
     String toStringOfObjectMapper = "com.fasterxml.jackson.databind.ObjectMapper@1573f9fc";
     String functionNameFromTestFileInStackTrace = "mainReadFile";
     String lineNumberFromTestFileInStackTrace = "29";


    return Arrays.asList(new String[]{valueOfArgument0, resultOfResolveFilePathArgs0,
        toStringOfObjectMapper, functionNameFromTestFileInStackTrace,
        lineNumberFromTestFileInStackTrace});
  }

  /* ------------------------------------------------- Milestone 2 ------------------------------------------------------------------- */

  public static List<String> mainReadQuotes(String[] args) throws IOException, URISyntaxException {
     
    List<TotalReturnsDto> totalReturnsDtos = returnTRDListFromSymbolList(readTradesFromJson(args[0]), LocalDate.parse(args[1]));
    List<String> symbolListInAscOrderOfClosingPrice = new ArrayList<String>();
    totalReturnsDtos.sort(trdComparatorByClosingPrice);

    for(TotalReturnsDto trd: totalReturnsDtos)
      symbolListInAscOrderOfClosingPrice.add(trd.getSymbol());

    return symbolListInAscOrderOfClosingPrice;
  }

  public static List<TotalReturnsDto> returnTRDListFromSymbolList(List<PortfolioTrade> trades, LocalDate endDate) throws RuntimeException, URISyntaxException {
    
    RestTemplate restTemplate = new RestTemplate();
    List<TotalReturnsDto> totalReturnsDtos = new ArrayList<TotalReturnsDto>();
    
     for(PortfolioTrade pt: trades) {

      if(pt.getPurchaseDate().isAfter(endDate))
        throw new RuntimeException();
      
      TiingoCandle[] candles = restTemplate.exchange(
        prepareUrl(pt, endDate, getToken()), 
        HttpMethod.GET, 
        null, 
        TiingoCandle[].class
        ).getBody();
      
      //System.out.println(candles.toString());
      if(candles.length != 0)
       totalReturnsDtos.add( new TotalReturnsDto(pt.getSymbol(), candles[candles.length-1].getClose()) );

     }

    return totalReturnsDtos;
  }

  public static Comparator<TotalReturnsDto> trdComparatorByClosingPrice = new Comparator<TotalReturnsDto>() {

    @Override
    public int compare(TotalReturnsDto trd1, TotalReturnsDto trd2) {
      return trd1.getClosingPrice().compareTo(trd2.getClosingPrice());
    }
  };

  // TODO:
  //  After refactor, make sure that the tests pass by using these two commands
  //  ./gradlew test --tests PortfolioManagerApplicationTest.readTradesFromJson
  //  ./gradlew test --tests PortfolioManagerApplicationTest.mainReadFile
  public static List<PortfolioTrade> readTradesFromJson(String filename) throws IOException, URISyntaxException {

     return Arrays.asList(getObjectMapper().readValue(resolveFileFromResources(filename), PortfolioTrade[].class));

  }


  // TODO:
  //  Build the Url using given parameters and use this function in your code to cann the API.
  public static String prepareUrl(PortfolioTrade trade, LocalDate endDate, String token) {

    String baseURL = "https://api.tiingo.com/tiingo/daily";

    return baseURL+"/"+trade.getSymbol()+"/prices?startDate="+trade.getPurchaseDate().toString()+"&endDate="+endDate.toString()+"&token="+token;
  }

  public static String getToken() {

    return "0e6fec80a31016786ffd7687f1623e4439574d8d";

  }
  /* ------------------------------------- Milestone 3 --------------------------------------------------------------------------- */
  
  // TODO: CRIO_TASK_MODULE_CALCULATIONS
  //  Now that you have the list of PortfolioTrade and their data, calculate annualized returns
  //  for the stocks provided in the Json.
  //  Use the function you just wrote #calculateAnnualizedReturns.
  //  Return the list of AnnualizedReturns sorted by annualizedReturns in descending order.

  // Note:
  // 1. You may need to copy relevant code from #mainReadQuotes to parse the Json.
  // 2. Remember to get the latest quotes from Tiingo API.




  // TODO:
  //  Ensure all tests are passing using below command
  //  ./gradlew test --tests ModuleThreeRefactorTest
  public static Double getOpeningPriceOnStartDate(List<Candle> candles) {
     
    return candles.size() != 0 ? candles.get(0).getOpen() : 0.0;
  }
     


  public static Double getClosingPriceOnEndDate(List<Candle> candles) {

     return candles.size() != 0 ? candles.get(candles.size()-1).getClose() : 0.0;
  }


  public static List<Candle> fetchCandles(PortfolioTrade trade, LocalDate endDate, String token) {

      RestTemplate restTemplate = new RestTemplate();

      if(trade.getPurchaseDate().isAfter(endDate))
        throw new RuntimeException("The endDate is before the stock purchase date!");
      ParameterizedTypeReference<List<TiingoCandle>> responseType = new ParameterizedTypeReference<List<TiingoCandle>>() {};
      List<TiingoCandle> candles = restTemplate.exchange(
        prepareUrl(trade, endDate, getToken()), 
        HttpMethod.GET, 
        null, 
        responseType
        ).getBody();

      List<Candle> candlesList = new ArrayList<>(candles);
      return candlesList;
  }

  public static List<AnnualizedReturn> mainCalculateSingleReturn(String[] args)
      throws IOException, URISyntaxException {

      String filename = args[0];
      LocalDate endDate = LocalDate.parse(args[1]);

      return readTradesFromJson(filename).stream().map( (tr) -> {
        List<Candle> candlesForTrade = fetchCandles(tr, endDate, getToken());
        return calculateAnnualizedReturns(endDate, tr, getOpeningPriceOnStartDate(candlesForTrade), getClosingPriceOnEndDate(candlesForTrade));
      }).sorted(Comparator.comparingDouble(AnnualizedReturn::getAnnualizedReturn).reversed()).collect(Collectors.toList());

    }

  // TODO: CRIO_TASK_MODULE_CALCULATIONS
  //  Return the populated list of AnnualizedReturn for all stocks.
  //  Annualized returns should be calculated in two steps:
  //   1. Calculate totalReturn = (sell_value - buy_value) / buy_value.
  //      1.1 Store the same as totalReturns
  //   2. Calculate extrapolated annualized returns by scaling the same in years span.
  //      The formula is:
  //      annualized_returns = (1 + total_returns) ^ (1 / total_num_years) - 1
  //      2.1 Store the same as annualized_returns
  //  Test the same using below specified command. The build should be successful.
  //     ./gradlew test --tests PortfolioManagerApplicationTest.testCalculateAnnualizedReturn

  public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {

      if(trade.getPurchaseDate().isAfter(endDate))
        throw new RuntimeException("End date is before the stock purchase date!");
      Double totalReturns = (sellPrice - buyPrice)/buyPrice;
      Double numOfYears = trade.getPurchaseDate().until(endDate, ChronoUnit.DAYS) / 365.25;
      Double annualizedReturns = Math.pow((sellPrice/buyPrice), (1/numOfYears)) - 1;
        
      return new AnnualizedReturn(trade.getSymbol(), annualizedReturns, totalReturns);
  }
/* ------------------------------------- Milestone 4 --------------------------------------------------------------------------- */

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Once you are done with the implementation inside PortfolioManagerImpl and
  //  PortfolioManagerFactory, create PortfolioManager using PortfolioManagerFactory.
  //  Refer to the code from previous modules to get the List<PortfolioTrades> and endDate, and
  //  call the newly implemented method in PortfolioManager to calculate the annualized returns.

  // Note:
  // Remember to confirm that you are getting same results for annualized returns as in Module 3.

  public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
      throws Exception {
       String file = args[0];
       LocalDate endDate = LocalDate.parse(args[1]);
       List<PortfolioTrade> portfolioTrades = readTradesFromJson(file);
       PortfolioManager portfolioManager = PortfolioManagerFactory.getPortfolioManager(new RestTemplate());
       return portfolioManager.calculateAnnualizedReturn(portfolioTrades, endDate);
  }


  public static void main(String[] args) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler());
    ThreadContext.put("runId", UUID.randomUUID().toString());

    printJsonObject(mainCalculateReturnsAfterRefactor(args));
  }
}

