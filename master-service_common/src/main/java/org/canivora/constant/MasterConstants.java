package org.canivora.constant;

public class MasterConstants {

    public static final String ERROR_OCCURRED = "Error occurred while ";
    public static final String PLACE_HOLDER = "%s";
    public static final String DTO_FIELD = PLACE_HOLDER + " is required. ";
     public static final String TYPE = "type";
    public static final String SUCCESS = "Success";
    public static final String FAIL = "Fail";

    public static final String CREATE_ERROR = ERROR_OCCURRED + "adding " + PLACE_HOLDER;
    public static final String UPDATE_ERROR = ERROR_OCCURRED + "updating " + PLACE_HOLDER;
    public static final String DELETE_ERROR = ERROR_OCCURRED + "removing " + PLACE_HOLDER;
    public static final String RECORD_DOES_NOT_EXIST = "Record does not exist";
    public static final String RECORD_ALREADY_EXISTS = "Record already exists";
    public static final String DUPLICATE_RECORDS_IN_REQUEST = "Duplicate records in request";
    public static final String DUPLICATE_CURRENCY_IN_REQUEST=  "Currency already exists";
    public static final String DUPLICATE_PAGE_IN_REQUEST = "Page already exists";
    public static final String DUPLICATE_URL_KEY_IN_REQUEST = "URL key already exists.";

    public static final String DUPLICATE_LOCALE_IN_REQUEST=  "Locale already exists";   
    public static final String NO_RECORDS_FOUND = "No records found";
    public static final String LOCALE_SUCCESS_MSG = "Locale added successfully";
    public static final String UPDATE_LOCALE_SUCCESS_MSG = "Locale updated successfully";
    public static final String DELETE_LOCALE_SUCCESS_MSG = "Locale deleted successfully";
    public static final String ADDED_CHANNEL_SUCCESS_MSG = "Channel added successfully";
    public static final String UPDATED_CHANNEL_SUCCESS_MSG = "Channel updated successfully";
    public static final String DELETED_CHANNEL_SUCCESS_MSG = "Channel deleted successfully";
    public static final String UPLOADED_CHANNEL_SUCCESS_MSG = "Channel images uploaded successfully";
    public static final String DELETED_CHANNEL_IMAGE_SUCCESS_MSG = "Channel image deleted successfully";
    public static final String DELETED_CHANNEL_IMAGE_FAILED_MSG = "Channel image deleted failed";

    public static final String DELETE_LOCALE_INFO_MSG = "Locale can't delete it's exist in channel";

    public static final String ADDED_CURRENCY_SUCCESS_MSG = "Currency added successfully";
    public static final String UPDATED_CURRENCY_SUCCESS_MSG = "Currency updated successfully";
    public static final String DELETED_CURRENCY_SUCCESS_MSG = "Currency deleted successfully";


    public static final String ADDED_CURRENCY_EXCHANGE_SUCCESS_MSG = "Exchange Rate added successfully";
    public static final String UPDATED_CURRENCY_EXCHANGE_SUCCESS_MSG = "Exchange Rate updated successfully";
    public static final String DELETED_CURRENCY_EXCHANGE_SUCCESS_MSG = "Exchange Rate deleted successfully";
    public static final String DUPLICATE_CURRENCY_EXCHANGE_SUCCESS_MSG = "Exchange Rate already exists.";


    public static final String ADDED_SOURCE_CURRENCY_SUCCESS_MSG = "Source Currency added successfully";
    public static final String SOURCE_CURRENCY_EXCHANGE_FAILED_MSG = "Can't add more than 1 Source Currency";
    public static final String UPDATED_SOURCE_CURRENCY_SUCCESS_MSG = "Source Currency updated successfully";

    public static final String DUPLICATE_INVENTORY_SOURCES_SUCCESS_MSG = "Inventory Source already exists.";
    public static final String ADDED_INVENTORY_SOURCES_SUCCESS_MSG = "Inventory Source added successfully";
    public static final String UPDATED_INVENTORY_SOURCES_SUCCESS_MSG = "Inventory Source updated successfully";
    public static final String DELETED_INVENTORY_SOURCES_SUCCESS_MSG = "Inventory Source deleted successfully";
    public static final String UPLOAD_CHANNEL_LOGO_FAVICON_IMAGE_SUCCESS_MSG = "Channel Logo and favicon Images uploaded successfully";
    public static final String UPLOAD_CHANNEL_LOGO_FAVICON_IMAGE_FAILED_MSG = "Channel Logo and favicon Images upload failed";



