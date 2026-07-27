package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.AdminConfigurationDesignService;
import org.canivora.dto.AdminConfigDesignDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/admin-config")
@RestController
@Slf4j
@RequiredArgsConstructor
public class AdminConfigurationDesignController {
    private final AdminConfigurationDesignService adminConfigurationDesignService;

    @Operation(summary = "Add new Admin Config", description = "Add new Admin Config")
    @PostMapping
    public ResponseEntity<RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto>> saveAdminConfig() {
        return new ResponseEntity<>(adminConfigurationDesignService.saveAdminConfig(), HttpStatus.OK);
    }

    @PutMapping("/uploadAdminConfigAndLogo")
    @Operation(summary = "Update Admin Config image and logo", description = "Update Admin Config image")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadAdminConfigAndLogo(
            @RequestParam("adminConfigId") String adminConfigId,
            @RequestPart(value = "favicon", required = false) MultipartFile favicon,
            @RequestPart(value ="logo", required = false) MultipartFile logo,
            @RequestPart(value ="loginLogo", required = false) MultipartFile loginLogo){
        return new ResponseEntity<>(adminConfigurationDesignService.uploadAdminConfigAndLogo(adminConfigId, favicon, logo, loginLogo), HttpStatus.OK);
    }

    @DeleteMapping("/{adminConfigId}")
    @Operation(summary = "Delete Admin Config By Id", description = "Delete Admin Config By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteAdminConfigId(@PathVariable("adminConfigId") String adminConfigId) {
        return new ResponseEntity<>(adminConfigurationDesignService.deleteAdminConfigId(adminConfigId), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Checking  Category By categoryId", description = "Checking Category By categoryId")
    public ResponseEntity<RequestWrapperDTO<String, List<AdminConfigDesignDto>>> findAdminConfig() {
        return new ResponseEntity<>(adminConfigurationDesignService.findAdminConfig(), HttpStatus.OK);
    }
    @Operation(summary = "Add new Admin Config", description = "Add new Admin Config")
    @PostMapping("/saveAdminConfigDetails")
    public ResponseEntity<RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto>> saveAdminConfigDetails(
            @RequestBody AdminConfigDesignDto configDto) {
        return new ResponseEntity<>(adminConfigurationDesignService.saveAdminConfigDetails(configDto), HttpStatus.OK);
    }

    @DeleteMapping("/deleteAdminConfigImage/{coreConfigId}/{isLogo}/{isLoginLogo}")
    @Operation(summary = "Delete core config By Id", description = "Delete core config By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteAdminConfigImage(
            @PathVariable("coreConfigId") String adminDesignId,
            @PathVariable("isLogo") Boolean isLogo,
            @PathVariable("isLoginLogo") Boolean isLoginLogo) {
        return new ResponseEntity<>(adminConfigurationDesignService.deleteAdminConfigImage(adminDesignId, isLogo, isLoginLogo), HttpStatus.OK);
    }

}
