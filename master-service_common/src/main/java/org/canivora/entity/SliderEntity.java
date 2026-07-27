package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_sliders")
public class SliderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "slider_sequence")
    @GenericGenerator(name = "slider_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "SLD"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d") })
    @Column(name = "slider_id")
    private String sliderId;
    private String title;
     @Column(name = "content", columnDefinition = "text")
     private String content;
    @Column(name = "banner_path")
    private String bannerImagePath;
    @Column(name = "expire_date")
    private LocalDateTime expireDate;
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    @Column(name = "channel_id")
    private String channelId;
    private String locale;
    private Integer sortOrder;
    private String shortTitle;
    private String backgroundColor;
    private String url;
    private Boolean isWeb;

    @PrePersist
    void before() {
        if (null == this.createdDate) {
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            this.createdDate = LocalDateTime.now(gulfZone);
        }
        if (null == this.updatedDate) {
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            this.updatedDate = LocalDateTime.now(gulfZone);
        }
    }
}
