package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.canivora.enums.Status;
import org.canivora.enums.ThemeFooterType;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_theme")
public class ThemeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "theme_sequence")
    @GenericGenerator(name = "theme_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "TEM"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "theme_id")
    private String themeId;
    @Column(name = "channel_id")
    private String channelId;
    
    private String name;
    private int sortOrder;
    @Enumerated(EnumType.STRING)
    private ThemeFooterType type;

    @Enumerated(EnumType.STRING)
    private Status status=Status.ACTIVE;

    @OneToMany(mappedBy = "theme", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ThemeFooterEntity> themeFooter;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    private String title;
    private String subTitle;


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

        if (null == this.status) {
            this.status = Status.ACTIVE;
        }
    }
}