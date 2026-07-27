package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.canivora.repository.MenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.MenuDto;
import org.canivora.entity.MenuEntity;
import org.canivora.entity.MenuTranslationEntity;
import org.canivora.enums.Status;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.util.*;
import java.util.stream.Collectors;
@Component
@RequiredArgsConstructor
public class MenuMapper {
    private static MenuRepository menuRepository;
    @Autowired
    public MenuMapper(MenuRepository menuRepository){
        MenuMapper.menuRepository = menuRepository;
    }
    public static MenuDto mapToDto(MenuEntity menuEntity, String locale) {
        MenuDto menuDto = new MenuDto();
        menuDto.setMenuId(menuEntity.getMenuId());
        menuDto.setMenuUrl(menuEntity.getMenuUrl());
        menuDto.setIconPath(menuEntity.getIconPath());
        if (!CommonUtil.isNullOrEmpty(menuEntity.getParentId())){
            menuDto.setParentId(menuEntity.getParentId());
            MenuEntity menuEntities= menuRepository.findById(menuEntity.getParentId()).orElse(null);
            
            
            if (!CommonUtil.isNullOrEmpty(menuEntities)){
            	if (CommonUtil.isNullOrEmpty(locale)) {
            		menuEntities.getMenuTranslation().stream().filter(localeCode -> localeCode.getLocale().equalsIgnoreCase("EN"))
            		.map(localeDto1 -> {
                        menuDto.setParentMenuName(localeDto1.getTitle());
                        return menuDto;
                    }).collect(Collectors.toList());
                } else {
                	menuEntities.getMenuTranslation().stream().filter(localeCode -> localeCode.getLocale().equals(locale))
                	.map(localeDto1 -> {
                		menuDto.setParentMenuName(localeDto1.getTitle());
                        return menuDto;
                    }).collect(Collectors.toList());
                }
            }

        }
        menuDto.setPosition(menuEntity.getPosition());
        menuDto.setStatus(menuEntity.getStatus());
        if (CommonUtil.isNullOrEmpty(locale)) {
            menuEntity.getMenuTranslation().stream().filter(localeCode -> localeCode.getLocale().equalsIgnoreCase("EN")).map(localeDto1 -> {
                menuDto.setLocale(localeDto1.getLocale());
                menuDto.setTitle(localeDto1.getTitle());
                return menuDto;
            }).collect(Collectors.toList());
        } else {
            menuEntity.getMenuTranslation().stream().filter(localeCode -> localeCode.getLocale().equals(locale)).map(localeDto1 -> {
                menuDto.setLocale(localeDto1.getLocale());
                menuDto.setTitle(localeDto1.getTitle());
                return menuDto;
            }).collect(Collectors.toList());
        }
        return menuDto;
    }

    private static List<MenuTranslationEntity> mapToMenuTranslationEntity(MenuEntity menuEntity, MenuDto menuDto, List<LocaleDto> localeDto) {
        return localeDto.stream().map(localeDto1 -> {
            MenuTranslationEntity menuTranslationEntity = new MenuTranslationEntity();
            menuTranslationEntity.setLocale(localeDto1.getCode());
            menuTranslationEntity.setTitle(menuDto.getTitle());
            menuTranslationEntity.setMenu(menuEntity);
            return menuTranslationEntity;
        }).collect(Collectors.toList());
    }


    public static MenuEntity mapToEntity(MenuDto menuDto, List<LocaleDto> localeDto) {
        MenuEntity menuEntity = new MenuEntity();
        menuEntity.setMenuUrl(menuDto.getMenuUrl());
        menuEntity.setIconPath(menuDto.getIconPath());
        menuEntity.setPosition(menuDto.getPosition());
        menuEntity.setStatus(menuDto.getStatus());
        menuEntity.setMenuTranslation(mapToMenuTranslationEntity(menuEntity, menuDto, localeDto));
        if (!CommonUtil.isNullOrEmpty(menuDto.getParentId())) {
            menuEntity.setParentId(menuDto.getParentId());
        } else {
            menuEntity.setParentId("");
        }
        return menuEntity;
    }

