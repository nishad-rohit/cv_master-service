package org.canivora.service;

import org.canivora.exception.MasterCheckedBusinessException;
import org.springframework.lang.Nullable;
import org.canivora.builder.AccessRightBuilder;
import org.canivora.dto.AccessRightDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

public interface AccessRightService{
    RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>> addAccessRight(AccessRightDto accessRights)
            throws MasterCheckedBusinessException;
    RequestWrapperDTO<List<AccessRightDto>, List<AccessRightBuilder>> addAccessRightList(List<AccessRightDto> accessRights)
            throws MasterCheckedBusinessException;
    RequestWrapperDTO<String, List<AccessRightBuilder>> getAccessRightById(String accessRightsId) throws MasterCheckedBusinessException;
    RequestWrapperDTO<Object, List<AccessRightBuilder>> getAllAccessRights(@Nullable Integer page, @Nullable Integer size)
            throws MasterCheckedBusinessException;
    RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>> updateAccessRight(AccessRightDto accessRights);
    RequestWrapperDTO<String, Object> deleteAccessRight(String accessRightsId);
}
