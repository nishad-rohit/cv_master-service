package org.canivora.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_currencies")
public class CurrencyEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "currency_sequence")
  @GenericGenerator(name = "currency_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CUR"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
  @Column(name = "currency_id")
  private String currencyId;

  @Column(name = "name")
  private String name;

    @Column(name = "code")
    private String code;

  @Column(name = "decimal")
  private Integer decimal;
  @Column(name = "status", columnDefinition = "boolean default true")
  private Boolean status;

  @Column(name = "symbol")
  private String symbol;

  @Column(name = "created_at")
  private Date createdAt;

  @Column(name = "updated_at")
  private Date updatedAt;

  @ManyToMany(mappedBy = "currency", fetch = FetchType.LAZY)
  private Set<ChannelEntity> channel = new HashSet<>();

  @OneToMany(mappedBy = "currency", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<CountryEntity> countries;


  @PrePersist
  void preInsert() {
      if (null == this.status) {
          this.status = Boolean.TRUE;
      }

    if (null == this.createdAt) {
      this.createdAt = new Date();
    }
  }
}
