package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.AccessRightBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.AccessRightDto;
import org.canivora.entity.AccessRightEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.*;
import org.canivora.mapper.AccessRightMapper;
import org.canivora.repository.AccessRightRepository;
import org.canivora.service.AccessRightService;
import org.canivora.utils.Utils;
import org.hibernate.NonUniqueResultException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccessRightServiceImpl implements AccessRightService {

    private final AccessRightRepository accessRightRepository;
    @Override
    public RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>> addAccessRight(AccessRightDto accessRights)
            throws MasterCheckedBusinessException {
        try {
            if (StringUtils.isBlank(accessRights.getAccessRightName())) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            if (accessRightRepository.existsByAccessRightNameAndStatus(accessRights.getAccessRightName(), Boolean.TRUE)) {
                throw new DuplicateRecordException();
            }
            AccessRightEntity addedAccessRight = accessRightRepository.save(AccessRightMapper.mapToAccessRightsEntity(accessRights));
            if (CommonUtil.isNullOrEmpty(addedAccessRight)) {
                throw new MasterUncheckedBusinessException(
                        String.format(Error.ERROR_CREATE.getDescription(), Domain.ACCESS_RIGHT.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(accessRights, Domain.ACCESS_RIGHT.getDescription(),
                    Stream.of(AccessRightMapper.mapToAccessRightsBuilder(addedAccessRight)).collect(Collectors.toList()),
                    Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_ACCESS_RIGHT_SUCCESS_MSG));
         } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException();
        } catch (MasterUncheckedBusinessException e) {
            throw new MasterUncheckedBusinessException(e.getMessage(), e.getCode());
        } catch (Exception e) {
            throw new MasterCheckedBusinessException(Error.ERROR_GENERAL_MSG.getDescription(), e, Error.ERROR_GENERAL_MSG.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<List<AccessRightDto>, List<AccessRightBuilder>> addAccessRightList(List<AccessRightDto> accessRights)
            throws MasterCheckedBusinessException {
        try {
            if (checkAddAccessRightList(accessRights)) {
                Function<List<AccessRightDto>, List<AccessRightEntity>> accessRightsEntities = AccessRightMapper::mapToAccessRightsEntity;
                accessRights.forEach(accessRight -> {
                    if (accessRightRepository.existsByAccessRightNameAndStatus(accessRight.getAccessRightName(), Boolean.TRUE)) {
                        throw new DuplicateRecordException();
                    }
                });

                List<AccessRightEntity> accessRightsEntities1 = accessRightRepository.saveAll(accessRightsEntities.apply(accessRights));
                if (CommonUtil.isNullOrEmpty(accessRightsEntities1)) {
                    throw new MasterUncheckedBusinessException(
                            String.format(Error.ERROR_CREATE.getDescription(), Domain.ACCESS_RIGHT.getDescription()),
                            Error.ERROR_CREATE.getCode());
                }
                return CommonRequestWrapperUtil.buildRequestWrapper(accessRights, Domain.ACCESS_RIGHT.getDescription(),
                        accessRightsEntities1.stream().map(AccessRightMapper::mapToAccessRightsBuilder).collect(Collectors.toList()),
                        Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_ACCESS_RIGHT_SUCCESS_MSG));
            } else {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
        } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException();
        } catch (MasterUncheckedBusinessException e) {
            throw new MasterUncheckedBusinessException(e.getMessage(), e.getCode());
        } catch (Exception e) {
            throw new MasterCheckedBusinessException(Error.ERROR_GENERAL_MSG.getDescription(), e, Error.ERROR_GENERAL_MSG.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<AccessRightBuilder>> getAccessRightById(String accessRightsId) throws MasterCheckedBusinessException {
        try {
            if (StringUtils.isBlank(accessRightsId)) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            Optional<AccessRightEntity> accessRightEntity = accessRightRepository.findByAccessRightIdAndStatus(accessRightsId, Boolean.TRUE);
            if (accessRightEntity.isEmpty()) {
                throw new NoRecordsFoundException();
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(accessRightsId, Domain.ACCESS_RIGHT.getDescription(),
                    Stream.of(AccessRightMapper.mapToAccessRightsBuilder(accessRightEntity.get())).collect(Collectors.toList()),
                     Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (MasterUncheckedBusinessException e) {
            throw new MasterUncheckedBusinessException(e.getMessage(), e.getCode());
        } catch (NoRecordsFoundException e) {
            throw new NoRecordsFoundException();
        } catch (Exception e) {
            throw new MasterCheckedBusinessException(Error.ERROR_GENERAL_MSG.getDescription(), e, Error.ERROR_GENERAL_MSG.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<AccessRightBuilder>> getAllAccessRights(Integer page, Integer size)
            throws MasterCheckedBusinessException {
        try {
            Page<AccessRightEntity> accessRightEntities = getAllAccessRight(page, size);
            if (!accessRightEntities.hasContent()) {
                throw new NoRecordsFoundException();
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(accessRightEntities);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.ACCESS_RIGHT.getDescription(),
                    accessRightEntities.stream().map(AccessRightMapper::mapToAccessRightsBuilder).collect(Collectors.toList()),
                    Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
         } catch (NoRecordsFoundException e) {
            throw new NoRecordsFoundException();
        } catch (Exception e) {
            throw new MasterCheckedBusinessException(Error.ERROR_GENERAL_MSG.getDescription(), e, Error.ERROR_GENERAL_MSG.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<AccessRightDto, List<AccessRightBuilder>> updateAccessRight(AccessRightDto accessRights) {
        try {
            if (StringUtils.isBlank(accessRights.getAccessRightId())) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            boolean existingAccessRightName = accessRightRepository.existsByAccessRightNameAndStatus(accessRights.getAccessRightName(),
                    Boolean.TRUE);
            if (existingAccessRightName) {
                throw new DuplicateRecordException();
            }
            Optional<AccessRightEntity> accessRightsEntity = accessRightRepository.findByAccessRightIdAndStatus(
                    accessRights.getAccessRightId(), Boolean.TRUE);
            if (accessRightsEntity.isEmpty()) {
                throw new NoRecordsFoundException();
            }
            AccessRightEntity updatedAccessRight = accessRightRepository.save(AccessRightMapper.compareToUpdateAccessRights(accessRights,
                    accessRightsEntity.get()));
            if (CommonUtil.isNullOrEmpty(updatedAccessRight)) {
                throw new MasterUncheckedBusinessException(String.format(Error.ERROR_UPDATE.getDescription(),
                        Domain.ACCESS_RIGHT.getDescription()),
                       Error.ERROR_UPDATE.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.ACCESS_RIGHT.getDescription(),
                    Stream.of(AccessRightMapper.mapToAccessRightsBuilder(updatedAccessRight)).collect(Collectors.toList()),
                    Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_ACCESS_RIGHT_SUCCESS_MSG));
           } catch (NoRecordsFoundException e) {
            throw new NoRecordsFoundException();
        } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException();
        } catch (MasterUncheckedBusinessException e) {
            throw new MasterUncheckedBusinessException(e.getMessage(), e.getCode());
        } catch (NonUniqueResultException e) {
            throw new MasterUncheckedBusinessException(Error.ERROR_UPDATE.getCode(), String.format(Error.ERROR_UPDATE.getDescription(),
                    Domain.ACCESS_RIGHT.getDescription()));
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteAccessRight(String accessRightsId) {
        try {
            if (StringUtils.isBlank(accessRightsId)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Optional<AccessRightEntity> accessRightsEntity = accessRightRepository.findByAccessRightIdAndStatus(accessRightsId, Boolean.TRUE);
            if (accessRightsEntity.isEmpty()) {
                throw new RecordNotFoundException();
            }
            accessRightsEntity.get().setStatus(Boolean.FALSE);
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            LocalDateTime localDateTime = LocalDateTime.now(gulfZone);
            accessRightsEntity.get().setUpdatedAt(localDateTime);
            AccessRightEntity deletedAccessRights = accessRightRepository.save(
                    accessRightsEntity.get());
            if (CommonUtil.isNullOrEmpty(deletedAccessRights)) {
                throw new MasterUncheckedBusinessException(String.format(Error.ERROR_DELETE.getDescription(),
                        Domain.ACCESS_RIGHT.getDescription()),
                        Error.ERROR_DELETE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.ACCESS_RIGHT.getDescription(),
                   null, Domain.ACCESS_RIGHT.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_ACCESS_RIGHT_SUCCESS_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e) {
            throw new MasterUncheckedBusinessException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }
    private boolean checkAddAccessRightList(List<AccessRightDto> accessRights) {
        return CollectionUtils.isNotEmpty(accessRights) && accessRights.stream().allMatch(c ->
                StringUtils.isNoneBlank(c.getAccessRightName()));
    }
    private Page<AccessRightEntity> getAllAccessRight(@Nullable Integer page,
                                                      @Nullable Integer size) {
        return accessRightRepository.findByStatus(Boolean.TRUE, PageRequest
                .of(ObjectUtils.isNotEmpty(page) ? page.intValue()
                                : MasterConstants.DEFAULT_PAGE,
                        ObjectUtils.isNotEmpty(size) ? size.intValue()
                                : MasterConstants.DEFAULT_PAGE_SIZE, Sort.by(Sort.Direction.ASC, "accessRightId")));
    }
}