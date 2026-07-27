package org.canivora.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.canivora.constant.MasterConstants;

@Getter
@RequiredArgsConstructor
public enum Error {
    ERROR_CREATE(MasterConstants.CREATE_ERROR_CODE, MasterConstants.CREATE_ERROR),
    ERROR_UPDATE(MasterConstants.UPDATE_ERROR_CODE, MasterConstants.UPDATE_ERROR),
    ERROR_DELETE(MasterConstants.DELETE_ERROR_CODE, MasterConstants.DELETE_ERROR),
    ERROR_NOT_EXIST(MasterConstants.RECORD_DOES_NOT_EXIST_CODE, MasterConstants.RECORD_DOES_NOT_EXIST),
    ERROR_EXIST(MasterConstants.RECORD_ALREADY_EXISTS_CODE, MasterConstants.RECORD_ALREADY_EXISTS),
    ERROR_DUPLICATE_REQUEST(MasterConstants.DUPLICATE_RECORDS_IN_REQUEST_CODE, MasterConstants.DUPLICATE_RECORDS_IN_REQUEST),
    ERROR_NO_RECORD(MasterConstants.NO_RECORDS_FOUND_CODE, MasterConstants.NO_RECORDS_FOUND),
    ERROR_INVALID_REQ(MasterConstants.INVALID_REQUEST_CODE, MasterConstants.INVALID_REQUEST),
    REQUIRED_FIELD(MasterConstants.DTO_FIELD, MasterConstants.AIRLINE),
    ERROR_INVALID_JSON(MasterConstants.INVALID_JSON_CODE, MasterConstants.INVALID_JSON),
    ERROR_GENERAL_MSG(MasterConstants.GENERAL_ERROR_CODE, MasterConstants.GENERAL_ERROR),
    ERROR_FOP_SUPPLIER_MSG(MasterConstants.FOP_SUPPLIER_CODE, MasterConstants.FOP_SUPPLIER_ERROR),
    ERROR_CODE_AND_NAME(MasterConstants.CODE_AND_NAME_CODE, MasterConstants.CODE_AND_NAME_ERROR),
    ERROR_INVALID_NAME(MasterConstants.LOCALE_NAME_CODE, MasterConstants.LOCALE_NAME_REQUIRED),
    ERROR_INVALID_RATE(MasterConstants.LOCALE_RATE_CODE, MasterConstants.LOCALE_RATE_REQUIRED),
    ERROR_INVALID_LOCALE(MasterConstants.LOCALE_ERROR_CODE, MasterConstants.DELETE_LOCALE_INFO_MSG),
    ERROR_INVALID_TO_ADD_DESIGN(MasterConstants.LOCALE_RATE_CODE, MasterConstants.LOCALE_RATE_REQUIRED),
    ERROR_THEME_TITLE(MasterConstants.ERROR_THEME_TITLE, MasterConstants.ERROR_THEME_TITLE);
    private final String code;
    private final String description;
    @Override
    public String toString() {
        return code + ": " + description;
    }

}