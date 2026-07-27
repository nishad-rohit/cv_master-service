package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.TaxCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.TaxCategoryDto;
import org.canivora.dto.TaxRateDto;

import java.util.Arrays;
import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/tax-categories")
@RestController
@Slf4j
@RequiredArgsConstructor
public class TaxCategoryController {
    private final TaxCategoryService taxCategoryService;

    @PostMapping
    @Operation(summary = "Add Tax Category", description = "Add Tax Category Details")
    public ResponseEntity<RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto>> addTaxCategory(@RequestBody TaxCategoryDto inventorySources) {
        return new ResponseEntity<>(taxCategoryService.addTaxCategory(inventorySources), HttpStatus.OK);
    }

    @GetMapping("/{taxCategoryId}")
    @Operation(summary = "Get Tax Category By Id", description = "Get Tax Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, TaxCategoryDto>> getTaxCategoryById(@PathVariable("taxCategoryId") String taxCategoryId) {
        return new ResponseEntity<>(taxCategoryService.getTaxCategory(taxCategoryId), HttpStatus.OK);
    }

    @GetMapping("/searchTaxCategory/{taxCategoryQuery}/{page}/{size}")
    @Operation(summary = "Get Tax Category By Id", description = "Get Tax Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, List<TaxCategoryDto>>> searchTaxCategory(
    		@RequestParam(required = false) String taxId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @PathVariable("taxCategoryQuery") String taxCategoryQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	TaxCategoryDto taxRateDto = new TaxCategoryDto();
        taxRateDto.setTaxId(taxId);
        taxRateDto.setCode(code);
        taxRateDto.setName(name);
        taxRateDto.setPage(page);
        taxRateDto.setSize(size);
        return new ResponseEntity<>(taxCategoryService.searchTaxCategory(taxCategoryQuery, taxRateDto, page, size), HttpStatus.OK);
    }


    @GetMapping("/{page}/{size}")
    @Operation(summary = "Get All Tax Category list", description = "Get ITax Category List")
    public ResponseEntity<RequestWrapperDTO<Object, List<TaxCategoryDto>>> getAllTaxCategory(@PathVariable(name = "page") Integer page,
                                                                                             @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(taxCategoryService.getAllTaxCategory(page, size), HttpStatus.OK);
    }

    @GetMapping("/getTaxCategoryByName/{taxCategoryName}")
    @Operation(summary = "Get All Tax Category list", description = "Get ITax Category List")
    public ResponseEntity<RequestWrapperDTO<String, TaxRateDto>> getTaxCategoryByName(@PathVariable("taxCategoryName") String taxCategoryName) {
        return new ResponseEntity<>(taxCategoryService.getTaxCategoryByName(taxCategoryName), HttpStatus.OK);
    }


    @PutMapping
    @Operation(summary = "update Tax Category", description = "update Tax Category Details")
    public ResponseEntity<RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto>> updateTaxCategory(@RequestBody TaxCategoryDto taxCategoryDto) {
        return new ResponseEntity<>(taxCategoryService.updateTaxCategory(taxCategoryDto), HttpStatus.OK);
    }

    @DeleteMapping("/{taxCategoryId}")
    @Operation(summary = "Delete Tax Category By Id", description = "Delete Tax Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteTaxCategoryById(@PathVariable("taxCategoryId") String taxCategoryId) {
        return new ResponseEntity<>(taxCategoryService.deleteTaxCategory(taxCategoryId), HttpStatus.OK);
    }

    @GetMapping("/sortTaxCategory")
    @Operation(summary = "sort Tax category", description = "sort Tax category")
    public ResponseEntity<RequestWrapperDTO<TaxCategoryDto, List<TaxCategoryDto>>> sortTaxCategory(
            @RequestParam(required = false) String taxId,
            @RequestParam(required = false) String code,
             @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String taxName,
            @RequestParam int page,
            @RequestParam int size

    ) {
        TaxCategoryDto taxRateDto = new TaxCategoryDto();
        taxRateDto.setTaxId(taxId);
        taxRateDto.setCode(code);
        taxRateDto.setName(name);
        taxRateDto.setDescription(description);
        if (taxName != null && !taxName.isEmpty()) {
            taxRateDto.setTaxName(Arrays.asList(taxName.split(",")));
        }
        taxRateDto.setPage(page);
        taxRateDto.setSize(size);
        return new ResponseEntity<>(taxCategoryService.sortTaxCategory(taxRateDto), HttpStatus.OK);
    }
}
