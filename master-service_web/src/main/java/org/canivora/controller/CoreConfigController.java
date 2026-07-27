package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.CoreConfigService;
import org.canivora.dto.CoreConfigDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/core-config")
@RestController
@Slf4j
@RequiredArgsConstructor
public class CoreConfigController {
    private final CoreConfigService coreConfigService;

    @PostMapping
    @Operation(summary = "Add core config", description = "Add core config Details")
    public ResponseEntity<RequestWrapperDTO<String, List<CoreConfigDto>>> addCoreConfig(@RequestBody List<CoreConfigDto> coreConfigDto) {
        return new ResponseEntity<>(coreConfigService.addCoreConfig(coreConfigDto), HttpStatus.OK);
    }

    @GetMapping("/{coreConfigId}")
    @Operation(summary = "Get core config", description = "Get core config by id")
    public ResponseEntity<RequestWrapperDTO<Object, CoreConfigDto> > getCoreConfigById(@PathVariable("coreConfigId") String coreConfigId) {
        return new ResponseEntity<>(coreConfigService.getCoreConfigById(coreConfigId), HttpStatus.OK);
    }

    @GetMapping("/getCoreConfigByCode")
    @Operation(summary = "Get core config by code", description = "Get core config by coreConfigCode")
    public ResponseEntity<RequestWrapperDTO<Object, List<CoreConfigDto>> > getCoreConfigByCode(
            @RequestParam("coreConfigCode") String coreConfigCode,
            @RequestParam(required = false) String locale) {
        return new ResponseEntity<>(coreConfigService.getCoreConfigByCode(coreConfigCode, locale), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get all core config", description = "Get all core config")
    public ResponseEntity<RequestWrapperDTO<Object, List<CoreConfigDto>> > getAllCoreConfig(
            @RequestParam(required = false) String locale) {
        return new ResponseEntity<>(coreConfigService.getAllCoreConfig(locale), HttpStatus.OK);
    }

    @GetMapping("/getAllActiveCoreConfig")
    @Operation(summary = "Get all core config", description = "Get all core config")
    public ResponseEntity<RequestWrapperDTO<Object, List<CoreConfigDto>> > getAllActiveCoreConfig(
            @RequestParam(required = false) String locale) {
        return new ResponseEntity<>(coreConfigService.getAllActiveCoreConfig(locale), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update core config", description = "update core config Details")
    public ResponseEntity<RequestWrapperDTO<String, String>> updateCoreConfig(@RequestBody List<CoreConfigDto> coreConfigDto) {
        return new ResponseEntity<>(coreConfigService.updateCoreConfig(coreConfigDto), HttpStatus.OK);
    }

    @DeleteMapping("/{coreConfigId}")
    @Operation(summary = "Delete core config By Id", description = "Delete core config By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCoreConfigById(@PathVariable("coreConfigId") String coreConfigId) {
        return new ResponseEntity<>(coreConfigService.deleteCoreConfigById(coreConfigId), HttpStatus.OK);
    }
    
    @GetMapping("/getAllCoreConfigWithShippingMethods")
    @Operation(summary = "Get all core config With Shipping Methods", description = "Get all core config With Shipping Methods")
    public ResponseEntity<RequestWrapperDTO<Object, List<CoreConfigDto>> > getAllCoreConfigWithShippingMethods(
            @RequestParam(required = false) String locale) {
        return new ResponseEntity<>(coreConfigService.getAllCoreConfigWithShippingMethods(locale), HttpStatus.OK);
    }

}
