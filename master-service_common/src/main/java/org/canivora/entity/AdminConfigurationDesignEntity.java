package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_admin_configuration_design")
public class AdminConfigurationDesignEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admin_configuration_design_sequence")
    @GenericGenerator(name = "admin_configuration_design_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "ACD"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "admin_design_id")
    private String adminDesignId;
    private String banner;
    private String logo;
    private String loginLogo;
    @Enumerated(EnumType.STRING)
    private Status status;

    // another config setter at admin end
    private Integer minimumOrder;
    private Integer maxOrder;
    private Integer invoiceNumber;
    private String invoiceRemainder;
    private Boolean allowBackOrder;
    private Boolean taxPriceInclusive;
    private String calculationBasedOn;
    private String productPriceBasedOn;
    private String shippingPriceBasedOn;


}
