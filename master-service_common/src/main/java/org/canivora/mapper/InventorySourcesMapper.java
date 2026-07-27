package org.canivora.mapper;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.canivora.builder.InventorySourcesBuilder;
import org.canivora.dto.InventorySourcesDto;
import org.canivora.entity.InventorySourcesEntity;
import org.canivora.enums.Status;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class InventorySourcesMapper {
     public InventorySourcesMapper(){

     }
    public static InventorySourcesEntity mapToInventorySourcesEntity(InventorySourcesDto inventorySourcesDto) {
        InventorySourcesEntity inventorySourcesEntity=new InventorySourcesEntity();
        inventorySourcesEntity.setName(inventorySourcesDto.getName());
        inventorySourcesEntity.setContactName(inventorySourcesDto.getContactName());
        inventorySourcesEntity.setContactEmail(inventorySourcesDto.getContactEmail());
        inventorySourcesEntity.setContactNumber(inventorySourcesDto.getContactNumber());
        inventorySourcesEntity.setContactFax(inventorySourcesDto.getContactFax());
        inventorySourcesEntity.setCountry(inventorySourcesDto.getCountry());
        inventorySourcesEntity.setStreet(inventorySourcesDto.getStreet());
        inventorySourcesEntity.setState(inventorySourcesDto.getState());
        inventorySourcesEntity.setCity(inventorySourcesDto.getCity());
        inventorySourcesEntity.setDescription(inventorySourcesDto.getDescription());
        inventorySourcesEntity.setPostcode(inventorySourcesDto.getPostcode());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        inventorySourcesEntity.setCreatedAt(createdAt);
       inventorySourcesEntity.setUpdatedAt(createdAt);
         inventorySourcesEntity.setPriority(inventorySourcesDto.getPriority());
       inventorySourcesEntity.setLatitude(inventorySourcesDto.getLatitude());
        inventorySourcesEntity.setLongitude(inventorySourcesDto.getLongitude());
        if (!CommonUtil.isNullOrEmpty(inventorySourcesDto.getStatus())){
            inventorySourcesEntity.setStatus(inventorySourcesDto.getStatus());
        }
        return inventorySourcesEntity;
    }

    public static InventorySourcesDto mapToInventorySourcesDto(InventorySourcesEntity inventorySourcesEntity) {
        InventorySourcesDto inventorySourcesDto=new InventorySourcesDto();
        inventorySourcesDto.setInventoryId(inventorySourcesEntity.getInventoryId());
        inventorySourcesDto.setName(inventorySourcesEntity.getName());
        inventorySourcesDto.setContactName(inventorySourcesEntity.getContactName());
        inventorySourcesDto.setContactEmail(inventorySourcesEntity.getContactEmail());
        inventorySourcesDto.setContactNumber(inventorySourcesEntity.getContactNumber());
        inventorySourcesDto.setContactFax(inventorySourcesEntity.getContactFax());
        inventorySourcesDto.setCountry(inventorySourcesEntity.getCountry());
        inventorySourcesDto.setStreet(inventorySourcesEntity.getStreet());
        inventorySourcesDto.setState(inventorySourcesEntity.getState());
        inventorySourcesDto.setCity(inventorySourcesEntity.getCity());
        inventorySourcesDto.setDescription(inventorySourcesEntity.getDescription());
        inventorySourcesDto.setPostcode(inventorySourcesEntity.getPostcode());
        inventorySourcesDto.setStatus(inventorySourcesEntity.getStatus());
        inventorySourcesDto.setPriority(inventorySourcesEntity.getPriority());
        inventorySourcesDto.setLatitude(inventorySourcesEntity.getLatitude());
        inventorySourcesDto.setLongitude(inventorySourcesEntity.getLongitude());
    //    inventorySourcesDto.setLatitude(BigDecimal.ZERO);
      //  inventorySourcesDto.setLongitude(BigDecimal.ZERO);
        return inventorySourcesDto;
    }

    public static InventorySourcesBuilder mapToInventorySourcesBuilder(InventorySourcesEntity inventorySourcesEntity) {
        return InventorySourcesBuilder.builder()
                .inventoryId(inventorySourcesEntity.getInventoryId())
                .name(inventorySourcesEntity.getName())
                .contactName(inventorySourcesEntity.getContactName())
                .description(inventorySourcesEntity.getDescription())
                .contactEmail(inventorySourcesEntity.getContactEmail())
                .contactNumber(inventorySourcesEntity.getContactNumber())
                .contactFax(inventorySourcesEntity.getContactFax())
                .country(inventorySourcesEntity.getCountry())
                .state(inventorySourcesEntity.getState())
                .city(inventorySourcesEntity.getCity())
                .street(inventorySourcesEntity.getStreet())
                .postcode(inventorySourcesEntity.getPostcode())
                .priority(inventorySourcesEntity.getPriority())
                .status(inventorySourcesEntity.getStatus())
                .latitude(inventorySourcesEntity.getLatitude())
                .longitude(inventorySourcesEntity.getLongitude())
                .build();
     }

    public static InventorySourcesEntity compareToUpdateInventory(InventorySourcesDto inventorySourcesDto,
                                                                  InventorySourcesEntity inventorySourcesEntity) {
        inventorySourcesEntity.setName(inventorySourcesDto.getName());
        inventorySourcesEntity.setContactName(inventorySourcesDto.getContactName());
        inventorySourcesEntity.setContactEmail(inventorySourcesDto.getContactEmail());
        inventorySourcesEntity.setContactNumber(inventorySourcesDto.getContactNumber());
        inventorySourcesEntity.setContactFax(inventorySourcesDto.getContactFax());
        inventorySourcesEntity.setCountry(inventorySourcesDto.getCountry());
        inventorySourcesEntity.setStreet(inventorySourcesDto.getStreet());
        inventorySourcesEntity.setState(inventorySourcesDto.getState());
        inventorySourcesEntity.setCity(inventorySourcesDto.getCity());
        inventorySourcesEntity.setDescription(inventorySourcesDto.getDescription());
        inventorySourcesEntity.setPostcode(inventorySourcesDto.getPostcode());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
         inventorySourcesEntity.setUpdatedAt(createdAt);
         if (!CommonUtil.isNullOrEmpty(inventorySourcesDto.getStatus())){
             inventorySourcesEntity.setStatus(inventorySourcesDto.getStatus());
         }
        inventorySourcesEntity.setPriority(inventorySourcesDto.getPriority());
        inventorySourcesEntity.setLatitude(inventorySourcesDto.getLatitude());
        inventorySourcesEntity.setLongitude(inventorySourcesDto.getLongitude());
        return inventorySourcesEntity;
    }

    public static Sort createSort(InventorySourcesDto inventorySources) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(inventorySources.getInventoryId())){
            if (inventorySources.getInventoryId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (inventorySources.getInventoryId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        Utils.addSortOrder(orders, "name", inventorySources.getName());
        Utils.addSortOrder(orders, "contactName", inventorySources.getContactName());
        Utils.addSortOrder(orders, "description", inventorySources.getDescription());
        Utils.addSortOrder(orders, "contactEmail", inventorySources.getContactEmail());
        Utils.addSortOrder(orders, "contactNumber", inventorySources.getContactNumber());
        Utils.addSortOrder(orders, "contactFax", inventorySources.getContactFax());
        Utils.addSortOrder(orders, "country", inventorySources.getCountry());
        Utils.addSortOrder(orders, "state", inventorySources.getState());
        Utils.addSortOrder(orders, "city", inventorySources.getCity());
        Utils.addSortOrder(orders, "street", inventorySources.getStreet());
        Utils.addSortOrder(orders, "postcode", inventorySources.getPostcode());
         if (!CommonUtil.isNullOrEmpty(inventorySources.getStatus())){
            if (inventorySources.getStatus().equals(Status.ACTIVE)) {
                orders.add(Sort.Order.asc("status"));
            }
            if (inventorySources.getStatus().equals(Status.INACTIVE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        if (inventorySources.getLatitude() != null) {
            int rateCompare = inventorySources.getLatitude().compareTo(BigDecimal.ZERO);
            if (rateCompare == 0) {
                orders.add(Sort.Order.asc("latitude"));
            } else if (rateCompare == 1) {
                orders.add(Sort.Order.desc("latitude"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(inventorySources.getPriority())) {
            int priorityInt = Integer.parseInt(inventorySources.getPriority());

            if (priorityInt == 0) {
                orders.add(Sort.Order.asc("priority"));
            } else if (priorityInt == 1) {
                orders.add(Sort.Order.desc("priority"));
            }
        }
        if (inventorySources.getLongitude() != null) {
            int rateCompare = inventorySources.getLongitude().compareTo(BigDecimal.ZERO);
            if (rateCompare == 0) {
                orders.add(Sort.Order.asc("longitude"));
            } else if (rateCompare == 1) {
                orders.add(Sort.Order.desc("longitude"));
            }
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
