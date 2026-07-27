package org.canivora.enums;

import lombok.Getter;

@Getter
public enum Domain {
  COUNTRY("COUNTRY", "Country"),
  CITY("CITY", "City"),
  STATE("STATE", "State"),
  PACKAGE("PACKAGE", "Package"),
  FEATURE("FEATURE", "Feature"),
  FEATURE_HIERARCHY("FEATURE_HIERARCHY", "FeatureHierarchy"),
  ACCESS_RIGHT("ACCESS_RIGHT", "AccessRight"),
  CURRENCY("CURRENCY", "Currency"),
  SUPPLIER("SUPPLIER", "Supplier"),
  SUPPLIER_TYPE("SUPPLIER_TYPE", "SupplierType"),
  FOP("FOP", "Fop"),
  DOMAIN("DOMAIN", "Domain"),
  CUSTOM_FIELD("CUSTOM_FIELD", "CustomField"),
  CATEGORY("CATEGORY", "Category"),
  PRODUCT("PRODUCT", "Product"),
  SUB_CATEGORY("SUB_CATEGORY", "SubCategory"),
   USER("USER", "User"),
  LOCALE("LOCALE", "Locale"),
  CHANNEL("CHANNEL", "Channel"),
  SLIDER("SLIDER", "Slider"),
  TAX_CATEGORY("TAX_CATEGORY", "TaxCategory"),
  TAX_RATE("TAX_RATE", "TaxRate"),
  THEME("THEME", "Theme"),
  CORE_CONFIG("CORE_CONFIG", "CoreConfig"),
  CMS_PAGES("CORE_CONFIG", "CoreConfig"),
  INVENTORY_SOURCES("INVENTORY_SOURCES", "InventorySources"),
  MENU("MENU", "Menu"),
  FAQ("FAQ", "Faq"),
  FLAT_RATE("FLAT_RATE", "FlatRate"),
  SUBSCRIPTION("SUBSCRIPTION", "Subscription"),
  PAYMENT_TYPE("PAYMENT_TYPE", "PaymentType"),
  BLOG("BLOG", "Blog"),
  BLOG_CATEGORY("BLOG_CATEGORY", "BlogCategory"),

  GROUP("GROUP", "Group");
  private final String code;
  private final String description;

  Domain(String code, String description) {
    this.code = code;
    this.description = description;
  }

  @Override
  public String toString() {
    return code + ": " + description;
  }
}