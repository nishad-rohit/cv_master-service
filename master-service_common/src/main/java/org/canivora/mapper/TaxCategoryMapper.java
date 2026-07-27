package org.canivora.mapper;

import org.canivora.repository.TaxRateRepository;
import org.springframework.data.domain.Sort;
import org.canivora.dto.TaxCategoryDto;
import org.canivora.dto.TaxRateDto;
import org.canivora.entity.TaxCategoriesEntity;
import org.canivora.entity.TaxRateEntity;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

public class TaxCategoryMapper {
    public static TaxCategoriesEntity mapToTaxCategoryEntity(TaxCategoryDto taxCategoryDto, TaxRateRepository taxRateRepository) {
        TaxCategoriesEntity taxCategoriesEntity=new TaxCategoriesEntity();

        taxCategoriesEntity.setCode(taxCategoryDto.getCode());
        taxCategoriesEntity.setName(taxCategoryDto.getName());
        taxCategoriesEntity.setDescription(taxCategoryDto.getDescription());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        taxCategoriesEntity.setCreatedAt(createdAt);
        taxCategoriesEntity.setUpdatedAt(createdAt);

        if (!CommonUtil.isNullOrEmpty(taxCategoryDto.getTaxName())){
                 Set<TaxRateEntity> taxRate =taxCategoryDto.getTaxName().stream()
                        .map(taxRateRepository::findByIdentifierIgnoreCase)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
            taxCategoriesEntity.setTaxRate(taxRate);
         }
        return taxCategoriesEntity;
    }

    public static TaxCategoryDto mapToTaxCategoryDto(TaxCategoriesEntity savedTaxCategories) {
        TaxCategoryDto categoryDto=new TaxCategoryDto();
        categoryDto.setTaxId(savedTaxCategories.getTaxCategoryId());
        categoryDto.setCode(savedTaxCategories.getCode());
        categoryDto.setName(savedTaxCategories.getName());
        categoryDto.setDescription(savedTaxCategories.getDescription());
        categoryDto.setTaxName(savedTaxCategories.getTaxRate().stream().map(TaxRateEntity::getIdentifier).collect(Collectors.toList()));
        return categoryDto;
    }

    public static TaxCategoriesEntity mapToUpdateTaxCategory(TaxCategoriesEntity taxCategoriesEntity, TaxCategoryDto taxCategoryDto,
                                                             TaxRateRepository taxRateRepository) {
        if (!CommonUtil.isNullOrEmpty(taxCategoryDto.getName())) {
            taxCategoriesEntity.setName(taxCategoryDto.getName());
        }
        if (!CommonUtil.isNullOrEmpty(taxCategoryDto.getCode())) {
            taxCategoriesEntity.setCode(taxCategoryDto.getCode());
        }
        if (!CommonUtil.isNullOrEmpty(taxCategoryDto.getDescription())) {
            taxCategoriesEntity.setDescription(taxCategoryDto.getDescription());
        }
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        taxCategoriesEntity.setUpdatedAt(createdAt);
             if (!CommonUtil.isNullOrEmpty(taxCategoryDto.getTaxName())){
                Set<TaxRateEntity> taxRate =taxCategoryDto.getTaxName().stream()
                        .map(taxRateRepository::findByIdentifierIgnoreCase)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                taxCategoriesEntity.setTaxRate(taxRate);
            }
        return taxCategoriesEntity;
    }

    public static TaxRateDto mapToTaxRate(TaxCategoriesEntity savedTaxCategory) {
        TaxRateDto taxRateDto=new TaxRateDto();
        taxRateDto.setTaxRate(savedTaxCategory.getTaxRate().stream().map(TaxRateEntity::getTaxRate) .reduce(BigDecimal.ZERO, BigDecimal::add));
        return taxRateDto;
    }

    public static Sort createSort(TaxCategoryDto taxRateDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(taxRateDto.getTaxId())){
            if (taxRateDto.getTaxId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (taxRateDto.getTaxId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(taxRateDto.getCode())){
            if (taxRateDto.getCode().equals("ASC")){
                orders.add(Sort.Order.asc("code").ignoreCase());
            }
            if (taxRateDto.getCode().equals("DESC")){
                orders.add(Sort.Order.desc("code").ignoreCase());
            }
        }
         if (!CommonUtil.isNullOrEmpty(taxRateDto.getName())){
            if (taxRateDto.getName().equals("ASC")){
                orders.add(Sort.Order.asc("name").ignoreCase());
            }
            if (taxRateDto.getName().equals("DESC")){
                orders.add(Sort.Order.desc("name").ignoreCase());
            }
        }
        Utils.addSortOrder(orders, "description", taxRateDto.getDescription());
        if (!CommonUtil.isNullOrEmpty(taxRateDto.getTaxName())){
            Utils.addSortOrder(orders, "taxName", String.join(",", taxRateDto.getTaxName()));
        }
         return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
