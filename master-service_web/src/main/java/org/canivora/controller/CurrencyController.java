package org.canivora.controller;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.builder.CurrencyBuilder;
import org.canivora.dto.Currency;
import org.canivora.dto.CurrencyExchangeDto;
import org.canivora.dto.SourceCurrencyDto;
import org.canivora.service.CurrencyExchangeRateService;
import org.canivora.service.CurrencyService;
import org.canivora.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
@RestController
@RequestMapping(value = "/api/v1/currencies")
@CrossOrigin
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;
    private final CurrencyExchangeRateService currencyExchangeRateService;

    @PostMapping("/addCurrency")
   @Operation(summary = "Add Currency", description = "Add Currency")
    public ResponseEntity<RequestWrapperDTO<Currency, CurrencyBuilder>> addCurrency(@RequestBody Currency currency) {
        return new ResponseEntity<>(currencyService.addCurrency(currency), HttpStatus.OK);
    }

    @GetMapping("/getAllCurrencies/{page}/{size}")
    @Operation(summary = "Get All Currencies", description = "Get All Currencies")
    public ResponseEntity<RequestWrapperDTO<Object, List<CurrencyBuilder>>> getAllCurrencies(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size
    ) {
        return new ResponseEntity<>(currencyService.getAllActiveCurrencies(page, size), HttpStatus.OK);
    }
    @GetMapping("/searchCurrencyExchange/{currency}/{page}/{size}")
    @Operation(summary = "Get All Currencies", description = "Get All Currencies")
    public ResponseEntity<RequestWrapperDTO<String, List<CurrencyExchangeDto>>> searchCurrencyExchange(
    		@RequestParam(required = false) String currencyExchangeId,
            @RequestParam(required = false) String targetCurrency,
            @RequestParam(required = false) String sourceCurrency,
            @RequestParam(required = false)  BigDecimal rate,
            @PathVariable ("currency")String currency,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	 CurrencyExchangeDto currencyDto =  new CurrencyExchangeDto();
    	 currencyDto.setCurrencyExchangeId(currencyExchangeId);
    	 currencyDto.setSourceCurrency(sourceCurrency);
    	 currencyDto.setTargetCurrency(targetCurrency);
    	 currencyDto.setRate(rate);
    	 currencyDto.setPage(page);
    	 currencyDto.setSize(size);
        return new ResponseEntity<>(currencyExchangeRateService.searchCurrencyExchange(currency, currencyDto, page, size), HttpStatus.OK);
    }

    @GetMapping("/searchCurrency/{currency}/{page}/{size}")
    @Operation(summary = "Get All Currencies", description = "Get All Currencies")
    public ResponseEntity<RequestWrapperDTO<String, List<CurrencyBuilder>>> searchCurrency(
    		@RequestParam(required = false) String currencyId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) boolean active,
            @RequestParam(required = false)  BigDecimal rate,
    		@PathVariable ("currency") String currency,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	CurrencyBuilder sourceCurrency =  CurrencyBuilder.builder()
                .currencyId(currencyId)
                .name(name)
                .code(code)
                .active(active)
                .rate(rate)
                 .page(page)
                .size(size).build();
        return new ResponseEntity<>(currencyService.searchCurrency(currency, sourceCurrency, page, size), HttpStatus.OK);
    }
    @GetMapping("/getCurrencyById/{currencyId}")
   @Operation(summary = "Get  Currency By Id", description = "Get  Currency By Id")
    public ResponseEntity<RequestWrapperDTO<String, CurrencyBuilder>> getCurrencyById(@PathVariable("currencyId") String currencyId) {
        return new ResponseEntity<>(currencyService.getCurrencyById(currencyId), HttpStatus.OK);
    }

    @PostMapping("/search")
   @Operation(summary = "Search Currency By Field", description = "Search Currency By Field")
    public ResponseEntity<RequestWrapperDTO<Object, List<CurrencyBuilder>>> getFilteredCurrencies(@RequestBody Currency currency) {
        return new ResponseEntity<>(currencyService.getFilteredCurrencies(currency), HttpStatus.OK);
    }


    @PutMapping("/updateCurrency")
     @Operation(summary = "Update Currency", description = "Update Currency")
    public ResponseEntity<RequestWrapperDTO<Currency, CurrencyBuilder>> updateCurrency(@RequestBody Currency currency) {
        return new ResponseEntity<>(currencyService.updateCurrency(currency), HttpStatus.OK);
    }

    @DeleteMapping("/deleteCurrency/{currencyId}")
    @Operation(summary = "Delete Currency By Id", description = "Delete Currency By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCurrency(@PathVariable("currencyId") String currencyId) {
        return new ResponseEntity<>(currencyService.deleteCurrency(currencyId), HttpStatus.OK);
    }

    @PostMapping("/addCurrencyExchange")
    @Operation(summary = "Add Currency Exchange", description = "Add Currency Exchange details")
    public ResponseEntity<RequestWrapperDTO<Object, CurrencyExchangeDto>> addCurrencyExchange(@RequestBody CurrencyExchangeDto currency) {
        return new ResponseEntity<>(currencyExchangeRateService.addCurrencyExchange(currency), HttpStatus.OK);
    }

    @GetMapping("/getAllCurrencyExchange/{page}/{size}")
    @Operation(summary = "Get All Currencies exchange rate", description = "Get All Currencies exchange rate")
    public ResponseEntity<RequestWrapperDTO<Object, List<CurrencyExchangeDto>>> getAllCurrencyExchange( @PathVariable(name = "page") Integer page,
                                                                                                        @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(currencyExchangeRateService.getAllCurrencyExchange(page, size), HttpStatus.OK);
    }
    @GetMapping("/getAllCurrencies")
    @Operation(summary = "Get All Currencies", description = "Get All Currencies")
    public ResponseEntity<RequestWrapperDTO<Object, List<CurrencyBuilder>>> getAllCurrencies() {
        return new ResponseEntity<>(currencyService.getAllActiveCurrencies(), HttpStatus.OK);
    }
    @GetMapping("/getCurrencyExchangeById/{currencyId}")
    @Operation(summary = "Get  Currency exchange rate By Id", description = "Get  Currency exchange rate By Id")
    public ResponseEntity<RequestWrapperDTO<String, CurrencyExchangeDto>> getCurrencyExchangeById(@PathVariable("currencyExchangeId")
                                                                                                     String currencyExchangeId) {
        return new ResponseEntity<>(currencyExchangeRateService.getCurrencyExchangeById(currencyExchangeId), HttpStatus.OK);
    }

    @GetMapping("/getCurrencyExchangeByCode/{currencyCode}")
    @Operation(summary = "Get  Currency exchange rate By Id", description = "Get  Currency exchange rate By Id")
    public ResponseEntity<RequestWrapperDTO<String, CurrencyExchangeDto>> getCurrencyExchangeByCode(@PathVariable("currencyCode")
                                                                                                       String currencyCode) {
        return new ResponseEntity<>(currencyExchangeRateService.getCurrencyExchangeByCode(currencyCode), HttpStatus.OK);
    }

    @GetMapping("/convertCurrencyFromSourceToTarget/{sourceCurrency}/{targetCurrency}/{rate}")
    @Operation(summary = "Get  Currency exchange rate By source code and targetCode",
            description = "Get  Currency exchange rate By source Currency and targetCurrency")
    public ResponseEntity<RequestWrapperDTO<String, CurrencyExchangeDto>> convertCurrency(@PathVariable("sourceCurrency") String sourceCurrency,
                                                                                         @PathVariable("targetCurrency") String targetCurrency,
                                                                                         @PathVariable("rate") BigDecimal rate) {
        return new ResponseEntity<>(currencyExchangeRateService.convertCurrency(sourceCurrency, targetCurrency, rate), HttpStatus.OK);
    }

    @PutMapping("/updateCurrencyExchange")
    @Operation(summary = "Update Currency exchange rate", description = "Update Currency exchange rate")
    public ResponseEntity<RequestWrapperDTO<CurrencyExchangeDto, CurrencyExchangeDto>> updateCurrencyExchange(
            @RequestBody CurrencyExchangeDto currencyExchange) {
        return new ResponseEntity<>(currencyExchangeRateService.updateCurrencyExchange(currencyExchange), HttpStatus.OK);
    }

    @DeleteMapping("/deleteCurrencyExchange/{currencyExchangeId}")
    @Operation(summary = "Delete Currency exchange By Id", description = "Delete Currency exchange By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCurrencyExchange(@PathVariable("currencyExchangeId")
                                                                                       String currencyExchangeId) {
        return new ResponseEntity<>(currencyExchangeRateService.deleteCurrencyExchange(currencyExchangeId), HttpStatus.OK);
    }

    @GetMapping("/getCurrencies")
    @Operation(summary = "Get All Currencies", description = "Get All Currencies")
    public ResponseEntity<RequestWrapperDTO<Object, List<CurrencyBuilder>>> getCurrencies() {
        return new ResponseEntity<>(currencyService.getAllCurrencies(), HttpStatus.OK);
    }

    /*
    API for source currency mapping
    */
    @PostMapping("/mapSourceCurrency")
    @Operation(summary = "map source Currency", description = "Add source Currency")
    public ResponseEntity<RequestWrapperDTO<SourceCurrencyDto, SourceCurrencyDto>> mapSourceCurrency(
                                                                                            @RequestBody SourceCurrencyDto sourceCurrencyDto) {
        return new ResponseEntity<>(currencyExchangeRateService.mapSourceCurrency(sourceCurrencyDto), HttpStatus.OK);
    }



    @GetMapping("/getSourceCurrency")
    @Operation(summary = "Get Source Currency", description = "Get Source Currency b")
    public ResponseEntity<RequestWrapperDTO<Object, List<SourceCurrencyDto>>> getSourceCurrency() {
        return new ResponseEntity<>(currencyExchangeRateService.getSourceCurrency(), HttpStatus.OK);
    }

    @GetMapping("/sortCurrency")
    @Operation(summary = "sort locale", description = "sort locale")
    public ResponseEntity<RequestWrapperDTO<CurrencyBuilder, List<CurrencyBuilder>>> sortCurrency(
            @RequestParam(required = false) String currencyId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) boolean active,
            @RequestParam(required = false)  BigDecimal rate,
            @RequestParam int page,
            @RequestParam int size) {
            CurrencyBuilder sourceCurrency =  CurrencyBuilder.builder()
                .currencyId(currencyId)
                .name(name)
                .code(code)
                .active(active)
                .rate(rate)
                 .page(page)
                .size(size).build();

        return new ResponseEntity<>(currencyService.sortCurrency(sourceCurrency), HttpStatus.OK);
    }

    @GetMapping("/sortCurrencyExchange")
    @Operation(summary = "sort locale", description = "sort locale")
    public ResponseEntity<RequestWrapperDTO<CurrencyExchangeDto, List<CurrencyExchangeDto>>> sortCurrencyExchange(
            @RequestParam(required = false) String currencyExchangeId,
            @RequestParam(required = false) String targetCurrency,
            @RequestParam(required = false) String sourceCurrency,
            @RequestParam(required = false)  BigDecimal rate,
            @RequestParam int page,
            @RequestParam int size) {
        CurrencyExchangeDto currency =  new CurrencyExchangeDto();
        currency.setCurrencyExchangeId(currencyExchangeId);
        currency.setSourceCurrency(sourceCurrency);
        currency.setTargetCurrency(targetCurrency);
        currency.setRate(rate);
        currency.setPage(page);
        currency.setSize(size);
        return new ResponseEntity<>(currencyExchangeRateService.sortCurrencyExchange(currency), HttpStatus.OK);
    }
}
