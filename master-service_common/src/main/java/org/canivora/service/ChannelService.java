package org.canivora.service;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;
@Validated
public interface ChannelService {
    RequestWrapperDTO<ChannelDto, ChannelDto> addChannel(ChannelDto channelDto);
    RequestWrapperDTO<String, ChannelDto> getChannelById(String channelId);
    RequestWrapperDTO<ChannelDto, ChannelDto> updateChannel(ChannelDto channelDto);
    RequestWrapperDTO<Object, List<ChannelDto>> getAllChannel();
    RequestWrapperDTO<String, Object> deleteChannel(String channelId);
    RequestWrapperDTO<String, Object> uploadChannelLogo(String channelId, MultipartFile localeImage, MultipartFile faviconImage);
    RequestWrapperDTO<String, Object> deleteChannelFaviconOrLogo(String channelId, Boolean isLogo);
    RequestWrapperDTO<String, ChannelDto> getDefaultChannel();
    RequestWrapperDTO<String, List<ChannelDto>> searchChannel(String channelQuery, ChannelDto channelDto, Integer page, Integer size);
    RequestWrapperDTO<Object, List<ChannelDto>> getAllChannelInPagination(Integer page, Integer size);
    RequestWrapperDTO<ChannelDto, List<ChannelDto>> sortChannel(ChannelDto channelDto);
}
