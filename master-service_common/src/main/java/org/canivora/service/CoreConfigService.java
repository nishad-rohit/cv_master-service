package org.canivora.service;

import org.canivora.dto.CoreConfigDto;
import org.canivora.dto.RequestWrapperDTO;

import javax.validation.Valid;
import java.util.List;

public interface CoreConfigService {
    RequestWrapperDTO<String, List<CoreConfigDto>> addCoreConfig(List<CoreConfigDto> coreConfigDto);
    RequestWrapperDTO<Object, List<CoreConfigDto>> getAllCoreConfig(String locale);
    RequestWrapperDTO<Object, CoreConfigDto> getCoreConfigById(@Valid String coreConfigId);
    RequestWrapperDTO<String, String> updateCoreConfig(List<CoreConfigDto> coreConfigDto);
    RequestWrapperDTO<String, Object> deleteCoreConfigById(@Valid String coreConfigId);
    RequestWrapperDTO<Object, List<CoreConfigDto>> getCoreConfigByCode(String coreConfigId, String locale);
    RequestWrapperDTO<Object, List<CoreConfigDto>> getAllActiveCoreConfig(String locale);
	RequestWrapperDTO<Object, List<CoreConfigDto>> getAllCoreConfigWithShippingMethods(String locale);

}
