package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.CmsPageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.CmsPageDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/cms")
@RestController
@Slf4j
@RequiredArgsConstructor
public class CmsPageController {
    private final CmsPageService cmsPageService;

    @PostMapping
    @Operation(summary = "Add Cms Page", description = "Add Cms Page Details")
    public ResponseEntity<RequestWrapperDTO<CmsPageDto, CmsPageDto>> addCmsPage(@RequestBody CmsPageDto cmsPageDto) {
        return new ResponseEntity<>(cmsPageService.addCmsPage(cmsPageDto), HttpStatus.OK);
    }

    @GetMapping(value =  {"/{page}/{size}/{locale}"})
    @Operation(summary = "Get All Cms Page", description = "Get All Cms Page")
    public ResponseEntity<RequestWrapperDTO<Object, List<CmsPageDto>>> getAllCmsPage(
            @RequestParam(name = "page") Integer page,
            @RequestParam(name = "size") Integer size,
            @RequestParam(name = "locale", required = false) String locale) {
        return new ResponseEntity<>(cmsPageService.getAllCmsPage(page, size, locale), HttpStatus.OK);
    }
    @GetMapping(value =  {"/exportAllCmsPage"})
    @Operation(summary = "export  Cms Page", description = "export All Cms Page")
    public ResponseEntity<RequestWrapperDTO<Object, List<CmsPageDto>>> exportAllCmsPage() {
        return new ResponseEntity<>(cmsPageService.exportAllCmsPage(), HttpStatus.OK);
    }

    @GetMapping("/{cmsPageId}")
    @Operation(summary = "Get Cms Page by id", description = "Get Cms Page by id")
    public ResponseEntity<RequestWrapperDTO<Object, CmsPageDto> > getCmsPageById(@PathVariable("cmsPageId") String cmsPageId) {
        return new ResponseEntity<>(cmsPageService.getCmsPageById(cmsPageId), HttpStatus.OK);
    }

    @GetMapping("/getCmsPageByIdAndLocale/{cmsUrl}/{locale}")
    @Operation(summary = "Get Cms Page by cmsUrl", description = "Get Cms Page by cmsUrl")
    public ResponseEntity<RequestWrapperDTO<Object, CmsPageDto> > getCmsPageByUrlAndLocale(
            @PathVariable("cmsUrl") String cmsUrl, @PathVariable("locale") String locale) {
        return new ResponseEntity<>(cmsPageService.getCmsPageByUrlAndLocale(cmsUrl, locale), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Cms Page", description = "Cms Page Details")
    public ResponseEntity<RequestWrapperDTO<CmsPageDto, CmsPageDto>> updateCmsPage(@RequestBody CmsPageDto cmsPageDto) {
        return new ResponseEntity<>(cmsPageService.updateCmsPage(cmsPageDto), HttpStatus.OK);
    }

    @DeleteMapping("/{cmsPageId}")
    @Operation(summary = "Delete Cms Page By Id", description = "Delete Cms Page By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCmsPageById(@PathVariable("cmsPageId") String cmsPageId) {
        return new ResponseEntity<>(cmsPageService.deleteCmsPageById(cmsPageId), HttpStatus.OK);
    }

    @GetMapping("/searchCmsPage/{cmsQuery}/{locale}/{page}/{size}")
    @Operation(summary = "Get cms by query", description = "Get cms by query")
    public ResponseEntity<RequestWrapperDTO<String, List<CmsPageDto>> > searchCmsPage(
    		 @RequestParam(required = false)  String cmsPageId,
             @RequestParam(required = false)  String title,
             @RequestParam(required = false)  String urlKey,
             @RequestParam String locale,
    		@PathVariable("cmsQuery") String faqQuery,
             @PathVariable(name = "page") Integer page,
             @PathVariable(name = "size") Integer size) {
    	CmsPageDto cmsPageDto=new CmsPageDto();
        cmsPageDto.setCmsPageId(cmsPageId);
        cmsPageDto.setPageTitle(title);
        cmsPageDto.setUrlKey(urlKey);
        return new ResponseEntity<>(cmsPageService.searchCmsPage(faqQuery, cmsPageDto, locale, page, size), HttpStatus.OK);
    }

    @GetMapping("/sortPage")
    @Operation(summary = "sort cms", description = "sort cms")
    public ResponseEntity<RequestWrapperDTO<CmsPageDto, List<CmsPageDto>>> sortPage(
             @RequestParam(required = false)  String cmsPageId,
            @RequestParam(required = false)  String title,
            @RequestParam(required = false)  String urlKey,
             @RequestParam String locale,
            @RequestParam int page,
            @RequestParam int size) {
        CmsPageDto cmsPageDto=new CmsPageDto();
        cmsPageDto.setCmsPageId(cmsPageId);
        cmsPageDto.setPageTitle(title);
        cmsPageDto.setUrlKey(urlKey);
        return new ResponseEntity<>(cmsPageService.sortPage(cmsPageDto, locale, page, size), HttpStatus.OK);
    }

}
