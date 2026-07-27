package org.canivora.entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.persistence.AttributeConverter;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Converter;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_blog_translation", schema = "cv_master_service")
public class BlogTranslationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "blog_translation_sequence")
    @GenericGenerator(name = "blog_translation_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "BGT"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
     private String blogTranslationId;
    private String publishedAt;
    private String author;
    private String metaTitle;
    @Column(columnDefinition = "TEXT")
    private String metaDescription;
    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String shortTitle;
    private String locale;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String shortDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blog_id", referencedColumnName = "blog_id")
    private BlogEntity blog;

    @Column(name = "meta_keywords")
    @Convert(converter = MetaKeywordConverter.class)
    private List<String> metaKeywords = new ArrayList<>();

    @Converter
    public static class MetaKeywordConverter implements AttributeConverter<List<String>, String> {

        @Override
        public String convertToDatabaseColumn(List<String> attribute) {
            return attribute != null ? String.join(",", attribute) : "";
        }

        @Override
        public List<String> convertToEntityAttribute(String dbData) {
            return (dbData == null || dbData.isEmpty())
                    ? new ArrayList<>()
                    : Arrays.stream(dbData.split(","))
                            .map(String::trim)
                            .collect(Collectors.toList());
        }
}
}
