package org.canivora.service;

import org.canivora.builder.InventorySourcesBuilder;
import org.canivora.dto.InventorySourcesDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

public interface InventorySourcesService {
    RequestWrapperDTO<InventorySourcesDto, InventorySourcesDto> addInventorySources(InventorySourcesDto inventorySources);
    RequestWrapperDTO<String, InventorySourcesBuilder> getInventorySourcesById(String code);
    RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySourcesInPagination(Integer page, Integer size);
    RequestWrapperDTO<InventorySourcesDto, InventorySourcesBuilder> updateInventorySources(InventorySourcesDto city);
    RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySources();
    RequestWrapperDTO<String, Object> deleteInventorySources(String inventorySourcesId);
    RequestWrapperDTO<String, List<InventorySourcesDto>> searchInventorySources(String inventorySourcesQuery, 
    		InventorySourcesDto inventorySources, Integer page, Integer size);
    RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySourcesList(Integer page, Integer size);
    RequestWrapperDTO<InventorySourcesDto, List<InventorySourcesDto>> sortInventorySource(InventorySourcesDto inventorySources);
}
