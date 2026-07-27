package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.CoreConfigEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CoreConfigMapper;
import org.canivora.repository.CoreConfigRepository;
import org.canivora.service.ChannelService;
import org.canivora.service.CoreConfigService;
import org.canivora.service.LocaleService;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.CoreConfigDto;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoreConfigServiceImpl implements CoreConfigService {
    private final CoreConfigRepository coreConfigRepository;
    private final ChannelService channelService;
    private final LocaleService localeService;

    @Override
    public RequestWrapperDTO<String, List<CoreConfigDto>> addCoreConfig(List<CoreConfigDto> coreConfigDto) {
        try {
            if (CommonUtil.isNullOrEmpty(coreConfigDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), "core config"),
                        Error.ERROR_CREATE.getCode());
            }
            List<LocaleDto> localeDto =  localeService.getAllLocale().getResponse().get(Domain.LOCALE.getDescription());
            if (CommonUtil.isNullOrEmpty(localeDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<CoreConfigEntity> coreConfigEntity=coreConfigRepository.saveAll(CoreConfigMapper.mapToEntity(coreConfigDto, localeDto));
            if (CommonUtil.isNullOrEmpty(coreConfigEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    CoreConfigMapper.mapToDtoList(coreConfigEntity), Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_CORE_CONFIG_SUCCESS_MSG));
         } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException();
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.NUMERIC_CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CoreConfigDto>> getAllCoreConfig(String locale) {
        try {
            List<CoreConfigEntity> saveCoreConfigEntity = coreConfigRepository.findAll();
            if (CommonUtil.isNullOrEmpty(saveCoreConfigEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(locale)){
                saveCoreConfigEntity=saveCoreConfigEntity.stream().filter(localeCode -> localeCode.getLocaleCode().
                        equalsIgnoreCase(locale)).collect(Collectors.toList());

            }
             return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.CORE_CONFIG.getDescription(),
                    saveCoreConfigEntity.stream().map(CoreConfigMapper::mapToDto)
                            .sorted(Comparator.comparing(CoreConfigDto::getCoreConfigId)).collect(Collectors.toList()),
                     Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CoreConfigDto> getCoreConfigById(String coreConfigId) {
        try {
            if (StringUtils.isBlank(coreConfigId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CoreConfigEntity saveCoreConfigEntity = coreConfigRepository.findById(coreConfigId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(saveCoreConfigEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(coreConfigId, Domain.CORE_CONFIG.getDescription(),
                    CoreConfigMapper.mapToDto(saveCoreConfigEntity), Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, String> updateCoreConfig(List<CoreConfigDto> coreConfigDto) {
        try {
            for (CoreConfigDto coreConfigDtoItem : coreConfigDto) {
                if (!CommonUtil.isNullOrEmpty(coreConfigDtoItem.getCoreConfigId())){
                    CoreConfigEntity coreConfigEntity = coreConfigRepository.findByCoreConfigIdAndLocaleCode(coreConfigDtoItem.getCoreConfigId(),
                            coreConfigDtoItem.getLocaleCode());
                    if (CommonUtil.isNullOrEmpty(coreConfigEntity)){
                        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                    }
                    CoreConfigEntity savedCoreConfig = coreConfigRepository.save(CoreConfigMapper.compareToEntity(coreConfigDtoItem,
                            coreConfigEntity));
                    if (CommonUtil.isNullOrEmpty(savedCoreConfig)) {
                        throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                    }
                }else {
                    CoreConfigEntity newCoreConfigEntity = new CoreConfigEntity();
                    newCoreConfigEntity.setCode(coreConfigDtoItem.getCode());
                    newCoreConfigEntity.setValue(coreConfigDtoItem.getValue());
                    newCoreConfigEntity.setChannelCode(coreConfigDtoItem.getChannelCode());
                    newCoreConfigEntity.setLocaleCode(!CommonUtil.isNullOrEmpty(coreConfigDtoItem.getLocaleCode()) ?
                            coreConfigDtoItem.getLocaleCode() : "EN");
                    newCoreConfigEntity.setStatus(Status.ACTIVE);
                     CoreConfigEntity savedCoreConfig = coreConfigRepository.save(newCoreConfigEntity);
                    if (CommonUtil.isNullOrEmpty(savedCoreConfig)) {
                        throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                    }
                }
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPDATED_CORE_CONFIG_SUCCESS_MSG));
        } catch (RecordNotFoundException e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
     }

    @Override
    public RequestWrapperDTO<String, Object> deleteCoreConfigById(String coreConfigId) {
        try {
            if (StringUtils.isBlank(coreConfigId) ) {
                throw new NoRecordsFoundException();
            }
            CoreConfigEntity saveCoreConfigEntity = coreConfigRepository.findById(coreConfigId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(saveCoreConfigEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), "core config"),
                        Error.ERROR_NO_RECORD.getCode());
            }
            coreConfigRepository.deleteById(coreConfigId);
             return CommonRequestWrapperUtil.buildRequestWrapper(coreConfigId, Domain.CORE_CONFIG.getDescription(),
                    null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CORE_CONFIG_SUCCESS_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CoreConfigDto>> getCoreConfigByCode(String coreConfigCode, String locale) {
        try {
            if (CommonUtil.isNullOrEmpty(coreConfigCode) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<CoreConfigEntity> coreConfigEntities=null;
             List<CoreConfigEntity> saveCoreConfigStatusEntity = coreConfigRepository.findByCode(coreConfigCode);
            if (CommonUtil.isNullOrEmpty(saveCoreConfigStatusEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(locale)){
                coreConfigEntities=  saveCoreConfigStatusEntity.stream().filter(localeCode -> localeCode.getLocaleCode().
                        equalsIgnoreCase(locale)).collect(Collectors.toList());
            }
            if (CommonUtil.isNullOrEmpty(coreConfigEntities)) {
                ChannelDto channelDto= channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
                String defaultLocale=channelDto.getDefaultLocale();
                coreConfigEntities=  saveCoreConfigStatusEntity.stream().filter(localeCode -> localeCode.getLocaleCode().
                        equalsIgnoreCase(defaultLocale)).collect(Collectors.toList());
                if (CommonUtil.isNullOrEmpty(coreConfigEntities)){
                    throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                }
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(coreConfigCode, Domain.CORE_CONFIG.getDescription(),
                    CoreConfigMapper.mapToDtoList(coreConfigEntities), Domain.CORE_CONFIG.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CoreConfigDto>> getAllActiveCoreConfig(String locale) {
        try {
            List<CoreConfigEntity> saveCoreConfigEntity = coreConfigRepository.findAll();
            if (CommonUtil.isNullOrEmpty(saveCoreConfigEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(locale)){
                saveCoreConfigEntity=saveCoreConfigEntity.stream()
                        .filter(localeCode -> localeCode.getLocaleCode().
                        equalsIgnoreCase(locale))
                        .filter(coreConfigEntity -> coreConfigEntity.getStatus().equals(Status.ACTIVE))
                        .collect(Collectors.toList());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.CORE_CONFIG.getDescription(),
                    saveCoreConfigEntity.stream().map(CoreConfigMapper::mapToDto).collect(Collectors.toList()),
                    Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
    
    @Override
    public RequestWrapperDTO<Object, List<CoreConfigDto>> getAllCoreConfigWithShippingMethods(String locale) {
        try {
            List<CoreConfigEntity> saveCoreConfigEntity = coreConfigRepository.findAll();
            if (CommonUtil.isNullOrEmpty(saveCoreConfigEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(locale)){
            	saveCoreConfigEntity=saveCoreConfigEntity.stream()
                        .filter(localeCode -> localeCode.getLocaleCode().
                        equalsIgnoreCase(locale))
                        .filter(coreConfigEntity -> coreConfigEntity.getCode().contains("sales.shippingMethods"))
                        .filter(coreConfigEntity -> coreConfigEntity.getStatus().equals(Status.ACTIVE))
                        .collect(Collectors.toList());

            }
             return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.CORE_CONFIG.getDescription(),
                    saveCoreConfigEntity.stream().map(CoreConfigMapper::mapToShippingMethodDto)
                            .sorted(Comparator.comparing(CoreConfigDto::getCoreConfigId)).collect(Collectors.toList()),
                     Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

}
