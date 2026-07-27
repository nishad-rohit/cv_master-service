package org.canivora.service;

import org.canivora.dto.FaqDto;
import org.canivora.dto.RequestWrapperDTO;
import javax.validation.Valid;
import java.util.List;

public interface FaqService {
    RequestWrapperDTO<FaqDto, FaqDto> addFaq(FaqDto faqDto);
    RequestWrapperDTO<Object, List<FaqDto>> getAllFaq(int page, int size, String locale);
    RequestWrapperDTO<String, FaqDto> getFaqById(@Valid String faqId, String locale);
    RequestWrapperDTO<FaqDto, FaqDto> updateFaq(FaqDto faqDto);
    RequestWrapperDTO<String, Object> deleteUFaqById(@Valid String faqId);
    RequestWrapperDTO<String, List<FaqDto>> searchFaq(String faqQuery, FaqDto faqDto, Integer page, Integer size);
    RequestWrapperDTO<String, List<FaqDto>> sortFaq(FaqDto faqDto, int page, int size);
}
