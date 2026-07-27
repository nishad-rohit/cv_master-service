package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.FaqDto;
import org.canivora.entity.FaqEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.FaqMapper;
import org.canivora.repository.FaqRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.service.ChannelService;
import org.canivora.service.FaqService;
import org.canivora.utils.Utils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FaqServiceImpl implements FaqService {
    private final FaqRepository faqRepository;
    private final LocaleRepository localeRepository;
    private final ChannelService channelService;

    @Override
    public RequestWrapperDTO<FaqDto, FaqDto> addFaq(FaqDto faqDto) {
        try {
            List<LocaleEntity> localeDto =  localeRepository.findByIsDeleted(Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(localeDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            FaqEntity faqEntity=faqRepository.save(FaqMapper.mapToEntity(faqDto, localeDto));
            if (CommonUtil.isNullOrEmpty(faqEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.FAQ.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            ChannelDto channelDto=channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            if (CommonUtil.isNullOrEmpty(channelDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            String locale=channelDto.getDefaultLocale();
            return CommonRequestWrapperUtil.buildRequestWrapper(faqDto, Domain.FAQ.getDescription(), FaqMapper.mapToDto(faqEntity, locale),
                    Domain.FAQ.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_FAQ_SUCCESS_MSG));

      } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_INVALID_REQ.getDescription());
        } catch (Exception ex) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
          }

    }

    @Override
    public RequestWrapperDTO<Object, List<FaqDto>> getAllFaq(int page, int size, String locale) {
        try {
            Page<FaqEntity> faqEntities = faqRepository.findByActive(Boolean.TRUE, Utils.getPageRequest(page, size, MasterConstants.FAQ_ID));
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(faqEntities);
            if (CommonUtil.isNullOrEmpty(locale)){
                ChannelDto channelDto=channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
                if (CommonUtil.isNullOrEmpty(channelDto)){
                    throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                }
                locale= channelDto.getDefaultLocale();
            }
            String finalLocale = locale;
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.FAQ.getDescription(),
                    faqEntities.stream()
                            .map(mapToLocale -> FaqMapper.mapToDto(mapToLocale, finalLocale))
                            .sorted((o1, o2) -> o2.getPosition().compareTo(o1.getPosition()))
                            .collect(Collectors.toList()),
                    Domain.FAQ.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, FaqDto> getFaqById(String faqId, String locale) {
        try {
           FaqEntity faqEntities = faqRepository.findById(faqId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
             if (CommonUtil.isNullOrEmpty(locale)){
                ChannelDto channelDto=channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
                if (CommonUtil.isNullOrEmpty(channelDto)){
                    throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                }
                locale= channelDto.getDefaultLocale();
            }
            String finalLocale = locale;
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.FAQ.getDescription(),
                    FaqMapper.mapToDto(faqEntities, finalLocale), Domain.FAQ.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
            }catch (Exception e)
            {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
    }

    @Override
    public RequestWrapperDTO<FaqDto, FaqDto> updateFaq(FaqDto faqDto) {
        try {
            FaqEntity faqEntities = faqRepository.findById(faqDto.getFaqId()).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            FaqEntity saveFaqEntities=faqRepository.save(FaqMapper.compareToEntity(faqEntities, faqDto));
            if (CommonUtil.isNullOrEmpty(saveFaqEntities)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.FAQ.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(faqDto, Domain.FAQ.getDescription(), FaqMapper.mapToDto(saveFaqEntities,
                    faqDto.getLocale()), Domain.FAQ.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_FAQ_SUCCESS_MSG));

        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_INVALID_REQ.getDescription());
        }catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
        }
     }

    @Override
    public RequestWrapperDTO<String, Object> deleteUFaqById(String faqId) {
        try {
            FaqEntity faqEntities = faqRepository.findById(faqId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            faqRepository.deleteById(faqId);
            return CommonRequestWrapperUtil.buildRequestWrapper(faqId, Domain.FAQ.getDescription(), null, Domain.FAQ.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.DELETED_FAQ_SUCCESS_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<FaqDto>> searchFaq(String faqQuery, FaqDto faqDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(faqQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<FaqEntity> faqEntities = faqRepository.searchFaq(faqQuery, 
            		PageRequest.of(page, size, FaqMapper.createSort(faqDto)));
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(faqEntities);
            ChannelDto channelDto = channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            if (CommonUtil.isNullOrEmpty(channelDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            String locale = channelDto.getDefaultLocale();
            return CommonRequestWrapperUtil.buildRequestWrapper(faqQuery, Domain.SLIDER.getDescription(), faqEntities.stream().map(mapToLocale ->
                    FaqMapper.mapToDto(mapToLocale, locale))
            		.sorted(faqDto.getQuestion() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : faqDto.getQuestion().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(FaqDto::getQuestion)
                        : Comparator.comparing(FaqDto::getQuestion).reversed())
            		.sorted(faqDto.getFaqId() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : faqDto.getFaqId().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(FaqDto::getFaqId)
                        : Comparator.comparing(FaqDto::getFaqId).reversed())
            		.collect(Collectors.toList()), Domain.SLIDER.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (CustomGlobalException e)
        {
        	e.printStackTrace();
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<FaqDto>> sortFaq(FaqDto faqDto, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<FaqEntity> faqEntities = faqRepository.findByFaqTranslationLocale(faqDto.getLocale(),
                    PageRequest.of(page, size, FaqMapper.createSort(faqDto)));
            if (faqEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FaqDto> faqDtos = faqEntities.stream()
                    .map(faqEntity -> FaqMapper.mapToDto(faqEntity, faqDto.getLocale()))
                    .sorted(faqDto.getQuestion() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : faqDto.getQuestion().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(FaqDto::getQuestion)
                        : Comparator.comparing(FaqDto::getQuestion).reversed())
            		.sorted(faqDto.getFaqId() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : faqDto.getFaqId().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(FaqDto::getFaqId)
                        : Comparator.comparing(FaqDto::getFaqId).reversed())
                     .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(faqDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(faqEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FAQ.getDescription(),
                    faqDtos, Domain.FAQ.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

}