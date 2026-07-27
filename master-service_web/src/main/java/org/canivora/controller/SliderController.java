package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.service.SliderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SliderDto;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/slider")
@RestController
@RequiredArgsConstructor
public class SliderController {
    private final SliderService sliderService;


    @PostMapping
    @Operation(summary = "Add Slider", description = "Add Slider Details")
    public ResponseEntity<RequestWrapperDTO<SliderDto, SliderDto>> addSlider(@RequestBody SliderDto localeDto) {
        return new ResponseEntity<>(sliderService.addSlider(localeDto), HttpStatus.OK);
    }

    @GetMapping("/getAllSliders")
    @Operation(summary = "Get All Slider", description = "Get All Slider")
    public ResponseEntity<RequestWrapperDTO<Object, List<SliderDto>> > getAllSliders(
            @RequestParam(value = "locale", required = false, defaultValue = "EN") String locale,
            @RequestParam( defaultValue = "MOBILE") String type) {
        return new ResponseEntity<>(sliderService.getAllSliders(locale, type), HttpStatus.OK);
    }

    @GetMapping("/sliderPagination/{page}/{size}/{locale}")
    @Operation(summary = "Get Slider by id", description = "Get Slider by id")
    public ResponseEntity<RequestWrapperDTO<Object, List<SliderDto>> > sliderPagination(
                                                                                    @PathVariable(name = "page") Integer page,
                                                                                    @PathVariable(name = "size") Integer size,
                                                                                    @PathVariable(name = "locale") String locale) {
        return new ResponseEntity<>(sliderService.sliderPagination(page, size, locale), HttpStatus.OK);
    }

    @GetMapping("/{sliderId}")
    @Operation(summary = "Get Slider by id", description = "Get Slider by id")
    public ResponseEntity<RequestWrapperDTO<Object, SliderDto> > getSliderById(@PathVariable("sliderId") String sliderId) {
        return new ResponseEntity<>(sliderService.getSliderById(sliderId), HttpStatus.OK);
    }

    @GetMapping("/searchSlider/{sliderQuery}/{page}/{size}/{locale}")
    @Operation(summary = "Get Slider by id", description = "Get Slider by id")
    public ResponseEntity<RequestWrapperDTO<String, List<SliderDto>> > searchSlider(
    		@RequestParam(required = false) String sliderId,
            @RequestParam(required = false) String shortTitle,
            @RequestParam(required = false) String channelId,
            @RequestParam(required = false) String expireDate,
			   @PathVariable("sliderQuery") String sliderQuery,
			   @PathVariable(name = "page") Integer page,
			   @PathVariable(name = "size") Integer size,
			@PathVariable("locale") String locale) {
    	 SliderDto sliderDto = new SliderDto();
         sliderDto.setSliderId(sliderId);
         sliderDto.setShortTitle(shortTitle);
         sliderDto.setChannelId(channelId);
         sliderDto.setLocale(locale);
         sliderDto.setBannerImagePath(expireDate);
        return new ResponseEntity<>(sliderService.searchSlider(sliderDto, sliderQuery, page, size, locale), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Slider", description = "update Slider Details")
    public ResponseEntity<RequestWrapperDTO<SliderDto, SliderDto>> updateSlider(@RequestBody SliderDto localeDto) {
        return new ResponseEntity<>(sliderService.updateSlider(localeDto), HttpStatus.OK);
    }

    @PutMapping("/uploadSliderImage")
    @Operation(summary = "update Slider image ", description = "update Locale Details")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadSliderImage(@RequestParam("sliderId") String sliderId,
                                                                              @RequestPart("sliderImage") MultipartFile sliderImage) {
        return new ResponseEntity<>(sliderService.uploadSliderImage(sliderId, sliderImage), HttpStatus.OK);
    }

    @DeleteMapping("/{sliderId}")
    @Operation(summary = "Delete Slider By Id", description = "Delete Slider By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteSliderById(@PathVariable("sliderId") String sliderId) {
        return new ResponseEntity<>(sliderService.deleteSliderById(sliderId), HttpStatus.OK);
    }

    @GetMapping("/sortSlider")
    @Operation(summary = "sort slider", description = "sort slider")
    public ResponseEntity<RequestWrapperDTO<SliderDto, List<SliderDto>>> sortSlider(
             @RequestParam(required = false) String sliderId,
             @RequestParam(required = false) String shortTitle,
             @RequestParam(required = false) String channelId,
             @RequestParam String lang,
             @RequestParam(required = false) String locale,
             @RequestParam(required = false) String expireDate,
             @RequestParam int page,
            @RequestParam int size) {
        SliderDto sliderDto = new SliderDto();
        sliderDto.setSliderId(sliderId);
        sliderDto.setShortTitle(shortTitle);
        sliderDto.setChannelId(channelId);
        sliderDto.setLocale(locale);
        sliderDto.setBannerImagePath(expireDate);
        return new ResponseEntity<>(sliderService.sortSlider(sliderDto, page, size, lang), HttpStatus.OK);
    }

}
