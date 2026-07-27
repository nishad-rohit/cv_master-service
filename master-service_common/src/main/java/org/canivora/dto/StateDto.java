package org.canivora.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StateDto {
    private String stateId;
    private String name;
    private String code;
    private List<String> cities;
}
