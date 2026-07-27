package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.canivora.utils.CustomSequenceGenerator;
import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_theme_footer")
public class ThemeFooterEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "theme_footer_sequence")
    @GenericGenerator(name = "theme_footer_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "TMF"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "footer_id")
    private String footerId;
    @Column(name = "footer_column")
    private Integer column;
    private String sort;
    private String title;
    private String url;
    private String key;
    private String value;
    @Column(name = "footer_limit")
    private Integer limit;
    
    private String categoryId;

    private String icon;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_id", referencedColumnName = "theme_id")
    private ThemeEntity theme;

    @OneToMany(mappedBy = "themeFooter", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ThemeKeyValueEntity> themeKeyValue;
    
    private String imagePath;
    
    private String locale;
    
    private String themeFooterName;
    
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String content;
}
