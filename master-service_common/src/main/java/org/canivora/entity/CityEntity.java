package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.canivora.utils.CustomSequenceGenerator;

import javax.persistence.*;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_cities", uniqueConstraints=@UniqueConstraint(columnNames={"name", "code"}))
public class CityEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "city_sequence")
  @GenericGenerator(name = "city_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
      @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
      @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CIT"),
      @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
  @Column(name = "city_id")
  private String cityId;
  @Column(name = "name")
  private String name;
  @Column(name = "code")
  private String code;
  @Column(name = "status", columnDefinition = "boolean default true")
  private Boolean status;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "state_id", nullable = false)
  private StateEntity states;

  /*@ManyToMany(mappedBy = "city", fetch = FetchType.LAZY)
  private Set<FlatRateEntity> city = new HashSet<>();*/
  @PrePersist
  void preInsert() {
		if (null == this.status) {
			this.status = Boolean.TRUE;
		}
  }
}
