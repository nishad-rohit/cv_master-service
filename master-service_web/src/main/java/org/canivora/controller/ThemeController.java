package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.ThemeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.ThemeDto;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/theme")
@RestController
@Slf4j
@RequiredArgsConstructor
public class ThemeController {
    private final ThemeService themeService;
    @PostMapping
    @Operation(summary = "Add Theme", description = "Add Theme Details")
    public ResponseEntity<RequestWrapperDTO<ThemeDto, ThemeDto>> addTheme(@RequestBody ThemeDto themeDto) {
        return new ResponseEntity<>(themeService.addTheme(themeDto), HttpStatus.OK);
    }



    @GetMapping("/{themeId}/{locale}")
    @Operation(summary = "Get Theme by id", description = "Get Theme by id")
    public ResponseEntity<RequestWrapperDTO<String, ThemeDto> > getThemeById(@PathVariable("themeId") String themeId,
    		@PathVariable("locale") String locale, @RequestParam(required = false) String userId) {
        return new ResponseEntity<>(themeService.getThemeById(themeId, locale, userId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Theme", description = "update Theme Details")
    public ResponseEntity<RequestWrapperDTO<ThemeDto, ThemeDto>> updateTheme(@RequestBody ThemeDto themeDto) {
        return new ResponseEntity<>(themeService.updateTheme(themeDto), HttpStatus.OK);
    }
    @GetMapping
    @Operation(summary = "Get All Theme", description = "Get All Theme")
    public ResponseEntity<RequestWrapperDTO<Object, List<ThemeDto>>> getAllTheme(
            @RequestParam(required = false) String locale,
            @RequestParam Integer page,
            @RequestParam Integer size) {
        return new ResponseEntity<>(themeService.getAllTheme(locale, page, size), HttpStatus.OK);
    }
    @Operation(summary = "Delete Theme Image By Id", description = "Delete theme Image By Id")
    @DeleteMapping("/deleteThemeById/{themeId}")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteThemeById(@PathVariable("themeId") String themeId){
        return new ResponseEntity<>(themeService.deleteThemeById(themeId), HttpStatus.OK);
    }

    @GetMapping("/sortTheme")
    @Operation(summary = "sort theme", description = "sort theme")
    public ResponseEntity<RequestWrapperDTO<ThemeDto, List<ThemeDto>>> sortTheme(
            @RequestParam(required = false) String themeId,
            @RequestParam(required = false) String channelName,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String sortorder,
            @RequestParam(required = false) String statusOrder,
            @RequestParam(required = false) String locale,
            @RequestParam int page,
            @RequestParam int size) {
    	ThemeDto themeDto = new ThemeDto();
    	themeDto.setThemeId(themeId);
    	themeDto.setChannelId(channelName);
    	themeDto.setSortType(type);
    	themeDto.setThemeName(name);
    	themeDto.setOrder(sortorder);
    	themeDto.setStatusOrder(statusOrder);
    	themeDto.setPage(page);
    	themeDto.setSize(size);
    	themeDto.setLocale(locale);
        return new ResponseEntity<>(themeService.sortTheme(themeDto), HttpStatus.OK);
    }
    
    @GetMapping("/searchTheme/{themeQuery}/{page}/{size}")
    @Operation(summary = "Search theme", description = "Search theme")
    public ResponseEntity<RequestWrapperDTO<ThemeDto, List<ThemeDto>>> searchTheme(
            @RequestParam(required = false) String themeId,
            @RequestParam(required = false) String channelName,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String sortorder,
            @RequestParam(required = false) String statusOrder,
            @PathVariable("themeQuery") String themeQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	ThemeDto themeDto = new ThemeDto();
    	themeDto.setThemeId(themeId);
    	themeDto.setChannelId(channelName);
    	themeDto.setSortType(type);
    	themeDto.setThemeName(name);
    	themeDto.setOrder(sortorder);
    	themeDto.setStatusOrder(statusOrder);
    	themeDto.setPage(page);
    	themeDto.setSize(size);
        return new ResponseEntity<>(themeService.searchTheme(themeDto, themeQuery), HttpStatus.OK);
    }

    @Operation(summary = "Delete Theme Image By Id", description = "Delete theme Image By Id")
    @DeleteMapping("/deleteThemeByIdAndKey/{themeId}/{locale}/{type}")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteThemeByIdAndKey(@PathVariable("themeId") String themeId,
    		@RequestParam(required = false) String key,
    		@PathVariable("locale") String locale,
    		@PathVariable("type") String type,
    		@RequestParam(required = false) String footerId){
        return new ResponseEntity<>(themeService.deleteThemeByIdAndKey(themeId, key, locale, footerId, type), HttpStatus.OK);
    }
    
    @PutMapping("/uploadSliderImage")
    @Operation(summary = "Upload Slider Image", description = "Upload Slider Image")
    public ResponseEntity<RequestWrapperDTO<String, String>> uploadSliderImage(
            @RequestPart(value = "sliderImage", required = false) MultipartFile sliderImage){
        return new ResponseEntity<>(themeService.uploadSliderImage(sliderImage), HttpStatus.OK);
    }
}
