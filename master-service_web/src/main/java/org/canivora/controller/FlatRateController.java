package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.service.FlatRateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.FlatRateDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.Status;

import java.math.BigDecimal;
import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/flat-rate")
@RestController
@RequiredArgsConstructor
public class FlatRateController {
    private final FlatRateService flatRateService;

    @PostMapping
    @Operation(summary = "Add  flat rate", description = "Add  flat rate Details")
    public ResponseEntity<RequestWrapperDTO<FlatRateDto, FlatRateDto>> addFlatRate(@RequestBody FlatRateDto flatRateDto) {
        return new ResponseEntity<>(flatRateService.addFlatRate(flatRateDto), HttpStatus.OK);
    }

    @GetMapping("/{page}/{size}")
    @Operation(summary = "Get flat rate by id", description = "Get flat rate by id")
    public ResponseEntity<RequestWrapperDTO<Object, List<FlatRateDto>> > getAllFlatRate(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size ) {
        return new ResponseEntity<>(flatRateService.getAllFlatRate(page, size), HttpStatus.OK);
    }
    @GetMapping("/{flatRateId}")
    @Operation(summary = "Get flat rate by id", description = "Get flat rate by id")
    public ResponseEntity<RequestWrapperDTO<String, FlatRateDto> > getFlatRateById(
            @PathVariable(name = "flatRateId") String flatRateId  ) {
        return new ResponseEntity<>(flatRateService.getFlatRateById(flatRateId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "Add  flat rate", description = "Add  flat rate Details")
    public ResponseEntity<RequestWrapperDTO<FlatRateDto, FlatRateDto>> updateFlatRate(@RequestBody FlatRateDto flatRateDto) {
        return new ResponseEntity<>(flatRateService.updateFlatRate(flatRateDto), HttpStatus.OK);
    }

    @DeleteMapping("/{flatRateId}")
    @Operation(summary = "Add  flat rate", description = "Add  flat rate Details")
    public ResponseEntity<RequestWrapperDTO<Object, String>> deleteFlatRate( @PathVariable(name = "flatRateId") String flatRateId) {
        return new ResponseEntity<>(flatRateService.deleteFlatRate(flatRateId), HttpStatus.OK);
    }

    @GetMapping("/getFlatRateByCityName/{cityName}")
    @Operation(summary = "Get flat rate by id", description = "Get flat rate by id")
    public ResponseEntity<RequestWrapperDTO<String, FlatRateDto> > getFlatRateByCityName(
            @PathVariable(name = "cityName") String cityName  ) {
        return new ResponseEntity<>(flatRateService.getFlatRateByCityName(cityName), HttpStatus.OK);
    }

    @GetMapping("/sortFlatRates")
    @Operation(summary = "sort flat Rate", description = "sort lat Rate")
    public ResponseEntity<RequestWrapperDTO<FlatRateDto, List<FlatRateDto>>> sortFlatRates(
            @RequestParam(required = false) String flatRateId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) FlatRateType type,
            @RequestParam(required = false) BigDecimal rate,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country,
            @RequestParam int page,
            @RequestParam int size) {
        FlatRateDto flatRateDto = new FlatRateDto();
        flatRateDto.setFlatId(flatRateId);
        flatRateDto.setTitle(title);
        flatRateDto.setFlatType(type);
        flatRateDto.setRate(rate);
        flatRateDto.setStateId(state);
        flatRateDto.setStatus(status);
        flatRateDto.setCountry(country);
        return new ResponseEntity<>(flatRateService.sortFlatRates(flatRateDto, page, size), HttpStatus.OK);
    }
    
    @Operation(summary = "filter Shipping Methods Product", description = "filter Shipping Methods Product")
    @PostMapping("/filterShippingMethods")
    public ResponseEntity<RequestWrapperDTO<FlatRateDto, List<FlatRateDto>> >
    filterAttributes(
            @RequestParam(required = false) BigDecimal rateFrom,
            @RequestParam(required = false) BigDecimal rateTo,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country,
            @RequestParam int page,
            @RequestParam int size) {
    	FlatRateDto flatRateDto = new FlatRateDto();
        flatRateDto.setRateFrom(rateFrom);
        flatRateDto.setRateTo(rateTo);
        flatRateDto.setStateId(state);
        flatRateDto.setStatus(status);
        flatRateDto.setCountry(country);
        return new ResponseEntity<>(flatRateService.filterShippingMethods(flatRateDto, page, size), HttpStatus.OK);
    }
    
    @GetMapping("/searchShippingMethod/{shippingMethodQuery}/{page}/{size}")
    @Operation(summary = "Get All Inventory Sources list", description = "Get Shipping Method List")
    public ResponseEntity<RequestWrapperDTO<String, List<FlatRateDto>>> searchInventorySources(
    		@RequestParam(required = false) String flatRateId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) FlatRateType type,
            @RequestParam(required = false) BigDecimal rate,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country,
    		@PathVariable("shippingMethodQuery")String shippingMethodQuery,
            @PathVariable(name = "page") int page,
            @PathVariable(name = "size") int size) {
    	FlatRateDto flatRateDto = new FlatRateDto();
        flatRateDto.setFlatId(flatRateId);
        flatRateDto.setTitle(title);
        flatRateDto.setFlatType(type);
        flatRateDto.setRate(rate);
        flatRateDto.setStateId(state);
        flatRateDto.setStatus(status);
        flatRateDto.setCountry(country);
        return new ResponseEntity<>(flatRateService.searchShippingMethod(shippingMethodQuery, flatRateDto, page, size), HttpStatus.OK);
    }

}