    public static final String ADDED_CMS_PAGES_SUCCESS_MSG = "CMS page added successfully";
    public static final String UPDATED_CMS_PAGES_SUCCESS_MSG = "CMS page updated successfully";
    public static final String DELETED_CMS_PAGES_SUCCESS_MSG = "CMS page deleted successfully";

/*

    public static final String ADDED_MENU_SUCCESS_MSG ="Menu added successfully";
    public static final String UPDATED_MENU_SUCCESS_MSG ="Menu updated successfully";
*/

    public static final String ADDED_SLIDER_SUCCESS_MSG = "Slider added successfully";
    public static final String UPDATED_SLIDER_SUCCESS_MSG = "Slider image updated successfully";
    public static final String UPLOADED_SLIDER_SUCCESS_MSG = "Slider image added successfully";
    public static final String DELETED_SLIDER_SUCCESS_MSG = "Slider image deleted successfully";
    public static final String ADDED_ADMIN_SUCCESS_MSG = "Admin design configuration added successfully";
    public static final String ADDED_ADMIN_FAILED_MSG = "Can't add more than 1 Admin design configuration";
    public static final String UPLOADED_LOCALE_SUCCESS_MSG = "locale image uploaded successfully";
    public static final String DELETE_LOCALE_IMAGE_SUCCESS_MSG = "locale image deleted successfully";
    public static final String DUPLICATE_SLIDER_SUCCESS_MSG = "Slider already exists.";


    public static final String ADDED_ADMIN_BANNER_SUCCESS_MSG = "Admin banner uploaded successfully";
    public static final String UPDATED_ADMIN_BANNER_FAILED_MSG = "Admin banner updated failed";
    public static final String DELETED_ADMIN_BANNER_SUCCESS_MSG = "Admin configuration deleted successfully";
    public static final String DELETED_BANNER_SUCCESS_MSG = "configuration banner deleted successfully";
    public static final String DELETED_LOGO_SUCCESS_MSG = "configuration logo deleted successfully";

    public static final String UPLOADED_ADMIN_LOGO_SUCCESS_MSG = "admin logo uploaded successfully";
     public static final String ADDED_CORE_CONFIG_SUCCESS_MSG = "Added successfully.";
    public static final String UPDATED_CORE_CONFIG_SUCCESS_MSG = "Updated successfully.";
     public static final String DELETED_CORE_CONFIG_SUCCESS_MSG = "Deleted successfully.";

    public static final String ADDED_TAX_RATE_SUCCESS_MSG = "Tax rate added successfully";
    public static final String UPDATED_TAX_RATE_SUCCESS_MSG = "Tax rate updated successfully";
    public static final String DELETED_TAX_RATE_SUCCESS_MSG = "Tax rate deleted successfully";
    public static final String DUPLICATE_TAX_RATE_SUCCESS_MSG = "Tax rate already exits";
    public static final String DELETE_TAX_RATE_SUCCESS_MSG = "Cannot delete, tax rate in use.";


    public static final String ADDED_TAX_CATEGORY_SUCCESS_MSG = "Tax category added successfully";
    public static final String UPDATED_TAX_CATEGORY_SUCCESS_MSG = "Tax category updated successfully";
    public static final String DELETED_TAX_CATEGORY_SUCCESS_MSG = "Tax category deleted successfully";
    public static final String DUPLICATE_TAX_CATEGORY_SUCCESS_MSG = "Tax category already exits";

    public static final String ADDED_ACCESS_RIGHT_SUCCESS_MSG = "Access right added successfully";
    public static final String UPDATED_ACCESS_RIGHT_SUCCESS_MSG = "Access right updated successfully";
    public static final String DELETED_ACCESS_RIGHT_SUCCESS_MSG = "Access right deleted successfully";

    public static final String ADDED_THEME_SUCCESS_MSG = "Theme added successfully";
    public static final String UPDATED_THEME_SUCCESS_MSG = "Theme updated successfully";
    public static final String DELETED_THEME_SUCCESS_MSG = "Theme deleted successfully";
    public static final String UPLOAD_THEME_IMAGE_SUCCESS_MSG ="Theme image uploaded successfully" ;
    public static final String UPLOAD_THEME_IMAGE_FAILED_MSG ="Theme image uploaded failed" ;
    public static final String DELETED_THEME_IMAGE_SUCCESS_MSG = "Theme image deleted successfully";
    public static final String DELETED_THEME_IMAGE_FAILED_MSG = "Theme image deleted failed";

