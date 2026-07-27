package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.ChannelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/channel")
@RestController
@Slf4j
@RequiredArgsConstructor
public class ChannelController {
    private final ChannelService channelService;
    @PostMapping
    @Operation(summary = "Add Channel", description = "Add Channel Details")
    public ResponseEntity<RequestWrapperDTO<ChannelDto, ChannelDto>> addChannel(@RequestBody ChannelDto channelDto) {
        return new ResponseEntity<>(channelService.addChannel(channelDto), HttpStatus.OK);
    }

    @GetMapping("/getAllChannel/{page}/{size}")
    @Operation(summary = "Get All Channel list", description = "Get all Channel List")
    public ResponseEntity<RequestWrapperDTO<Object, List<ChannelDto>>> getAllChannel( @PathVariable(name = "page") Integer page,
                                                                                      @PathVariable(name = "size") Integer size) {
        return new ResponseEntity<>(channelService.getAllChannelInPagination(page, size), HttpStatus.OK);
    }

    @GetMapping("/{channelId}")
    @Operation(summary = "Get Channel By Id", description = "Get Channel By Id")
    public ResponseEntity<RequestWrapperDTO<String, ChannelDto>> getChannelById(@PathVariable("channelId") String channelId) {
        return new ResponseEntity<>(channelService.getChannelById(channelId), HttpStatus.OK);
    }
    @GetMapping("/getDefaultChannel")
    @Operation(summary = "Get Channel By Id", description = "Get Channel By Id")
    public ResponseEntity<RequestWrapperDTO<String, ChannelDto>> getDefaultChannel() {
        return new ResponseEntity<>(channelService.getDefaultChannel(), HttpStatus.OK);
    }
    @GetMapping
    @Operation(summary = "Get All Channel list", description = "Get all Channel List")
    public ResponseEntity<RequestWrapperDTO<Object, List<ChannelDto>>> getAllChannel() {
        return new ResponseEntity<>(channelService.getAllChannel(), HttpStatus.OK);
    }

    @GetMapping("/searchChannel/{channelQuery}/{page}/{size}")
    @Operation(summary = "Get All Channel list", description = "Get all Channel List")
    public ResponseEntity<RequestWrapperDTO<String, List<ChannelDto>>> searchChannel(
    		@RequestParam(required = false) String channelId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
    		@PathVariable("channelQuery") String channelQuery,
    		@PathVariable(name = "page") Integer page,
    		@PathVariable(name = "size") Integer size) {
    	ChannelDto channelDto = new ChannelDto();
        channelDto.setChannelId(channelId);
        channelDto.setCode(code);
        channelDto.setName(name);
        channelDto.setPage(page);
        channelDto.setSize(size);
        return new ResponseEntity<>(channelService.searchChannel(channelQuery, channelDto, page, size), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Channel", description = "update Channel Details")
    public ResponseEntity<RequestWrapperDTO<ChannelDto, ChannelDto>> updateChannel(@RequestBody ChannelDto channelDto) {
        return new ResponseEntity<>(channelService.updateChannel(channelDto), HttpStatus.OK);
    }

    @DeleteMapping("/{channelId}")
    @Operation(summary = "Delete TChannel By Id", description = "Delete Channel By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteChannel(@PathVariable("channelId") String channelId) {
        return new ResponseEntity<>(channelService.deleteChannel(channelId), HttpStatus.OK);
    }

    @PutMapping("/uploadChannelLogo")
    @Operation(summary = "update Slider image ", description = "update Locale Details")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadChannelLogo(@RequestParam("channelId") String sliderId,
                                 @RequestPart(value = "channelLogo", required = false) MultipartFile channelLogo,
                                 @RequestPart(value = "faviconImage", required = false) MultipartFile faviconImage) {
        return new ResponseEntity<>(channelService.uploadChannelLogo(sliderId, channelLogo, faviconImage), HttpStatus.OK);
    }


    @DeleteMapping("/deleteChannelFaviconOrLogo/{channelId}/{isLogo}")
    @Operation(summary = "Delete channel images By Id", description = "Delete channel images By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteChannelFaviconOrLogo(@PathVariable("channelId") String channelId,
                                                                                        @PathVariable("isLogo") Boolean isLogo) {
        return new ResponseEntity<>(channelService.deleteChannelFaviconOrLogo(channelId, isLogo), HttpStatus.OK);
    }

    @GetMapping("/sortChannel")
    @Operation(summary = "sort locale", description = "sort locale")
    public ResponseEntity<RequestWrapperDTO<ChannelDto, List<ChannelDto>>> sortChannel(
            @RequestParam(required = false) String channelId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam int page,
            @RequestParam int size) {
        ChannelDto channelDto = new ChannelDto();
        channelDto.setChannelId(channelId);
        channelDto.setCode(code);
        channelDto.setName(name);
        channelDto.setPage(page);
        channelDto.setSize(size);
         return new ResponseEntity<>(channelService.sortChannel(channelDto), HttpStatus.OK);
    }

 }