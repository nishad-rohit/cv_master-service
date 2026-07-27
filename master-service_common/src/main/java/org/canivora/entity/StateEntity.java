package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_states", uniqueConstraints=@UniqueConstraint(columnNames={"name", "code"}))
public class StateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "state_sequence")
    @GenericGenerator(name = "state_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "STE"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "state_id")
    private String stateId;
    @Column(name = "name")
    private String name;
    @Column(name = "code")
    private String code;
    @Column(name = "status", columnDefinition = "boolean default true")
    private Boolean status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private CountryEntity country;

    @OneToMany(mappedBy = "states", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<CityEntity> cities;
}
