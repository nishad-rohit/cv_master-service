package org.canivora.mapper;

import lombok.NoArgsConstructor;
import org.canivora.dto.CoreConfigDto;
import org.canivora.dto.LocaleDto;
import org.canivora.entity.CoreConfigEntity;
import org.canivora.enums.Status;

import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
public class CoreConfigMapper {

    public static List<CoreConfigEntity> mapToEntity(List<CoreConfigDto> coreConfigDtoList, List<LocaleDto> localeDtos) {
        return coreConfigDtoList.stream()
                .flatMap(coreConfigDto -> localeDtos.stream()
                        .map(localeDto -> {
                            CoreConfigEntity coreConfigEntity = new CoreConfigEntity();
                            coreConfigEntity.setCode(coreConfigDto.getCode());
                            coreConfigEntity.setValue(coreConfigDto.getValue());
                            coreConfigEntity.setPosition(coreConfigDto.getPosition());
                            coreConfigEntity.setChannelCode(coreConfigDto.getChannelCode());
                            coreConfigEntity.setLocaleCode(localeDto.getCode());
                            coreConfigEntity.setStatus(Status.ACTIVE);
                            return coreConfigEntity;
                        }))
                .collect(Collectors.toList());
    }

    public static List<CoreConfigDto> mapToDtoList(List<CoreConfigEntity> coreConfigEntityList) {
        return coreConfigEntityList.stream()
                .map(CoreConfigMapper::mapToDto)
                .collect(Collectors.toList());
    }
    public static CoreConfigDto mapToDto(CoreConfigEntity coreConfigEntity) {
        CoreConfigDto dto=new CoreConfigDto();
        dto.setCoreConfigId(coreConfigEntity.getCoreConfigId());
        dto.setCode(coreConfigEntity.getCode());
        dto.setValue(coreConfigEntity.getValue());
        dto.setChannelCode(coreConfigEntity.getChannelCode());
        dto.setLocaleCode(coreConfigEntity.getLocaleCode());
        dto.setStatus(coreConfigEntity.getStatus());
        dto.setPosition(coreConfigEntity.getPosition());
        return dto;
    }

    public static CoreConfigEntity compareToEntity(CoreConfigDto coreConfigDto, CoreConfigEntity coreConfigEntity) {
         coreConfigEntity.setCode(coreConfigDto.getCode());
        coreConfigEntity.setValue(coreConfigDto.getValue());
        coreConfigEntity.setChannelCode(coreConfigDto.getChannelCode());
        coreConfigEntity.setLocaleCode(coreConfigDto.getLocaleCode());
        coreConfigEntity.setStatus(coreConfigDto.getStatus());
        return coreConfigEntity;
    }
    
    public static CoreConfigDto mapToShippingMethodDto(CoreConfigEntity coreConfigEntity) {
        CoreConfigDto dto=new CoreConfigDto();
        dto.setCoreConfigId(coreConfigEntity.getCoreConfigId());
        dto.setCode(coreConfigEntity.getCode());
        dto.setValue(coreConfigEntity.getValue());
        dto.setChannelCode(coreConfigEntity.getChannelCode());
        dto.setLocaleCode(coreConfigEntity.getLocaleCode());
        dto.setStatus(coreConfigEntity.getStatus());
        dto.setPosition(coreConfigEntity.getPosition());
        dto.setShippingMethod(coreConfigEntity.getValue());
        dto.setTitle(coreConfigEntity.getValue());
        dto.setDescription(coreConfigEntity.getValue());
        return dto;
    }
}
