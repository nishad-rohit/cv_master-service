package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.InventorySourcesBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.InventorySourcesDto;
import org.canivora.entity.InventorySourcesEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.MasterUncheckedBusinessException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.InventorySourcesMapper;
import org.canivora.repository.InventorySourcesRepository;
import org.canivora.service.InventorySourcesService;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.*;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import javax.persistence.NonUniqueResultException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class InventorySourcesServiceImpl implements InventorySourcesService {
    private final InventorySourcesRepository inventorySourcesRepository;
    @Override
    public RequestWrapperDTO<InventorySourcesDto, InventorySourcesDto> addInventorySources(InventorySourcesDto inventorySourcesDto) {
        try {
            if (isInventorySourcesDtoInvalidToCreate(inventorySourcesDto)){
                throw new CustomGlobalException(Error.ERROR_CREATE.getDescription(), Error.ERROR_CREATE.getCode());
            }
            List<InventorySourcesEntity> existInventorySources=inventorySourcesRepository.findByContactEmailOrContactNumber(
                    inventorySourcesDto.getContactEmail(), inventorySourcesDto.getContactNumber());
            if (!CommonUtil.isNullOrEmpty(existInventorySources)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_INVENTORY_SOURCES_SUCCESS_MSG);
            }
            InventorySourcesEntity savedInventorySourcesEntity=inventorySourcesRepository.save(InventorySourcesMapper.
                    mapToInventorySourcesEntity(inventorySourcesDto));
            if (CommonUtil.isNullOrEmpty(savedInventorySourcesEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), ""), Error.ERROR_CREATE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(inventorySourcesDto, Domain.INVENTORY_SOURCES.getDescription(),
                    InventorySourcesMapper.mapToInventorySourcesDto(savedInventorySourcesEntity), Domain.INVENTORY_SOURCES.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_INVENTORY_SOURCES_SUCCESS_MSG));
        }catch (DuplicateRecordException e){
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_INVENTORY_SOURCES_SUCCESS_MSG);
        }catch (CustomGlobalException ex){
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
     }


    @Override
    public RequestWrapperDTO<String, InventorySourcesBuilder> getInventorySourcesById(String inventoryId) {
        try {
            if (StringUtils.isBlank(inventoryId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            InventorySourcesEntity savedInventorySourcesEntity = inventorySourcesRepository.findById(inventoryId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedInventorySourcesEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(inventoryId, Domain.INVENTORY_SOURCES.getDescription(),
                    InventorySourcesMapper.mapToInventorySourcesBuilder(savedInventorySourcesEntity),
                    Domain.INVENTORY_SOURCES.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

         } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySourcesInPagination(Integer page, Integer size) {
        try {
            Page<InventorySourcesEntity> savedInventoryList = inventorySourcesRepository.findAll(Utils.getPageRequest(page, size,
                                                                                                  MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(savedInventoryList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedInventoryList);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.INVENTORY_SOURCES.getDescription(),
                    savedInventoryList.stream().map(InventorySourcesMapper::mapToInventorySourcesDto).collect(Collectors.toList()),
                    Domain.INVENTORY_SOURCES.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);

        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<InventorySourcesDto, InventorySourcesBuilder> updateInventorySources(InventorySourcesDto inventorySourcesDto) {
        try {
            if (StringUtils.isNotBlank(inventorySourcesDto.getInventoryId()) ) {
                Optional<InventorySourcesEntity> savedInventorySources = inventorySourcesRepository.findByInventoryId(
                        inventorySourcesDto.getInventoryId());
                if (savedInventorySources.isEmpty()) {
                    throw new NoRecordsFoundException();
                }
                InventorySourcesEntity updatedInventory = inventorySourcesRepository.save(InventorySourcesMapper.
                        compareToUpdateInventory(inventorySourcesDto, savedInventorySources.get()));
                if (CommonUtil.isNullOrEmpty(updatedInventory)) {
                    throw new MasterUncheckedBusinessException(
                            String.format(Error.ERROR_UPDATE.getDescription(), Domain.CURRENCY.getDescription()),
                            Error.ERROR_UPDATE.getCode());
                }
                 return CommonRequestWrapperUtil.buildRequestWrapper(inventorySourcesDto, Domain.INVENTORY_SOURCES.getDescription(),
                        InventorySourcesMapper.mapToInventorySourcesBuilder(updatedInventory), Domain.INVENTORY_SOURCES.getDescription(),
                         Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_INVENTORY_SOURCES_SUCCESS_MSG));
            } else {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
        } catch (NonUniqueResultException e) {
            throw new MasterUncheckedBusinessException(String.format(Error.ERROR_UPDATE.getDescription(), Domain.CURRENCY.getDescription()),
                    Error.ERROR_UPDATE.getCode());
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySources() {
        try {
            List<InventorySourcesEntity> savedInventoryList = inventorySourcesRepository.findAll();
            if (CommonUtil.isNullOrEmpty(savedInventoryList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.INVENTORY_SOURCES.getDescription(),
                    savedInventoryList.stream().map(InventorySourcesMapper::mapToInventorySourcesDto).collect(Collectors.toList()),
                     Domain.INVENTORY_SOURCES.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteInventorySources(String inventorySourcesId) {
        try {
            if (StringUtils.isBlank(inventorySourcesId) ) {
                throw new RecordNotFoundException();
            }
            InventorySourcesEntity savedLocaleList = inventorySourcesRepository.findById(inventorySourcesId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
             inventorySourcesRepository.deleteById(inventorySourcesId);
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.INVENTORY_SOURCES.getDescription(),
                    null, Domain.INVENTORY_SOURCES.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_INVENTORY_SOURCES_SUCCESS_MSG));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<InventorySourcesDto>> searchInventorySources(String inventorySourcesQuery, 
    		InventorySourcesDto inventorySources, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(inventorySourcesQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<InventorySourcesEntity> savedInventoryList = inventorySourcesRepository.searchInventorySources(inventorySourcesQuery,
            		PageRequest.of(inventorySources.getPage(), inventorySources.getSize(), InventorySourcesMapper.createSort(inventorySources)));
            if (CommonUtil.isNullOrEmpty(savedInventoryList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedInventoryList);

            return CommonRequestWrapperUtil.buildRequestWrapper(inventorySourcesQuery, Domain.INVENTORY_SOURCES.getDescription(),
                    savedInventoryList.stream().map(InventorySourcesMapper::mapToInventorySourcesDto).collect(Collectors.toList()),
                    Domain.INVENTORY_SOURCES.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<InventorySourcesDto>> getAllInventorySourcesList(Integer page, Integer size) {
        try {

            Page<InventorySourcesEntity> savedInventoryList = inventorySourcesRepository.findAll(Utils.getPageRequest(page, size,
                                                                                                       MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(savedInventoryList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedInventoryList);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.LOCALE.getDescription(),
                    savedInventoryList.stream().map(InventorySourcesMapper::mapToInventorySourcesDto).collect(Collectors.toList()),
                    Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<InventorySourcesDto, List<InventorySourcesDto>> sortInventorySource(InventorySourcesDto inventorySources) {
        try {
            if (CommonUtil.isNullOrEmpty(inventorySources.getPage()) || CommonUtil.isNullOrEmpty(inventorySources.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<InventorySourcesEntity> inventorySourcesList = inventorySourcesRepository.findAll(
                    PageRequest.of(inventorySources.getPage(), inventorySources.getSize(), InventorySourcesMapper.createSort(inventorySources)));
            if (inventorySourcesList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<InventorySourcesDto> inventorySourcesDto = inventorySourcesList.stream().map(InventorySourcesMapper::mapToInventorySourcesDto)
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(inventorySourcesDto)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(inventorySourcesList);
            return CommonRequestWrapperUtil.buildRequestWrapper(inventorySources, Domain.INVENTORY_SOURCES.getDescription(),
                    inventorySourcesDto, Domain.INVENTORY_SOURCES.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    private boolean isInventorySourcesDtoInvalidToCreate(InventorySourcesDto inventorySourcesDto) {
return  inventorySourcesDto==null || CommonUtil.isNullOrEmpty(inventorySourcesDto.getContactEmail()) ||
        CommonUtil.isNullOrEmpty(inventorySourcesDto.getContactNumber())
        || CommonUtil.isNullOrEmpty(inventorySourcesDto.getName()) || CommonUtil.isNullOrEmpty(inventorySourcesDto.getCountry()) ||
        CommonUtil.isNullOrEmpty(inventorySourcesDto.getState())
        || CommonUtil.isNullOrEmpty(inventorySourcesDto.getCity()) || CommonUtil.isNullOrEmpty(inventorySourcesDto.getStreet());
    }
}
