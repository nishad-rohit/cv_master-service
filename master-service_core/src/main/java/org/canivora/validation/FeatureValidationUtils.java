package org.canivora.validation;

import org.apache.commons.collections4.CollectionUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.AccessRightDto;
import org.canivora.enums.FeatureType;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.repository.AccessRightRepository;
import org.canivora.dto.FeatureDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class FeatureValidationUtils {

    @Autowired
    private AccessRightRepository accessRightRepository;
    public void validateFeatureType(List<Integer> pages){
        pages.forEach(page -> {
            if (null == FeatureType.getByKey(page)){
                throw new RecordNotFoundException(MasterConstants.NO_RECORDS_FOUND + " " + MasterConstants.FEATURE_PAGE + page);
            }
        });
    }

    private boolean isAccessRightExists(Set<AccessRightDto> accessRights) {
        return accessRights.stream().allMatch(
                accessRight -> accessRightRepository.findByAccessRightIdAndStatus(
                        accessRight.getAccessRightId(), Boolean.TRUE).isPresent());
    }

    public boolean isValidFeatureAccessRights(FeatureDto feature) {
        if (CollectionUtils.isNotEmpty(feature.getAccessRights()) && !isAccessRightExists(
                feature.getAccessRights())) {
            throw new RecordNotFoundException("Invalid access rights");
        }
        return true;
    }
}
