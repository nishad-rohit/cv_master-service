package org.canivora.service;

import org.canivora.dto.AdminConfigDesignDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

public interface AdminConfigurationDesignService {

    RequestWrapperDTO<String, Object> uploadAdminConfigAndLogo(String adminConfigId, MultipartFile banner
    		, MultipartFile logo, MultipartFile loginLogo);
    RequestWrapperDTO<String, Object> deleteAdminConfigId(@Valid String adminConfigId);
    RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto> saveAdminConfig();
    RequestWrapperDTO<String, List<AdminConfigDesignDto>> findAdminConfig();
    RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto> saveAdminConfigDetails(AdminConfigDesignDto configDto);
    RequestWrapperDTO<String, Object> deleteAdminConfigImage(String adminDesignId, Boolean isLogo, Boolean isLoginLogo);
}
