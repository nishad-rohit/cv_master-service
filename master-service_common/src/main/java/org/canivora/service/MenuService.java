package org.canivora.service;

import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.MenuDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;

import java.util.List;

public interface MenuService {
    RequestWrapperDTO<MenuDto, MenuDto> addMenu(MenuDto menuDto);
    RequestWrapperDTO<Object, List<MenuDto>> getAllMenu(Integer page, Integer size, String locale);
    RequestWrapperDTO<MenuDto, MenuDto> updateMenu(MenuDto menuDto);
    RequestWrapperDTO<String, Object> deleteMenuById(String menuId);
    RequestWrapperDTO<String, Object> uploadMenuImageAndIcon(String menuId, MultipartFile categoryIcon);
    RequestWrapperDTO<String, MenuDto> findByMenuId(String menuId, String locale);
    RequestWrapperDTO<String, List<MenuDto>> findChildMenuWithParentId( String locale);
    RequestWrapperDTO<String, List<MenuDto>> findMenuByLocale(String locale);
    RequestWrapperDTO<String, List<MenuDto>> searchMenu(String menuQuery, MenuDto menuDto, Integer page, Integer size);

    RequestWrapperDTO<MenuDto, List<MenuDto>> sortMenu(MenuDto menuDto, int page, int size);

    RequestWrapperDTO<String, List<MenuDto>> filterMenu(Integer position, Status status, Integer page, Integer size);
}
