package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.service.MenuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.MenuDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/menu")
@RestController
@Slf4j
@RequiredArgsConstructor
public class MenuController {
    private final MenuService menuService;
    @PostMapping
    @Operation(summary = "Add Menu", description = "Add Menu Details")
    public ResponseEntity<RequestWrapperDTO<MenuDto, MenuDto>> addMenu(@RequestBody MenuDto menuDto) {
        return new ResponseEntity<>(menuService.addMenu(menuDto), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get All Menu", description = "Get All Menu")
    public ResponseEntity<RequestWrapperDTO<Object, List<MenuDto>> > getAllMenu(
            @RequestParam(name = "page") Integer page,
            @RequestParam(name = "size") Integer size ,
            @RequestParam(name = "locale", required = false) String locale) {
        return new ResponseEntity<>(menuService.getAllMenu(page, size, locale), HttpStatus.OK);
    }

    @GetMapping("/findByMenuIdAndLocale")
    @Operation(summary = "Get Menu by id", description = "Get Menu by id")
    public ResponseEntity<RequestWrapperDTO<String, MenuDto>> findByMenuIdAndLocale(@RequestParam("menuId") String menuId,
                                                                                    @RequestParam(name = "locale", required = false) String locale) {
        return new ResponseEntity<>(menuService.findByMenuId(menuId, locale), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Menu", description = "update Menu Details")
    public ResponseEntity<RequestWrapperDTO<MenuDto, MenuDto>> updateMenu(@RequestBody MenuDto localeDto) {
        return new ResponseEntity<>(menuService.updateMenu(localeDto), HttpStatus.OK);
    }

    @PutMapping("/uploadMenuImageAndIcon")
    @Operation(summary = "Update Category and category Icon image", description = "Update Category and category Icon image")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadMenuImageAndIcon(
            @RequestParam("menuId") String menuId,
            @RequestPart(value ="icon", required = false) MultipartFile icon){
        return new ResponseEntity<>(menuService.uploadMenuImageAndIcon(menuId, icon), HttpStatus.OK);
    }

    @GetMapping(value = "/findChildMenuWithParentId")
    @Operation(summary = "Checking  Menu By menuId", description = "Checking Menu By menuId")
    public ResponseEntity<RequestWrapperDTO<String, List<MenuDto>>> findChildMenuWithParentId(@RequestParam(value = "locale",
                                                                                               required = false) String locale) {
        return new ResponseEntity<>(menuService.findChildMenuWithParentId(locale), HttpStatus.OK);
    }

    @GetMapping("/findMenuByLocale/{locale}")
    @Operation(summary = "Get Menu by Locale", description = "Get Menu by Locale")
    public ResponseEntity<RequestWrapperDTO<String, List<MenuDto>>> findMenuByLocale(@PathVariable("locale") String locale) {
        return new ResponseEntity<>(menuService.findMenuByLocale(locale), HttpStatus.OK);
    }

    @GetMapping("/searchMenu")
    @Operation(summary = "search Menu ", description = "search Menu ")
    public ResponseEntity<RequestWrapperDTO<String, List<MenuDto>>> searchMenu(
    		@RequestParam(required = false) String menuId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) Status status,
    		@RequestParam("menuQuery") String menuQuery,
    		@RequestParam(name = "page") Integer page,
    		@RequestParam(name = "size") Integer size) {
    	MenuDto menuDto = new MenuDto();
        menuDto.setMenuId(menuId);
        menuDto.setTitle(title);
        menuDto.setPosition(position);
        menuDto.setMenuUrl(url);
        menuDto.setStatus(status);
        return new ResponseEntity<>(menuService.searchMenu(menuQuery, menuDto, page, size), HttpStatus.OK);
    }

    @DeleteMapping("/{menuId}")
    @Operation(summary = "Delete Menu By Id", description = "Delete Menu By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteMenuById(@PathVariable("menuId") String menuId) {
        return new ResponseEntity<>(menuService.deleteMenuById(menuId), HttpStatus.OK);
    }

    @GetMapping("/sortMenu")
    @Operation(summary = "sort menu", description = "sort menu")
    public ResponseEntity<RequestWrapperDTO<MenuDto, List<MenuDto>>> sortMenu(
            @RequestParam(required = false) String menuId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) Status status,
            @RequestParam(required = true) String locale,
            @RequestParam int page,
            @RequestParam int size) {
        MenuDto menuDto = new MenuDto();
        menuDto.setMenuId(menuId);
        menuDto.setTitle(title);
        menuDto.setPosition(position);
        menuDto.setMenuUrl(url);
        menuDto.setStatus(status);
        menuDto.setLocale(locale);
        return new ResponseEntity<>(menuService.sortMenu(menuDto, page, size), HttpStatus.OK);
    }
    @GetMapping("/filterMenu")
    @Operation(summary = "search Menu ", description = "search Menu ")
    public ResponseEntity<RequestWrapperDTO<String, List<MenuDto>>> filterMenu(@RequestParam(required = false) Integer position,
                                                                               @RequestParam(required = false) Status status,
                                                                               @RequestParam(name = "page") Integer page,
                                                                               @RequestParam(name = "size") Integer size) {
        return new ResponseEntity<>(menuService.filterMenu(position, status, page, size), HttpStatus.OK);
    }
}
