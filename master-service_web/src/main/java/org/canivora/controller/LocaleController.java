package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.LocaleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.LocaleDirection;
import org.canivora.utils.CommonUtil;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/locales")
@RestController
@Slf4j
@RequiredArgsConstructor
public class LocaleController {
    private final LocaleService localeService;

    @PutMapping("/addLocaleWithImage")
    @Operation(summary = "Add Locale", description = "Add Locale Details")
    public ResponseEntity<RequestWrapperDTO<LocaleDto, LocaleDto>> addLocale(@RequestPart("localeDto") String localeDto,
    		@RequestPart(value ="localeImage", required = false) MultipartFile localeImage) {
        return new ResponseEntity<>(localeService.addLocale(localeDto, localeImage), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get All Locale", description = "Get All Locale")
    public ResponseEntity<RequestWrapperDTO<Object, List<LocaleDto>> > getAllLocale() {
        return new ResponseEntity<>(localeService.getAllLocale(), HttpStatus.OK);
    }

    @GetMapping("/getAllLocalePagination/{page}/{size}")
    @Operation(summary = "Get All Locale", description = "Get All Locale")
    public ResponseEntity<RequestWrapperDTO<Object, List<LocaleDto>> > getAllLocalePagination(
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(localeService.getAllLocalePagination(page, size), HttpStatus.OK);
    }

    @GetMapping("/{localeId}")
    @Operation(summary = "Get Locale by id", description = "Get Locale by id")
    public ResponseEntity<RequestWrapperDTO<Object, LocaleDto> > getLocaleById(@PathVariable("localeId") String localeId) {
        return new ResponseEntity<>(localeService.getLocaleById(localeId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Locale", description = "update Locale Details")
    public ResponseEntity<RequestWrapperDTO<LocaleDto, LocaleDto>> updateLocale(@RequestBody LocaleDto localeDto) {
        return new ResponseEntity<>(localeService.updateLocale(localeDto), HttpStatus.OK);
    }

    @DeleteMapping("/{localeId}")
    @Operation(summary = "Delete locale By Id", description = "Delete locale By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteLocaleById(@PathVariable("localeId") String localeId) {
        return new ResponseEntity<>(localeService.deleteLocaleById(localeId), HttpStatus.OK);
    }


    @GetMapping("/getLocaleList")
    @Operation(summary = "Get All localeList", description = "Get All localeList")
    public ResponseEntity<RequestWrapperDTO<Object, List<LocaleDto>>> getLocaleList() {
        return new ResponseEntity<>(localeService.getLocaleList(), HttpStatus.OK);
    }

    @GetMapping("/searchLocale/{localeQuery}/{page}/{size}")
    @Operation(summary = "Get All localeList", description = "Get All localeList")
    public ResponseEntity<RequestWrapperDTO<String, List<LocaleDto>>> searchLocale(
    		@RequestParam(required = false) String localeId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String direction,
    		@PathVariable("localeQuery") String localeQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	LocaleDto localeDto = new LocaleDto();
        localeDto.setLocaleId(localeId);
        localeDto.setCode(code);
        localeDto.setName(name);
        localeDto.setPage(page);
        localeDto.setSize(size);
        localeDto.setLocaleImage(status);
        return new ResponseEntity<>(localeService.searchLocale(localeQuery, localeDto, page, size), HttpStatus.OK);
    }


    @PutMapping("/uploadLocaleImage")
    @Operation(summary = "update Slider image ", description = "update Locale Details")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadLocaleImage(@RequestParam("localeId") String localeId,
                                                                              @RequestPart("localeImage") MultipartFile localeImage) {
        return new ResponseEntity<>(localeService.uploadLocaleImage(localeId, localeImage), HttpStatus.OK);
    }

    @Operation(summary = "Delete Product Image By Id", description = "Delete Product Image By Id")
    @DeleteMapping("/deleteLocaleLogo/{localeId}")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteLocaleLogo(@PathVariable("localeId") String localeId) {
        return new ResponseEntity<>(localeService.deleteLocaleLogo(localeId), HttpStatus.OK);
    }

    @GetMapping("/sortLocale")
    @Operation(summary = "sort locale", description = "sort locale")
    public ResponseEntity<RequestWrapperDTO<LocaleDto, List<LocaleDto>>> sortLocale(
            @RequestParam(required = false) String localeId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String direction,
            @RequestParam int page,
            @RequestParam int size) {
        LocaleDto localeDto = new LocaleDto();
        localeDto.setLocaleId(localeId);
        localeDto.setCode(code);
        localeDto.setName(name);
        localeDto.setPage(page);
        localeDto.setSize(size);
        localeDto.setLocaleImage(status);
        if (!CommonUtil.isNullOrEmpty(direction)){
            if (direction.equals("ASC")){
                localeDto.setDirection(LocaleDirection.RTL);
            }
            if (direction.equals("DESC")){
                localeDto.setDirection(LocaleDirection.LTR);
            }
        }
        return new ResponseEntity<>(localeService.sortLocale(localeDto), HttpStatus.OK);
    }
}
