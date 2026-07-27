package org.canivora.service;

import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.ThemeDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ThemeService {
    RequestWrapperDTO<ThemeDto, ThemeDto> addTheme(ThemeDto themeDto);
    RequestWrapperDTO<String, ThemeDto> getThemeById(String code, String locale, String userId);
    RequestWrapperDTO<ThemeDto, ThemeDto> updateTheme(ThemeDto themeDto);
    RequestWrapperDTO<Object, List<ThemeDto>> getAllTheme(String locale, int page, int size);
    RequestWrapperDTO<String, Object> deleteThemeById(String themeId);
    RequestWrapperDTO<ThemeDto, List<ThemeDto>> sortTheme(ThemeDto themeDto);
	RequestWrapperDTO<ThemeDto, List<ThemeDto>> searchTheme(ThemeDto themeDto, String themeQuery);
	RequestWrapperDTO<String, Object> deleteThemeByIdAndKey(String themeId, String key, String locale,
			String footerId, String type);
	RequestWrapperDTO<String, String> uploadSliderImage(MultipartFile sliderImage);
}