package org.canivora.service;

import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import java.util.List;
@Validated
public interface LocaleService {
    RequestWrapperDTO<LocaleDto, LocaleDto> addLocale(String localeDto, MultipartFile localeImage);
    RequestWrapperDTO<Object, List<LocaleDto>> getAllLocale();
    RequestWrapperDTO<Object, LocaleDto> getLocaleById(@Valid String localeId);
    RequestWrapperDTO<LocaleDto, LocaleDto> updateLocale(LocaleDto localeDto);
    RequestWrapperDTO<String, Object> deleteLocaleById(@Valid String localeId);
    RequestWrapperDTO<Object, List<LocaleDto>> getAllLocalePagination(Integer page, Integer size);
    RequestWrapperDTO<Object, List<LocaleDto>> getLocaleList();
    RequestWrapperDTO<String, Object> uploadLocaleImage(String localeId, MultipartFile localeImage);
    RequestWrapperDTO<String, List<LocaleDto>> searchLocale(String localeQuery, LocaleDto localeDto, Integer page, Integer size);
    RequestWrapperDTO<String, Object> deleteLocaleLogo(String localeId);
    RequestWrapperDTO<LocaleDto, List<LocaleDto>> sortLocale(LocaleDto localeDto);
}
