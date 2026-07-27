package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_tax_categories")
public class TaxCategoriesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tax_categories_sequence")
    @GenericGenerator(name = "tax_categories_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "TCG"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "tax_category_id")
    private String taxCategoryId;
    private String code;
    private String name;
    private String description;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "is_deleted", columnDefinition = "boolean default false")
    private Boolean isDeleted=Boolean.FALSE;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "tax_categories_tax_rates", joinColumns = @JoinColumn(name = "tax_category_id"),
            inverseJoinColumns = @JoinColumn(name = "tax_rate_id"))
    private Set<TaxRateEntity> taxRate = new HashSet<>();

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
