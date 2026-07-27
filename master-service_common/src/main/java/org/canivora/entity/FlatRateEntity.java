package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.Status;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_flat_rates")
public class FlatRateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "flat_rates_sequence")
    @GenericGenerator(name = "flat_rates_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CFR"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "flat_id")
    private String flatId;
    private BigDecimal rate;
    @Enumerated(EnumType.STRING)
    private FlatRateType flatType;
    private String title;
    private String description;
    private String locale;
    private String channel;
    private Status status;
    @ElementCollection
    @CollectionTable(name = "tbl_cities_flat", joinColumns = @JoinColumn(name = "flat_id"))
    @Column(name = "city")
    private List<String> city = new ArrayList<>();
    private String stateEntity;
    
    private String country;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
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
