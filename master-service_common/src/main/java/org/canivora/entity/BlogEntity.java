package org.canivora.entity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_blogs")
public class BlogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "blog_sequence")
    @GenericGenerator(name = "blog_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "BLG"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "blog_id")
    private String blogId;
    private String thumbnailImage;
    private String bannerImage;
    private Boolean status;
    private boolean isFeatured;
    private boolean isDeleted=Boolean.FALSE;
    private String slug;
    @OneToMany(mappedBy = "blog", cascade = CascadeType.ALL)
    private List<BlogTranslationEntity> blogTranslation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blog_category_id", referencedColumnName = "blog_category_id")
    private BlogCategoryEntity blogCategory;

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
