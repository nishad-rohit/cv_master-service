package org.canivora.service;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SliderDto;

import javax.validation.Valid;
import java.util.List;
@Validated
public interface SliderService {
    RequestWrapperDTO<SliderDto, SliderDto> addSlider(SliderDto sliderId);
    RequestWrapperDTO<String, Object> uploadSliderImage(String sliderId, MultipartFile sliderImage);
    RequestWrapperDTO<Object, List<SliderDto>> getAllSliders(String locale, String type);
    RequestWrapperDTO<Object, List<SliderDto>> sliderPagination(Integer page, Integer size, String locale);
    RequestWrapperDTO<Object, SliderDto> getSliderById(@Valid String sliderId);
    RequestWrapperDTO<SliderDto, SliderDto> updateSlider(SliderDto sliderId);
    RequestWrapperDTO<String, Object> deleteSliderById(@Valid String sliderId);
    RequestWrapperDTO<String, List<SliderDto>> searchSlider(SliderDto sliderDto, String sliderQuery, Integer page, Integer size, String locale);
    RequestWrapperDTO<SliderDto, List<SliderDto>> sortSlider(SliderDto sliderDto, int page, int size, String locales);
}
