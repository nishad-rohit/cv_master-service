package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.builder.CountryBuilder;
import org.canivora.service.CountryService;
import org.canivora.dto.CityDto;
import org.canivora.dto.Country;
import org.canivora.dto.CountryDeliveryResponseDTO;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.StateDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/countries")
@CrossOrigin
@RequiredArgsConstructor
public class CountryController {
	private final CountryService countryService;


	@GetMapping("/getAllCountries")
	@Operation(summary = "Get All Countries", description = "Get All Countries")
	public ResponseEntity<RequestWrapperDTO<Object, List<CountryBuilder>>> getAllCountries() {
		return new ResponseEntity<>(countryService.getAllCountries(), HttpStatus.OK);
	}

	@GetMapping("/getCountryById/{countryId}")
	@Operation(summary = "Get Country By Id", description = "Get Country By Id")
	public ResponseEntity<RequestWrapperDTO<String, CountryBuilder>> getCountryById(@PathVariable("countryId") String countryId) {
 		return new ResponseEntity<>(countryService.getCountryById(countryId), HttpStatus.OK);
	}
	
	@PostMapping("/search")
	@Operation(summary = "Search Country By Field", description = "Search Country By Field")
	public ResponseEntity<RequestWrapperDTO<Object, List<CountryBuilder>>> searchCountry(@RequestBody Country country) {
		return new ResponseEntity<>(countryService.getFilteredCountries(country), HttpStatus.OK);
	}

	@PostMapping("/addCountry")
	@Operation(summary = "Add Country", description = "Add Country")
	public ResponseEntity<RequestWrapperDTO<Country, CountryBuilder> > addCountry(@RequestBody Country country) {
 		return new ResponseEntity<>(countryService.addCountry(country), HttpStatus.OK);
	}

	@PostMapping("/addAllCountries/add-list")
	@Operation(summary = "Add List Of Country", description = "Add List Of Country")
	public ResponseEntity<RequestWrapperDTO<List<Country>, List<CountryBuilder>>> addAllCountries(@RequestBody List<Country> countries) {
		return new ResponseEntity<> (countryService.addCountries(countries), HttpStatus.OK);
	}

	@PutMapping("/updateCountry")
	@Operation(summary = "Update Country", description = "Update Country")
	public ResponseEntity<RequestWrapperDTO<Country, CountryBuilder>> updateCountry(@RequestBody Country country) {
 		return new ResponseEntity<>(countryService.updateCountry(country), HttpStatus.OK);
	}

	@DeleteMapping("/deleteCountry/{countryId}")
    @Operation(summary = "Delete Country By Id", description = "Delete Country By Id")
	public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCountry(@PathVariable("countryId") String countryId) {
 		return new ResponseEntity<>(countryService.deleteCountry(countryId), HttpStatus.OK);
	}
	@GetMapping("/getStateByCountryId/{countryId}")
	@Operation(summary = "Get state By Id", description = "Get state By Id")
	public ResponseEntity<RequestWrapperDTO<String, List<StateDto>>> getStateByCountryId(@PathVariable("countryId") String countryId) {
		return new ResponseEntity<>(countryService.getStateByCountryId(countryId), HttpStatus.OK);
	}

	@GetMapping("/getCityByStateId/{stateId}")
	@Operation(summary = "Get state By Id", description = "Get state By Id")
	public ResponseEntity<RequestWrapperDTO<String, List<CityDto>>> getCityByStateId(@PathVariable("stateId") String stateId) {
		return new ResponseEntity<>(countryService.getCityByStateId(stateId), HttpStatus.OK);
	}
	
	@GetMapping("/getCountryIsDelieverable")
	@Operation(summary = "Get Country By isDelieverable", description = "Get Country By isDelieverable")
	public ResponseEntity<RequestWrapperDTO<Object, List<CountryDeliveryResponseDTO>>> getCountryIsDelieverable() {
		return new ResponseEntity<>(countryService.getCountryIsDelieverable(), HttpStatus.OK);
	}

	@PostMapping("/addDelieverableStates")
	@Operation(summary = "Add Delieverable States", description = "Add Delieverable States")
	public ResponseEntity<RequestWrapperDTO<Country, CountryDeliveryResponseDTO> > addDelieverableStates(@RequestBody Country country) {
 		return new ResponseEntity<>(countryService.addDelieverableStates(country), HttpStatus.OK);
	}

}
