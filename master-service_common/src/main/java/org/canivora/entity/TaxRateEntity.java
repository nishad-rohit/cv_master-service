package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_tax_rate")
public class TaxRateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tax_rate_sequence")
    @GenericGenerator(name = "tax_rate_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "TXR"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "tax_rate_id")
    private String taxRateId;

    @Column(name = "identifier")
    private String identifier;

    @Column(name = "is_zip")
    private Boolean isZip;

    @Column(name = "zip_code")
    private String zipCode;

    @Column(name = "zip_from")
    private String zipFrom;

    @Column(name = "zip_to")
    private String zipTo;

    @Column(name = "state")
    private String state;

    @Column(name = "country")
    private String country;

    @Column(name = "tax_rate")
    private BigDecimal taxRate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @ManyToMany(mappedBy = "taxRate")
    private Set<TaxCategoriesEntity> taxCategories = new HashSet<>();

    @PrePersist
    void before() {
        if (null == this.createdAt) {
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            this.createdAt = LocalDateTime.now(gulfZone);
        }
        if (null == this.updatedAt) {
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            this.updatedAt = LocalDateTime.now(gulfZone);
        }
    }
}
