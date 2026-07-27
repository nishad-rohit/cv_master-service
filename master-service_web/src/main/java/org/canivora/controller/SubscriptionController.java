package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SubscriptionDto;
import org.canivora.enums.Status;
import org.canivora.service.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/subscription")
@CrossOrigin
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subscriptionService;


    @PostMapping
    @Operation(summary = "Add Subscription", description = "Add Subscription Details")
    public ResponseEntity<RequestWrapperDTO<SubscriptionDto, SubscriptionDto>> addSubscription(@RequestBody SubscriptionDto subscriptionDto) {
        return new ResponseEntity<>(subscriptionService.addSubscription(subscriptionDto), HttpStatus.OK);
    }

    @GetMapping("/getAllSubscription/{page}/{size}")
    @Operation(summary = "Get Subscription by id", description = "Get Subscription by id")
    public ResponseEntity<RequestWrapperDTO<Object, List<SubscriptionDto>> > getAllSubscription(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size,
            @RequestParam(required = false) String subscriptionId,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String duration,
            @RequestParam(required = false) String durationPeriod){
        SubscriptionDto subscriptionSortDto=new SubscriptionDto();
        subscriptionSortDto.setSubscriptionId(subscriptionId);
        subscriptionSortDto.setDescription(description);
        subscriptionSortDto.setTitle(title);
        subscriptionSortDto.setStatus(status);
        subscriptionSortDto.setDuration(duration);
        subscriptionSortDto.setDurationPeriod(durationPeriod);
        return new ResponseEntity<>(subscriptionService.getAllSubscription(page, size, subscriptionSortDto), HttpStatus.OK);
    }

    @GetMapping("/{subscriptionId}")
    @Operation(summary = "Get Subscription by id", description = "Get Subscription by id")
    public ResponseEntity<RequestWrapperDTO<String, SubscriptionDto> > findBySubscriptionId(@PathVariable("subscriptionId") String subscriptionId) {
        return new ResponseEntity<>(subscriptionService.findBySubscriptionId(subscriptionId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Subscription", description = "update Subscription Details")
    public ResponseEntity<RequestWrapperDTO<SubscriptionDto, SubscriptionDto>> updateSubscription(@RequestBody SubscriptionDto subscriptionDto) {
        return new ResponseEntity<>(subscriptionService.updateSubscription(subscriptionDto), HttpStatus.OK);
    }
    @DeleteMapping("/{subscriptionId}")
    @Operation(summary = "delete Subscription by id", description = "delete Subscription by id")
    public ResponseEntity<RequestWrapperDTO<String, Object> > deleteSubscriptionById(@PathVariable("subscriptionId") String subscriptionId) {
        return new ResponseEntity<>(subscriptionService.deleteSubscriptionById(subscriptionId), HttpStatus.OK);
    }

}
