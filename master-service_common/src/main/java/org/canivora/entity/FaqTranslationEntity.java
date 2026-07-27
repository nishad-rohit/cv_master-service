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
@Table(name = "tbl_faq_translation")
public class FaqTranslationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "faq_translation_sequence")
    @GenericGenerator(name = "faq_translation_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "FTL"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d") })
    @Column(name = "faq_trans_id")
    private String faqTransId;
    private String question;
    @Column(columnDefinition = "TEXT")
    private String answer;
    private String locale;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "faq_id", referencedColumnName = "faq_id")
    private FaqEntity faq;
}
