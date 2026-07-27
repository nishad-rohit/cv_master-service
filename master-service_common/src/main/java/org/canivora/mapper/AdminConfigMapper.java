package org.canivora.mapper;

import org.canivora.dto.AdminConfigDesignDto;
import org.canivora.entity.AdminConfigurationDesignEntity;

public class AdminConfigMapper {

    public static AdminConfigDesignDto mapToDto(AdminConfigurationDesignEntity savedAdminDesign){
        AdminConfigDesignDto adminConfigDesignDto = new AdminConfigDesignDto();
        adminConfigDesignDto.setAdminDesignId(savedAdminDesign.getAdminDesignId());
        adminConfigDesignDto.setMinimumOrder(savedAdminDesign.getMinimumOrder());
        adminConfigDesignDto.setMaxOrder(savedAdminDesign.getMaxOrder());
        adminConfigDesignDto.setInvoiceNumber(savedAdminDesign.getInvoiceNumber());
        adminConfigDesignDto.setInvoiceRemainder(savedAdminDesign.getInvoiceRemainder());
        adminConfigDesignDto.setAllowBackOrder(savedAdminDesign.getAllowBackOrder());
        adminConfigDesignDto.setTaxPriceInclusive(savedAdminDesign.getTaxPriceInclusive());
        adminConfigDesignDto.setCalculationBasedOn(savedAdminDesign.getCalculationBasedOn());
        adminConfigDesignDto.setProductPriceBasedOn(savedAdminDesign.getProductPriceBasedOn());
        adminConfigDesignDto.setShippingPriceBasedOn(savedAdminDesign.getShippingPriceBasedOn());
        return adminConfigDesignDto;
    }

    public static AdminConfigurationDesignEntity mapToEntity(AdminConfigDesignDto savedAdminDesign){
        AdminConfigurationDesignEntity adminConfigDesignDto = new AdminConfigurationDesignEntity();
        adminConfigDesignDto.setMinimumOrder(savedAdminDesign.getMinimumOrder());
        adminConfigDesignDto.setMaxOrder(savedAdminDesign.getMaxOrder());
        adminConfigDesignDto.setInvoiceNumber(savedAdminDesign.getInvoiceNumber());
        adminConfigDesignDto.setInvoiceRemainder(savedAdminDesign.getInvoiceRemainder());
        adminConfigDesignDto.setAllowBackOrder(savedAdminDesign.getAllowBackOrder());
        adminConfigDesignDto.setTaxPriceInclusive(savedAdminDesign.getTaxPriceInclusive());
        adminConfigDesignDto.setCalculationBasedOn(savedAdminDesign.getCalculationBasedOn());
        adminConfigDesignDto.setProductPriceBasedOn(savedAdminDesign.getProductPriceBasedOn());
        adminConfigDesignDto.setShippingPriceBasedOn(savedAdminDesign.getShippingPriceBasedOn());
        return adminConfigDesignDto;
    }

}
