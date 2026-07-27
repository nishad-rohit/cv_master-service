package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.dto.PaymentConfigDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.PaymentType;
import org.canivora.service.PaymentConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/payment-config")
@RestController
@Slf4j
@RequiredArgsConstructor
public class PaymentConfigController {
    private final PaymentConfigService paymentConfigService;

    @PostMapping
    @Operation(summary = "Add payment config", description = "Add payment config")
    public ResponseEntity<RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto>>
    savePayConfigDetails(@RequestBody PaymentConfigDto paymentConfigDto) {
        return new ResponseEntity<>(paymentConfigService.savePayConfigDetails(paymentConfigDto), HttpStatus.OK);
    }

    @GetMapping("/{paymentType}")
    @Operation(summary = "Get payment config by type", description = "Get payment config by type")
    public ResponseEntity<RequestWrapperDTO<PaymentType, PaymentConfigDto>>
    getConfigDetailsByType(@PathVariable("paymentType") PaymentType paymentType) {
        return new ResponseEntity<>(paymentConfigService.getConfigDetailsByType(paymentType), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update payment config", description = "update payment config")
    public ResponseEntity<RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto>>
    updatePayConfigDetails(@RequestBody PaymentConfigDto paymentConfigDto) {
        return new ResponseEntity<>(paymentConfigService.updatePayConfigDetails(paymentConfigDto), HttpStatus.OK);
    }

}
