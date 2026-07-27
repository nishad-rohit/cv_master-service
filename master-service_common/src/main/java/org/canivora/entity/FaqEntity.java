package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_faq")
public class FaqEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "faq_sequence")
    @GenericGenerator(name = "faq_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "FAQ"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "faq_id")
    private String faqId;
    private Boolean active;
    private Integer position;
    @OneToMany(mappedBy = "faq", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FaqTranslationEntity> faqTranslation;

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
