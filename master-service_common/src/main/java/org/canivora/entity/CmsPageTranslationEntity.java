package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.time.ZoneId;

import javax.persistence.*;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_cms_page_translations")
public class CmsPageTranslationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cms_pages_translation_sequence")
    @GenericGenerator(name = "cms_pages_translation_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CPT"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cms_trans_id")
    private String cmsTranslationId;
    @Column(name = "channel_id")
    private String channelId;
    @Column(name = "page_title")
    private String pageTitle;
    @Column(name = "url_key")
    private String urlKey;
    @Column(name = "html_content", columnDefinition="TEXT")
    private String  htmlContent;
    @Column(name = "meta_title")
    private String metaTitle;
    @Column(name = "meta_description")
    private String metaDescription;
    @Column(name = "meta_keywords")
    private String metaKeywords;
    private String locale;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cms_id", referencedColumnName = "cms_id")
    private CmsPagesEntity cmsPages;
    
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
