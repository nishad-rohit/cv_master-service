package org.canivora.enums;

import lombok.Getter;

@Getter
public enum FeatureType{
    ATTRIBUTE(0, "Attribute"),
    ATTRIBUTE_FAMILY(1, "Attribute - Family"),
    CATEGORY(2, "Category"),
    FORM_OF_PAYMENT(3, "Form Of Payment"),
    CURRENCY(4, "Currency"),
    COUNTRY(5, "Country"),
    CITY(6, "City"),
    BRANDED_FARE(7, "Branded Fare"),
    ROLE_RIGHTS(8, "Role & Rights"),
    USER(9, "User"),
        ORGANIZATION(10, "Organization"),
        SUPPLIER_CONFIG(11, "Supplier Config"),
        FOP(12, "FOP"),
        ADDITIONAL_CONFIGURATION(13, "Additional Configuration"),
        ORGANIZATION_STRUCTURE(14, "Organization Structure"),
        NOTIFICATION_SETTINGS(15, "Notification Settings"),
        CREDENTIAL_CONFIGURATION(16, "Credential Configuration"),
    GROUP(17, "Group"),
    POLICY_SETUP(18, "Policy Set Up"),
    FLIGHT(19, "Flight"),
    HOTEL(20, "Hotel"),
    OFFER_MANAGEMENT(21, "Offer Management"),
    ORDER(22, "Order"),
    ORDER_MANAGEMENT(23, "Order Management"),
    ORDER_CHANGE(24, "Order Change");

    private final int key;
    private final String value;
    FeatureType(int key, String value) {
        this.key = key;
        this.value = value;
    }

    public static FeatureType getByKey(int key) {
        FeatureType[] status = FeatureType.values();
        for (FeatureType k : status){
            if (k.getKey() == key){
                return k;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return key + ": " + value;
    }
}
