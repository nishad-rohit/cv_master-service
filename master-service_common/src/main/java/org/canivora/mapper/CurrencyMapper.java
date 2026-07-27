package org.canivora.mapper;

import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CurrencyBuilder;
import org.springframework.data.domain.Sort;
import org.canivora.dto.Currency;
import org.canivora.entity.CurrencyEntity;
import org.canivora.utils.CommonUtil;
import org.springframework.stereotype.Component;
import org.canivora.utils.Utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@NoArgsConstructor
public class CurrencyMapper {

  public static CurrencyBuilder mapToCurrencyBuilder(CurrencyEntity entity) {
    return CurrencyBuilder.builder()
        .currencyId(entity.getCurrencyId())
        .name(entity.getName())
        .code(entity.getCode())
        .decimal(entity.getDecimal())
        .symbol(entity.getSymbol())
       // .rate(entity.getCurrencyExchangeRateEntity().getRate())
        .active(entity.getStatus())
        .build();
  }

  public static CurrencyEntity mapToCurrencyEntity(Currency dto) {
    CurrencyEntity entity = new CurrencyEntity();
    entity.setCurrencyId(dto.getCurrencyId());
      if (!CommonUtil.isNullOrEmpty(dto.getCode())) {
          entity.setCode(dto.getCode());
      }
      if (StringUtils.isNotBlank(dto.getName())) {
          entity.setName(dto.getName());
      }
//      if (!dto.getRate().equals(0.00)) {
//          entity.setRate(dto.getRate());
//      }
      if (!CommonUtil.isNullOrEmpty(dto.getDecimal())) {

          entity.setDecimal(dto.getDecimal());
      }

      if (StringUtils.isNotBlank(dto.getSymbol())) {
          entity.setSymbol(dto.getSymbol());
      }
    entity.setStatus(dto.isActive());
    return entity;
  }



  public static CurrencyEntity compareToUpdateCurrency(Currency currency,
      CurrencyEntity currencyEntity) {
      if (StringUtils.isNotBlank(currency.getCode()) && !currency.getCode()
          .equals(currencyEntity.getCode())) {
          currency.setCode(currency.getCode());
      }

      if (StringUtils.isNotBlank(currency.getName()) && !currency.getName()
          .equals(currencyEntity.getName())) {
          currencyEntity.setName(currency.getName());
      }

      if (StringUtils.isNotBlank(currency.getSymbol()) && !currency.getSymbol()
          .equals(currencyEntity.getSymbol())) {
          currencyEntity.setSymbol(currency.getSymbol());
      }


//      if (!CommonUtil.isNullOrEmpty(currency.getRate())) {
//          currencyEntity.setRate(currency.getRate());
//      }
      if (!CommonUtil.isNullOrEmpty(currency.getDecimal()) && !currency.getDecimal()
              .equals(currencyEntity.getDecimal())) {
       //   BigDecimal value = new BigDecimal(String.valueOf(currency.getRate()));
          // Get the total number of digits after the decimal point
          //int scale = value.scale();
          currencyEntity.setDecimal(currency.getDecimal());
      }


    return currencyEntity;
  }

    public static Sort createSort(CurrencyBuilder sourceCurrency) {
        List<Sort.Order> orders = new ArrayList<>();
        //Utils.addSortOrder(orders, "currencyId", sourceCurrency.getCurrencyId());
        if (!CommonUtil.isNullOrEmpty(sourceCurrency.getCurrencyId())){
            if (sourceCurrency.getCurrencyId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (sourceCurrency.getCurrencyId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        Utils.addSortOrder(orders, "code", sourceCurrency.getCode());


        if (!CommonUtil.isNullOrEmpty(sourceCurrency.getName())) {
            if (sourceCurrency.getName().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("name").ignoreCase());
            } else if (sourceCurrency.getName().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("name").ignoreCase());
            }
        }
        Utils.addSortOrder(orders, "active", sourceCurrency.getActive());
        if (sourceCurrency.getRate() != null) {
            int rateCompare = sourceCurrency.getRate().compareTo(BigDecimal.ZERO);
            if (rateCompare == 0) {
                orders.add(Sort.Order.asc("rate"));
            } else if (rateCompare == 1) {
                orders.add(Sort.Order.desc("rate"));
            }
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