    public static final String DELETE_FEATURE_SUCCESS_MSG = "Feature deleted successfully";

    public static final String ADDED_SUBSCRIPTION_SUCCESS_MSG = "Subscription saved successfully";
    public static final String UPDATED_SUBSCRIPTION_SUCCESS_MSG = "Subscription updated successfully";
    public static final String DELETED_SUBSCRIPTION_SUCCESS_MSG = "Subscription deleted successfully";


    public static final String INVALID_REFERENCE = "Invalid reference Id for " + PLACE_HOLDER;
    public static final String INVALID_REQUEST = "Invalid request";
    public static final String INVALID_JSON = "Unable to Parse JSON please provide a valid JSON";
    public static final String GENERAL_ERROR = "Something went wrong. Please try again.";
    public static final String UNIQUE_CONSTRAINT = PLACE_HOLDER + " must be unique";
    public static final String CREATE_ERROR_CODE = "ERR_AR_MS_01";
    public static final String UPDATE_ERROR_CODE = "ERR_AR_MS_02";
    public static final String DELETE_ERROR_CODE = "ERR_AR_MS_03";
    public static final String RECORD_DOES_NOT_EXIST_CODE = "ERR_AR_MS_04";
    public static final String RECORD_ALREADY_EXISTS_CODE = "ERR_AR_MS_05";
    public static final String NO_RECORDS_FOUND_CODE = "ERR_AR_MS_06";
    public static final String INVALID_REQUEST_CODE = "ERR_AR_MS_07";
    public static final String GENERAL_ERROR_CODE = "ERR_AR_MS_08";
    public static final String INVALID_JSON_CODE = "ERR_AR_MS_09";
    public static final String DUPLICATE_RECORDS_IN_REQUEST_CODE = "ERR_AR_MS_10";
    public static final String FOP_SUPPLIER_CODE = "ERR_AR_MS_11";
    public static final String LOCALE_NAME_CODE = "ERR_AR_MS_12";
    public static final String CODE_AND_NAME_CODE = "ERR_AR_MS_13";
    public static final String LOCALE_RATE_CODE = "ERR_AR_MS_14";
    public static final String LOCALE_ERROR_CODE = "ERR_AR_MS_15";

    public static final String LOCALE_RATE_REQUIRED = ": currencies rate can't be 0";
    public static final String CODE_AND_NAME_ERROR = ": name and code can't same";

    public static final String LOCALE_NAME_REQUIRED = ": name should be required character only";

    public static final String SUCCESS_OCCURRED = "Successfully ";
    public static final String DELETE_SUCCESS = SUCCESS_OCCURRED + "deleted ";

    public static final String SUCCESS_CODE_DESC = "OK";
    public static final String COUNTRIES = "country";
    public static final String FEATURE_PAGE = "Feature Page : ";
    public static final String INVALID_DATE_FORMAT = "Invalid date format.";
    public static final String AIRPORT = "airport";
    public static final String COUNTRY = "country";
    public static final String CITY = "mainCity";
    public static final String CURRENCY = "currency";
    public static final String CURRENCIES = "currencies";

    public static final String FOP = "fop";
    public static final String FOPS = "Fops";
    public static final String STATUS = "status";
    public static final String ACTIVE = "isActive";
    public static final String IS_DELETED = "isDeleted";
    public static final String CURRENCY_EXCHANGE_ID = "currencyExchangeId";
    public static final String CAPITAL = "capital";
    public static final String REGION = "region";
    public static final String NUMERIC_CODE = "numericCode";
    public static final String COUNTRY_ID = "countryId";
    public static final String CITY_ID = "cityId";
    public static final String COUNTRY_CODE = "countryCode";
    public static final String COUNTRY_ISO_3 = "iso3";
    public static final String CURRENCY_ID = "currencyId";
    public static final String AIRLINE = "airline";
    public static final String CODE = "code";
    public static final String NAME = "name";

    public static final Integer DEFAULT_PAGE_SIZE = 50;
    public static final Integer DEFAULT_PAGE = 0;
  public static final String DEFAULT_ROLE = "Admin";
    public static final String DATE_FIELD = "Date";
    public static final String SPACE_CHAR = " ";
    public static final String FEATURE_INVALID_PARENT_LEVEL = "Feature Level should have next level of parent";
    public static final String FEATURE_PARENT_ID_MANDATORY = "Feature Parent id is mandatory";
    public static final String FEATURE_PARENT_ID_INVALID = "Feature Parent id is invalid";
    public static final String FEATURE_CHILD_LEVEL_UPDATE = "Feature Child level should not be updated";
    public static final String FEATURE_CHILD_LEVEL_UPDATE_SUCCEEDING = "Cannot Update the feature having child feature";

