package org.canivora.utils;

import org.apache.commons.lang3.ObjectUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.StatusResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class Utils {
    public static PageRequest getPageRequest(@Nullable Integer page, @Nullable Integer size,
                                             String sortBy) {
        return PageRequest.of(ObjectUtils.isEmpty(page) ? MasterConstants.DEFAULT_PAGE : page
                , ObjectUtils.isEmpty(size) ? MasterConstants.DEFAULT_PAGE_SIZE : size,
                Sort.by(Sort.Direction.DESC, sortBy));
    }
    public static List<StatusResponse> getStatus(HttpStatus httpStatus, String message) {
        StatusResponse status = new StatusResponse();
        status.setCode(String.valueOf(httpStatus.value()));
        status.setMessage(message);
         return Collections.singletonList(status);
    }

    public static void addSortOrder(List<Sort.Order> orders, String fieldName, Object fieldValue) {
        if (fieldValue instanceof String) {
            String sortOrder = (String) fieldValue;
            if ("ASC".equalsIgnoreCase(sortOrder) || "DESC".equalsIgnoreCase(sortOrder)) {
                orders.add(new Sort.Order(Sort.Direction.fromString(sortOrder), fieldName));
            }
        }
    }
	public static PageRequest getPageRequest(@Nullable int page, @Nullable int size, Sort sort) {
		return PageRequest.of(page, size, sort);
	}
}
