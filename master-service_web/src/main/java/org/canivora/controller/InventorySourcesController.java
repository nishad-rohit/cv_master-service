package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.builder.InventorySourcesBuilder;
import org.canivora.service.InventorySourcesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.InventorySourcesDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;

import java.math.BigDecimal;
import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/inventory-sources")
@RestController
@Slf4j
@RequiredArgsConstructor
public class InventorySourcesController {
    private final InventorySourcesService inventorySourcesService;

    @PostMapping
    @Operation(summary = "Add  Inventory Sources", description = "Add  Inventory Sources Details")
    public ResponseEntity<RequestWrapperDTO<InventorySourcesDto, InventorySourcesDto>> addInventorySources(@RequestBody InventorySourcesDto
                                                                                                                   inventorySources) {
        return new ResponseEntity<>(inventorySourcesService.addInventorySources(inventorySources), HttpStatus.OK);
    }

    @GetMapping("/{inventorySourcesId}")
    @Operation(summary = "Get Inventory Sources By Id", description = "Get Inventory Sources By Id")
    public ResponseEntity<RequestWrapperDTO<String, InventorySourcesBuilder>> getInventorySourcesById(@PathVariable("inventorySourcesId")
                                                                                                      String inventorySourcesId) {
        return new ResponseEntity<>(inventorySourcesService.getInventorySourcesById(inventorySourcesId), HttpStatus.OK);
    }

    @GetMapping("/getAllInventorySourcesById")
    @Operation(summary = "Get All Inventory Sources list", description = "Get Inventory Sources List")
    public ResponseEntity<RequestWrapperDTO<Object, List<InventorySourcesDto>>> getAllInventorySources() {
        return new ResponseEntity<>(inventorySourcesService.getAllInventorySources(), HttpStatus.OK);
    }

    @GetMapping("/getAllInventorySources/{page}/{size}")
    @Operation(summary = "Get All Inventory Sources list", description = "Get Inventory Sources List")
    public ResponseEntity<RequestWrapperDTO<Object, List<InventorySourcesDto>>> getAllInventorySourcesList(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(inventorySourcesService.getAllInventorySourcesList(page, size), HttpStatus.OK);
    }

    @GetMapping("/searchInventorySources/{inventorySourcesQuery}/{page}/{size}")
    @Operation(summary = "Get All Inventory Sources list", description = "Get Inventory Sources List")
    public ResponseEntity<RequestWrapperDTO<String, List<InventorySourcesDto>>> searchInventorySources(
    		@RequestParam(required = false) String inventoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String contactName,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String contactEmail,
            @RequestParam(required = false) String contactNumber,
            @RequestParam(required = false) String contactFax,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String street,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) Status status,
    		@PathVariable("inventorySourcesQuery") String inventorySourcesQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	InventorySourcesDto inventorySources =  new InventorySourcesDto();
        inventorySources.setInventoryId(inventoryId);
        inventorySources.setName(name);
        inventorySources.setContactName(contactName);
        inventorySources.setDescription(description);
        inventorySources.setContactEmail(contactEmail);
        inventorySources.setContactNumber(contactNumber);
        inventorySources.setContactFax(contactFax);
        inventorySources.setCountry(country);
        inventorySources.setState(state);
        inventorySources.setCity(city);
        inventorySources.setStreet(street);
        inventorySources.setPostcode(postcode);
        inventorySources.setPriority(priority);
        inventorySources.setLatitude(latitude);
        inventorySources.setLongitude(longitude);
        inventorySources.setStatus(status);
        inventorySources.setPage(page);
        inventorySources.setSize(size);
        return new ResponseEntity<>(inventorySourcesService.searchInventorySources(inventorySourcesQuery, 
        		inventorySources, page, size), HttpStatus.OK);
    }


    @PutMapping
    @Operation(summary = "update Inventory Sources", description = "update Inventory Sources Details")
    public ResponseEntity<RequestWrapperDTO<InventorySourcesDto, InventorySourcesBuilder>> updateInventorySources(@RequestBody InventorySourcesDto
                                                                                                                          inventorySourcesDto) {
        return new ResponseEntity<>(inventorySourcesService.updateInventorySources(inventorySourcesDto), HttpStatus.OK);
    }

    @DeleteMapping("/{inventorySourcesId}")
    @Operation(summary = "Delete Inventory Sources By Id", description = "Delete Inventory Sources By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteInventorySourcesById(@PathVariable("inventorySourcesId")
                                                                                        String inventorySourcesId) {
        return new ResponseEntity<>(inventorySourcesService.deleteInventorySources(inventorySourcesId), HttpStatus.OK);
    }

    @GetMapping("/sortInventorySource")
    @Operation(summary = "sort locale", description = "sort locale")
    public ResponseEntity<RequestWrapperDTO<InventorySourcesDto, List<InventorySourcesDto>>> sortInventorySource(
            @RequestParam(required = false) String inventoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String contactName,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String contactEmail,
            @RequestParam(required = false) String contactNumber,
            @RequestParam(required = false) String contactFax,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String street,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) Status status,
            @RequestParam int page,
            @RequestParam int size) {
        InventorySourcesDto inventorySources =  new InventorySourcesDto();
        inventorySources.setInventoryId(inventoryId);
        inventorySources.setName(name);
        inventorySources.setContactName(contactName);
        inventorySources.setDescription(description);
        inventorySources.setContactEmail(contactEmail);
        inventorySources.setContactNumber(contactNumber);
        inventorySources.setContactFax(contactFax);
        inventorySources.setCountry(country);
        inventorySources.setState(state);
        inventorySources.setCity(city);
        inventorySources.setStreet(street);
        inventorySources.setPostcode(postcode);
        inventorySources.setPriority(priority);
        inventorySources.setLatitude(latitude);
        inventorySources.setLongitude(longitude);
        inventorySources.setStatus(status);
        inventorySources.setPage(page);
        inventorySources.setSize(size);
        return new ResponseEntity<>(inventorySourcesService.sortInventorySource(inventorySources), HttpStatus.OK);
    }
}