    public static final String FOP_SUPPLIER_ERROR = "Fop id not exists for supplier";
    public static final String CMS_PAGE_ID = "cmsTranslationId";

    public static final String SUCCESS_CODE = "200";
    public static final String FAILED_CODE = "404";
    public static final String DUPLICATE_FAILED_CODE = "409";
    public static final String INTERNAL_SERVER_FAILED_CODE = "500";
    public static final String FAILED_CODE_DESC = "FAILURE";
    public static final String INTERNAL_SERVER_ERROR_DESC = "Internal server error";
    public static final String DUPLICATE_FAILED_DESC = "Duplicate record";
    public static final String LOCALE_ID = "localeId";
    public static final String CREATED_AT = "createdAt";
    public static final String CREATED_DATE = "createdDate";

    public static final String ADDED_MENU_SUCCESS_MSG = "Menu added successfully";
    public static final String UPDATED_MENU_SUCCESS_MSG = "Menu updated successfully";
    public static final String UPLOADED_MENU_SUCCESS_MSG = "Menu image uploaded successfully";
    public static final String DELETED_MENU_SUCCESS_MSG = "Menu deleted successfully";
    public static final String DUPLICATE_MENU_TITLE_SUCCESS_MSG=  "title already exists";
    public static final String DUPLICATE_MENU_URL_SUCCESS_MSG=  "URL already exists";

    public static final String MENU_ID = "menuId";
    public static final String UPLOADED_MENU_FAILED_MSG = "Menu image upload failed";
    public static final String ADDED_FAQ_SUCCESS_MSG = "FAQ added successfully";
    public static final String UPDATED_FAQ_SUCCESS_MSG = "FAQ updated successfully";
    public static final String DELETED_FAQ_SUCCESS_MSG = "FAQ deleted successfully";
    public static final String ADDED_BLOG_SUCCESS_MSG = "Blog added successfully";
    public static final String DELETED_BLOG_SUCCESS_MSG = "Blog deleted successfully";
    public static final String DELETED_BLOG_IMAGE_SUCCESS_MSG = "Blog image deleted successfully";
    public static final String UPDATED_BLOG_THUMBNAIL_SUCCESS_MSG = "Blog images updated successfully";
    public static final String  DELETED_BLOG_IMAGE_FAILED_MSG="Blog image deleted failed!";
    public static final String ADDED_BLOG_CATEGORY_DUPLICATE_MSG=  "Blog category already exists";
    public static final String ADDED_BLOG_CATEGORY_SUCCESS_MSG = "Blog category added successfully";
    public static final String UPDATED_BLOG_CATEGORY_SUCCESS_MSG = "Blog category updated successfully";
    public static final String DELETED_BLOG_CATEGORY_SUCCESS_MSG = "Blog category deleted successfully";
    public static final String UPDATED_BLOG_CATEGORY_IMAGE_SUCCESS_MSG = "Blog category images updated successfully";
    public static final String DELETED_BLOG_CATEGORY_IMAGE_SUCCESS_MSG = "Blog category image deleted successfully";

    public static final String FAQ_ID = "faqId";
    public static final String CHANNEL_ID = "channelId";
    public static final String CURRENCY_EXCHANGE_RATE_ID = "currencyExchangeId";
    public static final String INVENTORY_SOURCE_ID = "inventoryId";
    public static final String TAX_CATEGORY_ID = "taxCategoryId";
    public static final String TAX_RATE_ID = "taxRateId";
    public static final String SLIDER_ID = "sliderId";
    public static final String FLAT_RATE_ID = "flatId";

    public static final String FEATURE_ID = "featureId";
    public static final String THEME_ID = "themeId";
    public static final String FLAT_RATE_DELETED_MSG = "Flat rate deleted successfully";
    public static final String FLAT_RATE_DUPLICATE_MSG = "The flat rate you are trying to add already exists.";
    public static final String DUPLICATE_CURRENCY_NAME_IN_REQUEST=  "Currency Name already exists";
    public static final String ERROR_TAX_RATE_SUCCESS_MSG = "Tax rate already exist.";
	public static final String ERROR_THEME_TITLE = "Theme footer title already exist with the theme!!";

    private MasterConstants() {
    }
}