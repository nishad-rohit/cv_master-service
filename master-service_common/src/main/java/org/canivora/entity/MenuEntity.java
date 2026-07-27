package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;
import org.hibernate.annotations.GenericGenerator;
import org.canivora.utils.CustomSequenceGenerator;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_menu")
public class MenuEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "menu_sequence")
    @GenericGenerator(name = "menu_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "MNU"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d") })
    @Column(name = "menu_id")
    private String menuId;
    private Integer position;
    private String menuUrl;
    private String iconPath;
     private String parentId;
    @Enumerated(EnumType.STRING)
    private Status status;
    @OneToMany(mappedBy = "menu", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<MenuTranslationEntity> menuTranslation;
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