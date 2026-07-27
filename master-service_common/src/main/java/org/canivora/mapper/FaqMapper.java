package org.canivora.mapper;

import org.canivora.entity.FaqTranslationEntity;
import org.springframework.data.domain.Sort;
import org.canivora.dto.FaqDto;
import org.canivora.entity.FaqEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.utils.CommonUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FaqMapper {
    public static FaqEntity mapToEntity(FaqDto faqDto, List<LocaleEntity> channelService) {
        FaqEntity faqEntity=new FaqEntity();
        faqEntity.setPosition(faqDto.getPosition());
        faqEntity.setActive(faqDto.getIsActive());
        if (!CommonUtil.isNullOrEmpty(channelService)){
            List<FaqTranslationEntity> translationEntityList=new ArrayList<>();
            for (LocaleEntity code : channelService) {
                FaqTranslationEntity faqTranslationEntity=new FaqTranslationEntity();
                faqTranslationEntity.setQuestion(faqDto.getQuestion());
                faqTranslationEntity.setAnswer(faqDto.getAnswer());
                faqTranslationEntity.setLocale(code.getCode());
                faqTranslationEntity.setFaq(faqEntity);
                translationEntityList.add(faqTranslationEntity);
            }
            faqEntity.setFaqTranslation(translationEntityList);
        }
        return faqEntity;
    }

    public static FaqDto mapToDto(FaqEntity faqEntity, String locale) {
        FaqDto faqDto = new FaqDto();
        faqDto.setPosition(faqEntity.getPosition());
        faqDto.setIsActive(faqEntity.getActive());
        faqDto.setFaqId(faqEntity.getFaqId());

        Optional<FaqTranslationEntity> matchingTranslation = faqEntity.getFaqTranslation()
                .stream()
                .filter(faqTranslationEntity -> faqTranslationEntity.getLocale().equals(locale))
                .findFirst();

        matchingTranslation.ifPresent(faqTranslationEntity -> {
            faqDto.setQuestion(faqTranslationEntity.getQuestion());
            faqDto.setAnswer(faqTranslationEntity.getAnswer());
            faqDto.setLocale(faqTranslationEntity.getLocale());
        });

        return faqDto;
    }

    public static FaqEntity compareToEntity(FaqEntity faqEntity, FaqDto faqDto) {
        faqEntity.setPosition(faqDto.getPosition());
        faqEntity.setActive(faqDto.getIsActive());

        List<FaqTranslationEntity> faqTranslations = faqEntity.getFaqTranslation();
        for (FaqTranslationEntity faqTranslationEntity : faqTranslations) {
            if (faqTranslationEntity.getLocale().equalsIgnoreCase(faqDto.getLocale())) {
                faqTranslationEntity.setQuestion(faqDto.getQuestion());
                faqTranslationEntity.setAnswer(faqDto.getAnswer());
                faqTranslationEntity.setLocale(faqDto.getLocale());
                faqTranslationEntity.setFaq(faqEntity);
                break;
            }
        }
        return faqEntity;
    }

    public static Sort createSort(FaqDto faqDto) {
        List<Sort.Order> orders = new ArrayList<>();
        //Utils.addSortOrder(orders, "faqTranslation.question", faqDto.getQuestion());

        if (!CommonUtil.isNullOrEmpty(faqDto.getPosition())){
            if (faqDto.getPosition()==0){
                orders.add(Sort.Order.asc("position"));
            }
            if (faqDto.getPosition()==1){
                orders.add(Sort.Order.desc("position"));
            }
        }
        if (faqDto.getIsActive() != null) {
            if (faqDto.getIsActive()) {
                orders.add(Sort.Order.asc("active"));
            } else {
                orders.add(Sort.Order.desc("active"));
            }
        }

        //Utils.addSortOrder(orders, "faqTranslation.question", faqDto.getQuestion());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);

    }
}