    public static MenuEntity compareToEntity(MenuDto menuDto, MenuEntity menuEntity) {
         menuEntity.setMenuUrl(menuDto.getMenuUrl());
        menuEntity.setMenuTranslation(mapToMenuTranslationEntity(menuEntity, menuDto));
        menuEntity.setIconPath(menuDto.getIconPath());
        menuEntity.setPosition(menuDto.getPosition());
        menuEntity.setStatus(menuDto.getStatus());
        if (!CommonUtil.isNullOrEmpty(menuDto.getParentId())) {
            menuEntity.setParentId(menuDto.getParentId());
        } else {
            menuEntity.setParentId("");
        }
        return menuEntity;
    }

    private static List<MenuTranslationEntity> mapToMenuTranslationEntity(MenuEntity menuEntity, MenuDto menuDto) {
        return menuEntity.getMenuTranslation().stream().filter(localeCode -> localeCode.getLocale().
                equalsIgnoreCase(menuDto.getLocale())).peek(localeDto1 -> localeDto1.setTitle(menuDto.getTitle())).
                collect(Collectors.toList());
    }

    // Helper method to find the title for a given locale from menu translations
    private static String findTitleForLocale(List<MenuTranslationEntity> translations, String locale) {
        if (translations != null && !translations.isEmpty()) {
            for (MenuTranslationEntity translation : translations) {
                if (translation.getLocale().equalsIgnoreCase(locale)) {
                    return translation.getTitle();
                }
            }
        }
        return null; // No matching translation found
    }
    public static List<MenuDto> mapToChildMenuWithParent(List<MenuEntity> menuEntities, String locale) {
        List<MenuDto> menusWithoutParentId = new ArrayList<>();
        List<MenuDto> menusWithParentId = new ArrayList<>();
        Map<String, MenuDto> menuDtoMap = new HashMap<>();

        // Initialize lists outside the loop
        for (MenuEntity menuEntity : menuEntities) {
            MenuDto menuDto = new MenuDto();
            menuDto.setMenuId(menuEntity.getMenuId());
            menuDto.setMenuUrl(menuEntity.getMenuUrl());
            menuDto.setIconPath(menuEntity.getIconPath());
            menuDto.setParentId(menuEntity.getParentId());
            menuDto.setPosition(menuEntity.getPosition());
            menuDto.setStatus(menuEntity.getStatus());

            // Find translation for the specified locale and set title accordingly
            String title = findTitleForLocale(menuEntity.getMenuTranslation(), locale);
            menuDto.setTitle(title);
            menuDto.setLocale(locale);
            // Initialize the child list
            menuDto.setChild(new ArrayList<>());

            // Add to appropriate list based on parentId
            if (CommonUtil.isNullOrEmpty(menuDto.getParentId())) {
                menusWithoutParentId.add(menuDto);
            } else {
                menusWithParentId.add(menuDto);
            }
            menuDtoMap.put(menuDto.getMenuId(), menuDto);
        }
        // Merge menusWithParentId into menusWithoutParentId
        for (MenuDto childMenu : menusWithParentId) {
            String parentId = childMenu.getParentId();
            MenuDto parentMenu = menuDtoMap.get(parentId);
            if (parentMenu != null) {
                parentMenu.getChild().add(childMenu);
            }
        }
         // Return all menus
        return menusWithoutParentId;
    }

    public static Sort createSort(MenuDto menuDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(menuDto.getMenuId())) {
            if (menuDto.getMenuId().equals("ASC")) {
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (menuDto.getMenuId().equals("DESC")) {
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(menuDto.getStatus())){
            if (menuDto.getStatus().equals(Status.ACTIVE)) {
                orders.add(Sort.Order.asc("status"));
            }
            if (menuDto.getStatus().equals(Status.INACTIVE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(menuDto.getPosition())){
             if (menuDto.getPosition() == 0) {
                orders.add(Sort.Order.asc("position"));
            } else if (menuDto.getPosition() == 1) {
                orders.add(Sort.Order.desc("position"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(menuDto.getTitle())){
            Utils.addSortOrder(orders, "menuTranslation.title", menuDto.getTitle());
        }
        Utils.addSortOrder(orders, "menuUrl", menuDto.getMenuUrl());
         return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
