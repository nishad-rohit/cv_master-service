package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.canivora.enums.Status;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventorySourcesDto {
    private String inventoryId;
    private String name;
    private String contactName;
    private String description;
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
    private int page;
    private int size;
}
