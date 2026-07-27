package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_theme_footer_value")
public class ThemeKeyValueEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "theme_footer_value_sequence")
    @GenericGenerator(name = "theme_footer_value_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "TFV"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "footer_value_id")
    private String footerValueId;

    private String key;

    private String value;

    @ManyToOne
    @JoinColumn(name = "footer_id", referencedColumnName = "footer_id")
    private ThemeFooterEntity themeFooter;
}
