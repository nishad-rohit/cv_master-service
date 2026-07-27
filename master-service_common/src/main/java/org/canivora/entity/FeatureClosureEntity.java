package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@SuperBuilder
@Table(name = "tbl_feature_closure")
public class FeatureClosureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "feature_hierarchy_sequence")
    @GenericGenerator(name = "feature_hierarchy_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "FEC"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "closure_id")
    private String closureId;

    @ManyToOne
    @JoinColumn(name = "ancestor_id")
    private FeatureEntity ancestor;

    @ManyToOne
    @JoinColumn(name = "descendant_id")
    private FeatureEntity descendant;

    @Column(name = "depth")
    private int depth;

}
