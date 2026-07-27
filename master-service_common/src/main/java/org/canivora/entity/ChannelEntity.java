package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_channels")
public class ChannelEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "channel_sequence")
    @GenericGenerator(name = "channel_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CHN"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "channel_id")
    private String channelId;
    private String code;
    private String timezone;
    private String theme;
    private String hostname;
    private String description;
    private String logo;
    private String favicon;
    @Column(name = "is_maintenance_on")
    private Boolean isMaintenanceOn;
    @Column(name = "allowed_ips")
    private String allowedIps;
    @Column(name = "default_locale_id")
    private String defaultLocaleId;
    @Column(name = "base_currency_id")
    private String baseCurrencyId;
    @Column(name = "root_category_id")
    private String rootCategoryId;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String mobileHomePageContent;

    @OneToMany(mappedBy = "channel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChannelTranslationsEntity> channelTranslations;

    @ManyToMany (fetch = FetchType.LAZY)
    @JoinTable(name = "tbl_channel_locale", joinColumns = @JoinColumn(name = "channel_id"),
            inverseJoinColumns = @JoinColumn(name = "locale_id"))
    private Set<LocaleEntity> locale = new HashSet<>();

    @ManyToMany (fetch = FetchType.LAZY)
    @JoinTable(name = "tbl_channel_inventory_sources", joinColumns = @JoinColumn(name = "channel_id"),
            inverseJoinColumns = @JoinColumn(name = "inventory_id"))
    private Set<InventorySourcesEntity> inventorySources = new HashSet<>();

    @ManyToMany (fetch = FetchType.LAZY)
    @JoinTable(name = "tbl_channel_currencies", joinColumns = @JoinColumn(name = "channel_id"),
            inverseJoinColumns = @JoinColumn(name = "currency_id"))
    private Set<CurrencyEntity> currency = new HashSet<>();

 /*   @OneToMany(mappedBy = "channel", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ChannelMobileHomePageContentEntity> channelMobileHomePageContent;*/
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