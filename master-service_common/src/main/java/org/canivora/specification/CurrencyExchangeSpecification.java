package org.canivora.specification;

import org.springframework.data.jpa.domain.Specification;
import org.canivora.entity.CurrencyEntity;
import org.canivora.entity.CurrencyExchangeRateEntity;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import java.math.BigDecimal;

public class CurrencyExchangeSpecification {

    public static Specification<CurrencyExchangeRateEntity> getFilteredSpecification(String query) {
        return Specification
                .where(withCurrencyStatusTrue())
                .and(withCurrencyExchangeId(query)
                        .or(withRate(query))
                        .or(withCurrencyName(query))
                        .or(withCurrencyCode(query))
                        .or(withSymbol(query)));
    }

    public static Specification<CurrencyExchangeRateEntity> withCurrencyExchangeId(String currencyExchangeId) {
        return (root, query, cb) -> {
            if (currencyExchangeId == null || currencyExchangeId.trim().isEmpty()) {
                return null;
            }
            return cb.like(cb.lower(root.get("currencyExchangeId")), "%" + currencyExchangeId.toLowerCase() + "%");
        };
    }

    // Specification to filter by rate
    public static Specification<CurrencyExchangeRateEntity> withRate(String rateQuery) {
        return (root, query, cb) -> {
            try {
                if (rateQuery == null || rateQuery.trim().isEmpty()) {
                    return null;
                }
                BigDecimal rate = new BigDecimal(rateQuery);
                return cb.equal(root.get("rate"), rate);
            } catch (NumberFormatException e) {
                return null;
            }
        };
    }

    // Specification to filter by CurrencyEntity's name
    public static Specification<CurrencyExchangeRateEntity> withCurrencyName(String currencyName) {
        return (root, query, cb) -> {
            if (currencyName == null || currencyName.trim().isEmpty()) {
                return null;
            }
            Join<CurrencyExchangeRateEntity, CurrencyEntity> currencyJoin = root.join("currency", JoinType.INNER);
            return cb.like(cb.lower(currencyJoin.get("name")), "%" + currencyName.toLowerCase() + "%");
        };
    }
    public static Specification<CurrencyExchangeRateEntity> withCurrencyCode(String currencyName) {
        return (root, query, cb) -> {
            if (currencyName == null || currencyName.trim().isEmpty()) {
                return null;
            }
            Join<CurrencyExchangeRateEntity, CurrencyEntity> currencyJoin = root.join("currency", JoinType.INNER);
            return cb.like(cb.lower(currencyJoin.get("code")), "%" + currencyName.toLowerCase() + "%");
        };
    }
    // Specification to filter by CurrencyEntity's symbol
    public static Specification<CurrencyExchangeRateEntity> withSymbol(String symbol) {
        return (root, query, cb) -> {
            if (symbol == null || symbol.trim().isEmpty()) {
                return null;
            }
            Join<CurrencyExchangeRateEntity, CurrencyEntity> currencyJoin = root.join("currency", JoinType.INNER);
            return cb.like(cb.lower(currencyJoin.get("symbol")), "%" + symbol.toLowerCase() + "%");
        };
    }

    // Specification to ensure that CurrencyEntity's status is true
    public static Specification<CurrencyExchangeRateEntity> withCurrencyStatusTrue() {
        return (root, query, cb) -> {
            Join<CurrencyExchangeRateEntity, CurrencyEntity> currencyJoin = root.join("currency", JoinType.INNER);
            return cb.isTrue(currencyJoin.get("status"));
        };
    }

}
