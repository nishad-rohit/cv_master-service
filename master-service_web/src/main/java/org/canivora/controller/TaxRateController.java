package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.TaxRateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.TaxRateDto;

import java.math.BigDecimal;
import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/tax-rate")
@RestController
@Slf4j
@RequiredArgsConstructor
public class TaxRateController {
    private final TaxRateService taxRateService;

    @PostMapping
    @Operation(summary = "Add Tax rate", description = "Add Tax rate Details")
    public ResponseEntity<RequestWrapperDTO<TaxRateDto, TaxRateDto>> addTaxRate(@RequestBody TaxRateDto taxRateDto) {
        return new ResponseEntity<>(taxRateService.addTaxRate(taxRateDto), HttpStatus.OK);
    }

    @GetMapping("/{taxRateId}")
    @Operation(summary = "Get tax Rate By Id", description = "Get Tax rate By Id")
    public ResponseEntity<RequestWrapperDTO<String, TaxRateDto>> getTaxRateById(@PathVariable("taxRateId") String taxRateId) {
        return new ResponseEntity<>(taxRateService.getTaxRateById(taxRateId), HttpStatus.OK);
    }

    @GetMapping("/findTaxByIdentifier/{identifier}")
    @Operation(summary = "Get tax Rate By Id", description = "Get Tax rate By Id")
    public ResponseEntity<RequestWrapperDTO<String, TaxRateDto>> findTaxByIdentifier(@PathVariable("identifier") String identifier) {
        return new ResponseEntity<>(taxRateService.findTaxByIdentifier(identifier), HttpStatus.OK);
    }

    @GetMapping("/{page}/{size}")
    @Operation(summary = "Get All tax Rate list", description = "Get all Tax Rate List")
    public ResponseEntity<RequestWrapperDTO<Object, List<TaxRateDto>>> getAllTaxRate(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(taxRateService.getAllTaxRate(page, size), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get All tax Rate list", description = "Get all Tax Rate List")
    public ResponseEntity<RequestWrapperDTO<Object, List<TaxRateDto>>> getAllTaxRate() {
        return new ResponseEntity<>(taxRateService.getAllTaxRate(), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Tax Rate", description = "update Tax rate Details")
    public ResponseEntity<RequestWrapperDTO<TaxRateDto, TaxRateDto>> updateTaxCategory(@RequestBody TaxRateDto taxRateDto) {
        return new ResponseEntity<>(taxRateService.updateTaxRate(taxRateDto), HttpStatus.OK);
    }

    @DeleteMapping("/{taxRateId}")
    @Operation(summary = "Delete Tax Rate By Id", description = "Delete Tax Rate By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteTaxRate(@PathVariable("taxRateId") String taxRateId) {
        return new ResponseEntity<>(taxRateService.deleteTaxRate(taxRateId), HttpStatus.OK);
    }

    @GetMapping("/searchTaxRate/{query}/{page}/{size}")
    @Operation(summary = "Get Tax Category By Id", description = "Get Tax Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, List<TaxRateDto>>> searchTaxRate(
    		@RequestParam(required = false) String taxRateId,
            @RequestParam(required = false) String identifier,
            @RequestParam(required = false) BigDecimal taxRate,
            @RequestParam(required = false) Boolean isZip,
            @RequestParam(required = false) Boolean enableZipRange,
            @RequestParam(required = false) String zipCode,
            @RequestParam(required = false) String zipFrom,
            @RequestParam(required = false) String zipTo,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country,
            @PathVariable("query") String query,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	TaxRateDto taxRateDto = new TaxRateDto();
        taxRateDto.setTaxRateId(taxRateId);
        taxRateDto.setIdentifier(identifier);
        taxRateDto.setTaxRate(taxRate);
        taxRateDto.setIsZip(isZip);
        taxRateDto.setEnableZipRange(enableZipRange);
        taxRateDto.setZipCode(zipCode);
        taxRateDto.setZipFrom(zipFrom);
        taxRateDto.setZipTo(zipTo);
        taxRateDto.setState(state);
        taxRateDto.setCountry(country);
        taxRateDto.setPage(page);
        taxRateDto.setSize(size);
        return new ResponseEntity<>(taxRateService.searchTaxRate(query, taxRateDto, page, size), HttpStatus.OK);
    }

    @GetMapping("/sortTaxRate")
    @Operation(summary = "sort Tax rate", description = "sort Tax rate Details")
    public ResponseEntity<RequestWrapperDTO<TaxRateDto, List<TaxRateDto>>> sortTaxRate(
            @RequestParam(required = false) String taxRateId,
            @RequestParam(required = false) String identifier,
            @RequestParam(required = false) BigDecimal taxRate,
            @RequestParam(required = false) Boolean isZip,
            @RequestParam(required = false) Boolean enableZipRange,
            @RequestParam(required = false) String zipCode,
            @RequestParam(required = false) String zipFrom,
            @RequestParam(required = false) String zipTo,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country,
            @RequestParam int page,
            @RequestParam int size

            ) {
        TaxRateDto taxRateDto = new TaxRateDto();
        taxRateDto.setTaxRateId(taxRateId);
        taxRateDto.setIdentifier(identifier);
        taxRateDto.setTaxRate(taxRate);
        taxRateDto.setIsZip(isZip);
        taxRateDto.setEnableZipRange(enableZipRange);
        taxRateDto.setZipCode(zipCode);
        taxRateDto.setZipFrom(zipFrom);
        taxRateDto.setZipTo(zipTo);
        taxRateDto.setState(state);
        taxRateDto.setCountry(country);
        taxRateDto.setPage(page);
        taxRateDto.setSize(size);
        return new ResponseEntity<>(taxRateService.sortTaxRate(taxRateDto), HttpStatus.OK);
    }


}
