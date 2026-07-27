package org.canivora.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.canivora.enums.Status;

import java.math.BigDecimal;

@Getter
@Builder
@ToString
public class InventorySourcesBuilder {
    private String inventoryId;
    private String name;
    private String description;
    private String contactName;
    private String contactEmail;
    private String contactNumber;
    private String contactFax;
    private String country;
    private String state;
    private String city;
    private String street;
    private String postcode;
    private Status status;
    private String priority;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
