package org.canivora.utils;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

@Component
public class CommonUtils {
    private CommonUtils() {
    }

    public static <T> Predicate<T> distinctByKey(Function<? super T, Object> keyExtractor) {
        Map<Object, Boolean> map = new HashMap<>();
        return t -> map.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    public static PageRequest getPageRequest(@Nullable Integer page, @Nullable Integer size,
                                             String sortBy) {
        return PageRequest.of(ObjectUtils.isEmpty(page) ? MasterConstants.DEFAULT_PAGE : page
                , ObjectUtils.isEmpty(size) ? MasterConstants.DEFAULT_PAGE_SIZE : size,
                Sort.by(Sort.Direction.ASC, sortBy));
    }


    public static boolean isNullOrEmpty(Map<?, ?> obj) {
        return null == obj || CollectionUtils.isEmpty(obj);
    }

    public static boolean isNullOrEmpty(Collection<?> obj) {
        return null == obj || CollectionUtils.isEmpty(obj);
    }

    public static boolean isNullOrEmpty(String string) {
        return null == string || StringUtils.isEmpty(string);
    }

    public static boolean isNullOrEmpty(Object obj) {
        return null == obj || org.springframework.util.ObjectUtils.isEmpty(obj);
    }


}