package org.canivora.mapper;

import org.springframework.data.domain.Sort;
import org.canivora.dto.TaxRateDto;
import org.canivora.entity.TaxRateEntity;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaxRateMapper {
    public static TaxRateEntity mapToTaxRateEntity(TaxRateDto taxRateDto) {
        TaxRateEntity taxRateEntity = new TaxRateEntity();
        taxRateEntity.setCountry(taxRateDto.getCountry());
        taxRateEntity.setIdentifier(taxRateDto.getIdentifier());
        taxRateEntity.setState(taxRateDto.getState());
        taxRateEntity.setIsZip(taxRateDto.getIsZip());
        taxRateEntity.setTaxRate(taxRateDto.getTaxRate());
       if (taxRateDto.getEnableZipRange()){
            taxRateEntity.setZipFrom(taxRateDto.getZipFrom());
            taxRateEntity.setZipTo(taxRateDto.getZipTo());
        }
        taxRateEntity.setZipCode(taxRateDto.getZipCode());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        taxRateEntity.setCreatedAt(createdAt);
        taxRateEntity.setUpdatedAt(createdAt);
       // taxRateEntity.setTaxCategories(new HashSet<>(taxCategoriesEntity));
        return taxRateEntity;

    }

    public static TaxRateDto mapToTaxRateDto(TaxRateEntity taxRateEntity) {
        TaxRateDto rateDto = new TaxRateDto();
        rateDto.setTaxRateId(taxRateEntity.getTaxRateId());
        rateDto.setCountry(taxRateEntity.getCountry());
        rateDto.setIdentifier(taxRateEntity.getIdentifier());
       if (!CommonUtil.isNullOrEmpty(taxRateEntity.getZipFrom())) {
            rateDto.setZipFrom(taxRateEntity.getZipFrom());
        }
       if (!CommonUtil.isNullOrEmpty(taxRateEntity.getZipTo())) {
            rateDto.setZipTo(taxRateEntity.getZipTo());
        }
       if (!CommonUtil.isNullOrEmpty(taxRateEntity.getZipCode())) {
            rateDto.setZipCode(taxRateEntity.getZipCode());
        }
        rateDto.setState(taxRateEntity.getState());
        rateDto.setIsZip(taxRateEntity.getIsZip());
        rateDto.setTaxRate(taxRateEntity.getTaxRate());
        return rateDto;
    }
    public static TaxRateEntity mapToUpdateTaxRate(TaxRateEntity taxRateEntity, TaxRateDto taxRateDto) {
       if (!CommonUtil.isNullOrEmpty(taxRateDto.getCountry())) {
            taxRateEntity.setCountry(taxRateDto.getCountry());
        }
       if (!CommonUtil.isNullOrEmpty(taxRateDto.getState())) {
            taxRateEntity.setState(taxRateDto.getState());
        }
       if (!CommonUtil.isNullOrEmpty(taxRateDto.getZipCode())) {
            taxRateEntity.setZipCode(taxRateDto.getZipCode());
        }
       if (!CommonUtil.isNullOrEmpty(taxRateDto.getTaxRate())) {
            taxRateEntity.setTaxRate(taxRateDto.getTaxRate());
        }
        taxRateEntity.setZipFrom(taxRateDto.getZipFrom());
        taxRateEntity.setZipTo(taxRateDto.getZipTo());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        taxRateEntity.setUpdatedAt(createdAt);
        return taxRateEntity;
    }
    public static Sort createSort(TaxRateDto taxRateDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(taxRateDto.getTaxRateId())){
            if (taxRateDto.getTaxRateId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (taxRateDto.getTaxRateId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        Utils.addSortOrder(orders, "identifier", taxRateDto.getIdentifier());

         if (taxRateDto.getTaxRate() != null) {
            int rateCompare = taxRateDto.getTaxRate().compareTo(BigDecimal.ZERO);
            if (rateCompare == 0) {
                orders.add(Sort.Order.asc("taxRate"));
            } else if (rateCompare == 1) {
                orders.add(Sort.Order.desc("taxRate"));
            }
        }
        Utils.addSortOrder(orders, "isZip", taxRateDto.getIsZip());
        Utils.addSortOrder(orders, "enableZipRange", taxRateDto.getEnableZipRange());
        Utils.addSortOrder(orders, "zipCode", taxRateDto.getZipCode());
        Utils.addSortOrder(orders, "zipFrom", taxRateDto.getZipFrom());
        Utils.addSortOrder(orders, "zipTo", taxRateDto.getZipTo());
        Utils.addSortOrder(orders, "state", taxRateDto.getState());
        Utils.addSortOrder(orders, "country", taxRateDto.getCountry());

        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }


}
