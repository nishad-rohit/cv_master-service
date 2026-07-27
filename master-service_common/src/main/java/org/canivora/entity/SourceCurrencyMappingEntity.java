package org.canivora.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_source_currency_mapping")
public class SourceCurrencyMappingEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "source_currency_mapping_sequence")
        @GenericGenerator(name = "source_currency_mapping_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
                @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
                @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "SCM"),
                @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
        @Column(name = "currency_source_id")
        private String currencySourceId;

        private String sourceCurrency;

        @Column(updatable = false)
        @CreatedDate
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @LastModifiedDate
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;

        @OneToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "currency_id", referencedColumnName = "currency_id")
        private CurrencyEntity currency;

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
