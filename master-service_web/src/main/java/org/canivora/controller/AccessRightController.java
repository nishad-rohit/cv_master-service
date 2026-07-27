package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.builder.AccessRightBuilder;
import org.canivora.exception.MasterCheckedBusinessException;
import org.canivora.service.AccessRightService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.AccessRightDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/access-rights")
@RestController
@RequiredArgsConstructor
public class AccessRightController {
    private final AccessRightService accessRightService;

    @PostMapping
    @Operation(summary = "Add Access Right", description = "Add Access Right Details")
    public ResponseEntity<RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>>> addAccessRight(@RequestBody AccessRightDto accessRightDto)
            throws MasterCheckedBusinessException {
        return new ResponseEntity<>(accessRightService.addAccessRight(accessRightDto), HttpStatus.OK);
    }

    @PostMapping("/list")
    @Operation(summary = "Add Access Right", description = "Add Access Right list Details")
    public ResponseEntity<RequestWrapperDTO<List<AccessRightDto>, List<AccessRightBuilder>>> addAccessRightList(@RequestBody List<AccessRightDto>
                                                                                                                            accessRights)
            throws MasterCheckedBusinessException {
        return new ResponseEntity<>(accessRightService.addAccessRightList(accessRights), HttpStatus.OK);
    }


    @GetMapping("/{accessRightsId}")
    @Operation(summary = "Get Access Right by id", description = "Get Access Right by id")
    public ResponseEntity<RequestWrapperDTO<String, List<AccessRightBuilder>> > getAccessRightById(@PathVariable("accessRightsId")
                                                                                                       String accessRightsId)
            throws MasterCheckedBusinessException {
        return new ResponseEntity<>(accessRightService.getAccessRightById(accessRightsId), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "get AccessRight Builder", description = "Access Right in pagination")
    public ResponseEntity<RequestWrapperDTO<Object, List<AccessRightBuilder>>> getAllAccessRights(
            @PathVariable(name = "page", required = false) Integer page,
            @PathVariable(name = "size", required = false) Integer size) throws MasterCheckedBusinessException {
        return new ResponseEntity<>(accessRightService.getAllAccessRights(page, size), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = " update Access Right ", description = "update Access Right")
    public ResponseEntity<RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>>> updateAccessRight(@RequestBody AccessRightDto accessRights) {
        return new ResponseEntity<>(accessRightService.updateAccessRight(accessRights), HttpStatus.OK);
    }
    @DeleteMapping("/{accessRightsId}")
    @Operation(summary = "Delete Access Right By Id", description = "Delete Access Right By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteAccessRight(@PathVariable("accessRightsId") String accessRightsId) {
        return new ResponseEntity<>(accessRightService.deleteAccessRight(accessRightsId), HttpStatus.OK);
    }
}
