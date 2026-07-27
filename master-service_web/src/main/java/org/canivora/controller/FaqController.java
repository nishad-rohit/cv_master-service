package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.service.FaqService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.FaqDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/faq")
@CrossOrigin
@RequiredArgsConstructor
public class FaqController {
    private final FaqService faqService;

    @PostMapping
    @Operation(summary = "Add FAQ", description = "Add FAQ Details")
    public ResponseEntity<RequestWrapperDTO<FaqDto, FaqDto>> addUserEnquiry(@RequestBody FaqDto faqDto) {
        return new ResponseEntity<>(faqService.addFaq(faqDto), HttpStatus.OK);
    }

    @GetMapping(value =  {"/getAllFaq"})
    @Operation(summary = "Get All uFAQ", description = "Get All FAQ")
    public ResponseEntity<RequestWrapperDTO<Object, List<FaqDto>> > getAllFaq(
            @RequestParam(name = "page") Integer page,
            @RequestParam(name = "size") Integer size,
            @RequestParam(name = "locale", required = false) String locale) {
        return new ResponseEntity<>(faqService.getAllFaq(page, size, locale), HttpStatus.OK);
    }

    @GetMapping("/")
    @Operation(summary = "Get FAQ by id", description = "Get FAQ by id")
    public ResponseEntity<RequestWrapperDTO<String, FaqDto> > getUserEnquiryById(
            @RequestParam("faqId") String faqId, @RequestParam(name = "locale", required = false) String locale ) {
        return new ResponseEntity<>(faqService.getFaqById(faqId, locale), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update  FAQ", description = "update FAQ Details")
    public ResponseEntity<RequestWrapperDTO<FaqDto, FaqDto>> updateFaq(@RequestBody FaqDto faqDto) {
        return new ResponseEntity<>(faqService.updateFaq(faqDto), HttpStatus.OK);
    }

    @DeleteMapping("/{faqId}")
    @Operation(summary = "Delete faq By Id", description = "Delete faq By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteUserEnquiryById(@PathVariable("faqId") String faqId) {
        return new ResponseEntity<>(faqService.deleteUFaqById(faqId), HttpStatus.OK);
    }
    @GetMapping("/searchFaq/{faqQuery}/{page}/{size}")
    @Operation(summary = "Get Slider by id", description = "Get Slider by id")
    public ResponseEntity<RequestWrapperDTO<String, List<FaqDto>> > searchFaq(
    		@RequestParam(required = false) String faqId,
    		@RequestParam(required = false) String question,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) boolean isActive,
            @RequestParam String locale,
    		@PathVariable("faqQuery") String faqQuery,
    		@PathVariable(name = "page") Integer page,
    		@PathVariable(name = "size") Integer size) {
    	FaqDto faqDto=new FaqDto();
    	faqDto.setFaqId(faqId);
        faqDto.setLocale(locale);
        faqDto.setPosition(position != null ? position : 0);
        faqDto.setIsActive(isActive);
        faqDto.setQuestion(question);
        return new ResponseEntity<>(faqService.searchFaq(faqQuery, faqDto,  page, size), HttpStatus.OK);
    }

    @GetMapping("/sortFaq")
    @Operation(summary = "sort slider", description = "sort slider")
    public ResponseEntity<RequestWrapperDTO<String, List<FaqDto>>> sortFaq(
    		@RequestParam(required = false) String faqId,
            @RequestParam(required = false) String question,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) boolean isActive,
            @RequestParam String locale,
            @RequestParam int page,
            @RequestParam int size) {
        FaqDto faqDto=new FaqDto();
        faqDto.setFaqId(faqId);
        faqDto.setLocale(locale);
        faqDto.setPosition(position != null ? position : 0);
        faqDto.setIsActive(isActive);
        faqDto.setQuestion(question);
        return new ResponseEntity<>(faqService.sortFaq(faqDto, page, size), HttpStatus.OK);
    }
}
