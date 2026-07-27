package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.builder.CityBuilder;
import org.canivora.dto.CityDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.service.CityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/cities")
@RestController
@Slf4j
@RequiredArgsConstructor
 public class CityController {
  private final CityService cityService;
    @PostMapping(value = "/addCity")
     @Operation(summary = "Add  City", description = "Add  City Details")
    public ResponseEntity<RequestWrapperDTO<CityDto, CityBuilder>> addCity(@RequestBody CityDto city) {
         return new ResponseEntity<>(cityService.addCity(city), HttpStatus.OK);
    }

    @GetMapping("/getCityById/{cityId}")
    @Operation(summary = "Get City By Id", description = "Get City By Id")
    public ResponseEntity<RequestWrapperDTO<String, CityBuilder>> getCityById(@PathVariable("cityId") String cityId) {
        return new ResponseEntity<>(cityService.getCityById(cityId), HttpStatus.OK);
    }

    @GetMapping(value = {"", "getAllCities/{page}/{size}"})
     @Operation(summary = "Get All Cities", description = "Get All Cities")
    public ResponseEntity<RequestWrapperDTO<Object, List<CityBuilder>> > getAllCities(
            @PathVariable(name = "page", required = false) Integer page,
            @PathVariable(name = "size", required = false) Integer size) {
        return new ResponseEntity<>(cityService.getAllCities(page, size), HttpStatus.OK);
    }

    @PostMapping("/search")
     @Operation(summary = "Search  By Field", description = "Search  By Field")
    public ResponseEntity<RequestWrapperDTO<Object, List<CityBuilder>>> getFilteredCities(@RequestBody CityDto city) {
        return new ResponseEntity<>(cityService.getFilteredCities(city), HttpStatus.OK);
    }

    @PostMapping("addCities/add-list")
     @Operation(summary = "Add List Of  City", description = "Add List Of  City")
    public ResponseEntity<RequestWrapperDTO<Object, List<CityBuilder>>> addCities(@RequestBody List<CityDto> cities) {
        return new ResponseEntity<>(cityService.addCities(cities), HttpStatus.OK);
    }

    @PutMapping("/updateCity")
    @Operation(summary = "Update City", description = "Update City")
    public ResponseEntity<RequestWrapperDTO<CityDto, CityBuilder>> updateCity(@RequestBody CityDto cityDto) {
        return new ResponseEntity<>(cityService.updateCity(cityDto), HttpStatus.OK);
    }

    @DeleteMapping("/deleteCity/{cityId}")
    @Operation(summary = "Delete City By Id", description = "Delete City By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCity(@PathVariable("cityId") String cityId) {
        return new ResponseEntity<>(cityService.deleteCity(cityId), HttpStatus.OK);
    }

    @GetMapping("/getCityByName/{name}")
    @Operation(summary = "Get City By name", description = "Get City By name")
    public ResponseEntity<RequestWrapperDTO<String, CityBuilder>> getCityByName(@PathVariable("name") String name) {
        return new ResponseEntity<>(cityService.getCityByName(name), HttpStatus.OK);
    }

}