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

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_channel_translation")
public class ChannelTranslationsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "channel_translation_sequence")
    @GenericGenerator(name = "channel_translation_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CHT"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "channel_translation_id")
    private String channelTranslationId;

    @Column(name = "locale")
    private String locale;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "home_page_content")
    private String homePageContent;

    @Column(name = "home_page_content2", length = 10000)
    private String homePageContent2;

    @Column(name = "footer_content")
    private String footerContent;

    @Column(name = "maintenance_mode_text")
    private String maintenanceModeText;

    private String metaTitle;

    private String metaDescription;

    private String metaKeywords;

    @Column(name = "home_seo")
    private String homeSeo;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "channel_id")
    private ChannelEntity channel;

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
