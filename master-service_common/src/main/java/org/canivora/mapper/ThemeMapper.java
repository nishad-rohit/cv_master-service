package org.canivora.mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.canivora.dto.ThemeDto;
import org.canivora.dto.ThemeFooterDto;
import org.canivora.dto.ThemeValueDto;
import org.canivora.dto.product.ProductDto;
import org.canivora.entity.ThemeEntity;
import org.canivora.entity.ThemeFooterEntity;
import org.canivora.entity.ThemeKeyValueEntity;
import org.canivora.enums.Error;
import org.canivora.enums.ThemeFooterType;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.repository.ThemeFooterRepository;
import org.canivora.repository.ThemeFooterValueRepository;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ThemeMapper {
	
	private static ThemeFooterRepository themeFooterRepository;
	
	@Autowired
    public ThemeMapper(ThemeFooterRepository themeFooterRepository) {
		ThemeMapper.themeFooterRepository = themeFooterRepository;
    }
	
    public static ThemeEntity mapToEntity(ThemeDto themeDto) {
        ThemeEntity themeEntity=new ThemeEntity();
        themeEntity.setTitle(themeDto.getTitle());
        themeEntity.setSubTitle(themeDto.getSubtitle());
        themeEntity.setChannelId(themeDto.getChannelId());
        themeEntity.setName(themeDto.getThemeName());
        themeEntity.setSortOrder(themeDto.getSortOrder());
        themeEntity.setType(themeDto.getType());
        themeEntity.setStatus(themeDto.getStatus());
        themeEntity.setThemeFooter(mapTOThemeFooter(themeEntity, themeDto));
        return themeEntity;
    }
    private static List<ThemeFooterEntity> mapTOThemeFooter(ThemeEntity themeEntity, ThemeDto themeDto){
         if (!CommonUtil.isNullOrEmpty(themeDto.getFooterLinks())){
          return  themeDto.getFooterLinks().stream().map(themeFooterDto -> {
                ThemeFooterEntity themeFooterEntity=new ThemeFooterEntity();
                themeFooterEntity.setColumn(themeFooterDto.getColumn());
                themeFooterEntity.setSort(themeFooterDto.getSort());
                themeFooterEntity.setTheme(themeEntity);
               themeFooterEntity.setLimit(themeFooterDto.getLimit());
               themeFooterEntity.setContent(themeFooterDto.getContent());
               if (CommonUtil.isNullOrEmpty(themeFooterDto.getFooterId()) && !CommonUtil.isNullOrEmpty(themeFooterDto.getTitle()))
               {
	                ThemeFooterEntity record = themeFooterRepository.findByTitleAndThemeThemeId(themeFooterDto.getTitle(),
	             		   themeEntity.getThemeId());
	                if (!CommonUtil.isNullOrEmpty(record)) {
	             	   throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
	                }
               }
               themeFooterEntity.setTitle(themeFooterDto.getTitle());
                themeFooterEntity.setUrl(themeFooterDto.getUrl());
                  themeFooterEntity.setKey(themeFooterDto.getKey());
                  themeFooterEntity.setValue(themeFooterDto.getValue());
                  themeFooterEntity.setIcon(themeFooterDto.getIcon());
                  themeFooterEntity.setCategoryId(themeFooterDto.getCategoryId());
                  themeFooterEntity.setThemeFooterName(themeFooterDto.getThemeFooterName());
                  themeFooterEntity.setDescription(themeFooterDto.getDescription());
                  try {
                      ObjectMapper objectMapper = new ObjectMapper();
                      String jsonString = objectMapper.writeValueAsString(themeFooterDto.getImagePath());
                      themeFooterEntity.setImagePath(jsonString);
                  } catch (Exception e) {
                      e.printStackTrace();
                  }
                  themeFooterEntity.setLocale(themeDto.getLocale());
                  if (!CommonUtil.isNullOrEmpty(themeFooterDto.getKeyValue())){
                      List<ThemeKeyValueEntity> mapTOThemeFooter= mapTOThemeFooter(themeFooterEntity, themeFooterDto.getKeyValue());
                      themeFooterEntity.setThemeKeyValue(mapTOThemeFooter);
                  }
                return themeFooterEntity;
                    }
            ).collect(Collectors.toList());
        }
        return null;
    }
    private static List<ThemeKeyValueEntity> mapTOThemeFooter(ThemeFooterEntity themeFooterEntity, List<ThemeValueDto> themeDto){
        if (!CommonUtil.isNullOrEmpty(themeDto)){
            return  themeDto.stream().map(themeFooterDto -> {
                ThemeKeyValueEntity themeKeyValueEntity=new ThemeKeyValueEntity();
                themeKeyValueEntity.setThemeFooter(themeFooterEntity);
                themeKeyValueEntity.setKey(themeFooterDto.getKey());
                themeKeyValueEntity.setValue(themeFooterDto.getValue());
                         return themeKeyValueEntity;
                    }
            ).collect(Collectors.toList());
        }
        return null;
    }
/*    public static List<HomeBrandsEntity> mapToHomeBrandsEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        return themeDto.getHomeBrands().stream().map( footerContentDto-> {
            HomeBrandsEntity footerContent=new HomeBrandsEntity();
             footerContent.setPosition(footerContentDto.getPosition());
         //    footerContent.setTheme(themeEntity);
            return footerContent;
        }).collect(Collectors.toList());
    }
    public static List<FooterContentEntity> mapToFooterContentEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        return themeDto.getFooterContent().stream().map( footerContentDto-> {
            FooterContentEntity footerContent=new FooterContentEntity();
            footerContent.setPageLinks(footerContentDto.getPageLinks());
            footerContent.setPosition(footerContentDto.getPosition());
            footerContent.setTitle(footerContentDto.getTitle());
        //    footerContent.setTheme(themeEntity);
            return footerContent;
        }).collect(Collectors.toList());
    }

    public static List<FooterPolicyContentEntity> mapToFooterPolicyContentEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        return themeDto.getFooterPolicyContent().stream().map(footerPolicyContentDto -> {
            FooterPolicyContentEntity footerPolicyContent=new FooterPolicyContentEntity();
            footerPolicyContent.setDescription(footerPolicyContentDto.getDescription());
            footerPolicyContent.setPosition(footerPolicyContentDto.getPosition());
            footerPolicyContent.setTitle(footerPolicyContentDto.getTitle());
       //     footerPolicyContent.setTheme(themeEntity);
             return footerPolicyContent;
        }).collect(Collectors.toList());
    }

    public static List<HomeSpecificationCardEntity> mapToHomeSpecificationCardEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        return themeDto.getHomeSpecificationCard().stream().map(homeSpecificationCardDto -> {
            HomeSpecificationCardEntity homeSpecificationCard=new HomeSpecificationCardEntity();
            homeSpecificationCard.setContent(homeSpecificationCardDto.getContent());
            homeSpecificationCard.setPosition(homeSpecificationCardDto.getPosition());
            homeSpecificationCard.setTitle(homeSpecificationCardDto.getTitle());
      //      homeSpecificationCard.setTheme(themeEntity);
            return homeSpecificationCard;
        }).collect(Collectors.toList());
    }

    public static HomeCategoryContentEntity mapToHomeCategoryContentEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        HomeCategoryContentEntity homeCategoryContentEntity=new HomeCategoryContentEntity();
        homeCategoryContentEntity.setCategoryContent(themeDto.getHomeCategoryContent().getCategoryContent());
     //   homeCategoryContentEntity.setTheme(themeEntity);
        homeCategoryContentEntity.setDescription(themeDto.getHomeCategoryContent().getDescription());
        homeCategoryContentEntity.setTitle(themeDto.getHomeCategoryContent().getTitle());
         return homeCategoryContentEntity;
    }

    public static HomePageFirstBlockEntity mapToHomePageFirstBlockEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        HomePageFirstBlockEntity homePageFirstBlock=new HomePageFirstBlockEntity();
        homePageFirstBlock.setDescription(themeDto.getHomePageFirstBlock().getDescription());
    //    homePageFirstBlock.setTheme(themeEntity);
        homePageFirstBlock.setTitle(themeDto.getHomePageFirstBlock().getTitle());
        homePageFirstBlock.setContentDisplay(themeDto.getHomePageFirstBlock().getContentDisplay());
         return homePageFirstBlock;
    }

    public static HomePageSecondBlockEntity mapToHomePageSecondBlockEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        HomePageSecondBlockEntity homePageSecondBlock=new HomePageSecondBlockEntity();
        homePageSecondBlock.setDescription(themeDto.getHomePageSecondBlock().getDescription());
      //  homePageSecondBlock.setTheme(themeEntity);
        homePageSecondBlock.setTitle(themeDto.getHomePageSecondBlock().getTitle());
        homePageSecondBlock.setContentDisplay(themeDto.getHomePageSecondBlock().getContentDisplay());
        return homePageSecondBlock;
    }
    public static AboutHomeEntity mapToAboutHomeEntity(ThemeDto themeDto, ThemeEntity themeEntity) {
        AboutHomeEntity aboutHome=new AboutHomeEntity();
        aboutHome.setLongDescription(themeDto.getAboutHome().getLongDescription());
        aboutHome.setShortDescription(themeDto.getAboutHome().getShortDescription());
     //   aboutHome.setTheme(themeEntity);
        aboutHome.setTitle(themeDto.getAboutHome().getTitle());
         return aboutHome;
    }*/
    public static ThemeDto mapToThemeDto(ThemeEntity themeEntity, String locale, List<ProductDto> filterProductList) {
        ThemeDto themeDto=new ThemeDto();
        themeDto.setChannelId(themeEntity.getChannelId());
        themeDto.setThemeId(themeEntity.getThemeId());
        themeDto.setThemeName(themeEntity.getName());
        themeDto.setType(themeEntity.getType());
        themeDto.setSortOrder(themeEntity.getSortOrder());
        themeDto.setStatus(themeEntity.getStatus());
        themeDto.setLocale(locale);
        themeDto.setTitle(themeEntity.getTitle());
        themeDto.setSubtitle(themeEntity.getSubTitle());
        themeDto.setProductDtoList(filterProductList);
        if (!CommonUtil.isNullOrEmpty(themeEntity.getThemeFooter())){
            themeDto.setFooterLinks(
                    themeEntity.getThemeFooter().stream()
                    .filter(e -> locale!=null && e.getLocale().equalsIgnoreCase(locale))
                    .map(themeFooterEntity ->{
                        ThemeFooterDto dto=new ThemeFooterDto();
                        dto.setFooterId(themeFooterEntity.getFooterId());
                        dto.setColumn(themeFooterEntity.getColumn());
                        dto.setSort(themeFooterEntity.getSort());
                        dto.setTitle(themeFooterEntity.getTitle());
                        dto.setUrl(themeFooterEntity.getUrl());
                        dto.setLimit(themeFooterEntity.getLimit());
                        dto.setValue(themeFooterEntity.getValue());
                        dto.setKey(themeFooterEntity.getKey());
                        dto.setIcon(themeFooterEntity.getIcon());
                        dto.setCategoryId(themeFooterEntity.getCategoryId());
                        dto.setThemeFooterName(themeFooterEntity.getThemeFooterName());
                        dto.setDescription(themeFooterEntity.getDescription());
                        dto.setContent(themeFooterEntity.getContent());
                        if (themeFooterEntity.getImagePath()!=null) {
                        try {
                            ObjectMapper objectMapper = new ObjectMapper();
                            List<String> stringList = objectMapper.readValue(themeFooterEntity.getImagePath(), new TypeReference<List<String>>() {});
                            dto.setImagePath(stringList);
                        } catch (Exception e) {
                            log.error("Image path empty!!");
                        }
                        }
                        
                        if (!CommonUtil.isNullOrEmpty(themeFooterEntity.getThemeKeyValue())){
                            dto.setKeyValue(
                                    themeFooterEntity.getThemeKeyValue().stream().map(themeKeyValueEntity -> {
                                        ThemeValueDto themeValueDto=new ThemeValueDto();
                                        themeValueDto.setKey(themeKeyValueEntity.getKey());
                                        themeValueDto.setValue(themeKeyValueEntity.getValue());
                                        themeValueDto.setFooterValueId(themeKeyValueEntity.getFooterValueId());
                                        return themeValueDto;
                                    }).collect(Collectors.toList())
                            );
                        }
                        return dto;
                    }).collect(Collectors.toList())
            );
        }
        /*
        if (!CommonUtil.isNullOrEmpty(themeEntity.getAboutHome())) {
            themeDto.setAboutHome(mapToAboutHomeEntity(themeEntity.getAboutHome()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getHomeCategoryContent())) {
            themeDto.setHomeCategoryContent(mapToHomeCategoryContentDto(themeEntity.getHomeCategoryContent()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getHomePageFirstBlock())) {
            themeDto.setHomePageFirstBlock(mapToHomePageFirstBlockDto(themeEntity.getHomePageFirstBlock()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getHomePageSecondBlock())) {
            themeDto.setHomePageSecondBlock(mapToHomePageSecondBlockDto(themeEntity.getHomePageSecondBlock()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getFooterContent())) {
            themeDto.setFooterContent(themeEntity.getFooterContent().stream().map(ThemeMapper::mapToFooterContentDto).collect(Collectors.toList()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getFooterPolicyContent())) {
            themeDto.setFooterPolicyContent(themeEntity.getFooterPolicyContent().stream().map(ThemeMapper::mapToFooterPolicyContentDto).
                    collect(Collectors.toList()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getHomeSpecificationCard())) {
            themeDto.setHomeSpecificationCard(themeEntity.getHomeSpecificationCard().stream().map(ThemeMapper::mapToHomeSpecificationCardDto)
                    .collect(Collectors.toList()));
        }
        if (!CommonUtil.isNullOrEmpty(themeEntity.getHomeBrands())) {
            themeDto.setHomeBrands(themeEntity.getHomeBrands().stream().map(ThemeMapper::mapToHomeBrandDto).collect(Collectors.toList()));
        }
        */
        return themeDto;
    }
/*
    public static AboutHomeDto mapToAboutHomeEntity(AboutHomeEntity aboutHomeEntity) {
        AboutHomeDto aboutHome=new AboutHomeDto();
        aboutHome.setAboutHomeId(aboutHomeEntity.getAboutHomeId());
        aboutHome.setLongDescription(aboutHomeEntity.getLongDescription());
        aboutHome.setShortDescription(aboutHomeEntity.getShortDescription());
        aboutHome.setTitle(aboutHomeEntity.getTitle());
        if (!CommonUtil.isNullOrEmpty(aboutHomeEntity.getImagePath())){
            aboutHome.setImage(aboutHomeEntity.getImagePath());
        }
           return aboutHome;
    }
    public static HomeCategoryContentDto mapToHomeCategoryContentDto(HomeCategoryContentEntity homeCategoryContent) {
        HomeCategoryContentDto homeCategoryContentDto=new HomeCategoryContentDto();
        homeCategoryContentDto.setHomeContentId(homeCategoryContent.getHomeContentId());
        homeCategoryContentDto.setCategoryContent(homeCategoryContent.getCategoryContent());
         homeCategoryContentDto.setDescription(homeCategoryContent.getDescription());
        homeCategoryContentDto.setTitle(homeCategoryContent.getTitle());
        return homeCategoryContentDto;
    }

    public static HomePageFirstBlockDto mapToHomePageFirstBlockDto(HomePageFirstBlockEntity homePageFirstBlock) {
        HomePageFirstBlockDto homePageFirstBlockDto=new HomePageFirstBlockDto();
        homePageFirstBlockDto.setBlockFirstId(homePageFirstBlock.getBlockFirstId());
        homePageFirstBlockDto.setDescription(homePageFirstBlock.getDescription());
         homePageFirstBlockDto.setTitle(homePageFirstBlock.getTitle());
        homePageFirstBlockDto.setContentDisplay(homePageFirstBlock.getContentDisplay());
         return homePageFirstBlockDto;
    }

    public static HomePageSecondBlockDto mapToHomePageSecondBlockDto(HomePageSecondBlockEntity homePageFirstBlock) {
        HomePageSecondBlockDto homePageSecondBlockDto=new HomePageSecondBlockDto();
        homePageSecondBlockDto.setBlockSecondId(homePageFirstBlock.getBlockSecondId());
        homePageSecondBlockDto.setDescription(homePageFirstBlock.getDescription());
        homePageSecondBlockDto.setTitle(homePageFirstBlock.getTitle());
        homePageSecondBlockDto.setContentDisplay(homePageFirstBlock.getContentDisplay());
        return homePageSecondBlockDto;
    }

    public static FooterContentDto mapToFooterContentDto(FooterContentEntity footerContentEntity) {
        FooterContentDto footerContent=new FooterContentDto();
            footerContent.setFooterContentId(footerContentEntity.getFooterContentId());
            footerContent.setPageLinks(footerContentEntity.getPageLinks());
            footerContent.setPosition(footerContentEntity.getPosition());
            footerContent.setTitle(footerContentEntity.getTitle());
             return footerContent;

    }

    public static FooterPolicyContentDto mapToFooterPolicyContentDto(FooterPolicyContentEntity footerPolicyContentEntity) {
             FooterPolicyContentDto footerPolicyContent=new FooterPolicyContentDto();
            footerPolicyContent.setPolicyContentId(footerPolicyContentEntity.getPolicyContentId());
            footerPolicyContent.setDescription(footerPolicyContentEntity.getDescription());
            footerPolicyContent.setPosition(footerPolicyContentEntity.getPosition());
            footerPolicyContent.setTitle(footerPolicyContentEntity.getTitle());
             return footerPolicyContent;
     }

    public static HomeSpecificationCardDto mapToHomeSpecificationCardDto(HomeSpecificationCardEntity homeSpecificationCardEntity) {
        HomeSpecificationCardDto homeSpecificationCard=new HomeSpecificationCardDto();
            homeSpecificationCard.setSpecificationId(homeSpecificationCardEntity.getSpecificationId());
            homeSpecificationCard.setContent(homeSpecificationCardEntity.getContent());
            homeSpecificationCard.setPosition(homeSpecificationCardEntity.getPosition());
            homeSpecificationCard.setTitle(homeSpecificationCardEntity.getTitle());
            if (!CommonUtil.isNullOrEmpty(homeSpecificationCardEntity.getImagePath())){
                homeSpecificationCard.setImage(homeSpecificationCardEntity.getImagePath());
            }
        return homeSpecificationCard;
    }
    public static HomeBrandDto mapToHomeBrandDto(HomeBrandsEntity homeBrandsEntity) {
        HomeBrandDto homeBrandDto=new HomeBrandDto();
         homeBrandDto.setHomeBrandId(homeBrandsEntity.getHomeBrandId());
        homeBrandDto.setPosition(homeBrandsEntity.getPosition());
        if (!CommonUtil.isNullOrEmpty(homeBrandsEntity.getImagePath())) {
            homeBrandDto.setImages(homeBrandsEntity.getImagePath());
        }
        return homeBrandDto;
    }*/

    public static ThemeDto mapToThemeDtoList(ThemeEntity themeEntity, String locale){
        ThemeDto themeDto=new ThemeDto();
        themeDto.setThemeId(themeEntity.getThemeId());
        themeDto.setThemeName(themeEntity.getName());
        themeDto.setChannelId(themeEntity.getChannelId());
        themeDto.setStatus(themeEntity.getStatus());
        themeDto.setSortOrder(themeEntity.getSortOrder());
        themeDto.setType(themeEntity.getType());
        themeDto.setTitle(themeEntity.getTitle());
        themeDto.setSubtitle(themeEntity.getSubTitle());
        themeEntity.getThemeFooter().stream().forEach(e -> 
        {
        	if (e.getLocale().equalsIgnoreCase(locale))
        	{
        		themeDto.setLocale(e.getLocale());
        	}
        });
        return themeDto;
    }

    private static List<ThemeFooterEntity> updateToThemeFooter(ThemeEntity themeEntity, ThemeDto themeDto,
            ThemeFooterValueRepository themeFooterValueRepository) {

        // Fetch existing footer records
        List<ThemeFooterEntity> existingFooters = themeFooterRepository.findByThemeThemeIdAndLocale(
                themeEntity.getThemeId(), themeDto.getLocale());

        // Check for null or empty footer links in DTO or existing footer
        if (CommonUtil.isNullOrEmpty(themeDto.getFooterLinks()) || CommonUtil.isNullOrEmpty(existingFooters)) {
            return mapTOThemeFooter(themeEntity, themeDto);
        }

        // Process and update each footer link
        return themeDto.getFooterLinks().stream().map(themeFooterDto -> {
            ThemeFooterEntity footerEntity = existingFooters.stream()
                    .filter(f -> f.getFooterId().equals(themeFooterDto.getFooterId()))
                    .findFirst()
                    .orElse(new ThemeFooterEntity()); // Create a new entity if not found

            // Process key-value pairs
            if (!CommonUtils.isNullOrEmpty(themeFooterDto.getKeyValue())) {
                List<ThemeKeyValueEntity> combinedList = themeFooterDto.getKeyValue().stream().map(m -> {
                    ThemeKeyValueEntity existingRecord = themeFooterValueRepository.findByThemeFooterFooterIdAndKey(
                            themeFooterDto.getFooterId(), m.getKey());

                    if (existingRecord != null) {
                        existingRecord.setValue(m.getValue());
                        return existingRecord;
                    } else {
                        return new ThemeKeyValueEntity(null, m.getKey(), m.getValue(), footerEntity);
                    }
                }).collect(Collectors.toList());
                footerEntity.setThemeKeyValue(combinedList);
            }

            // Update footer entity fields
            footerEntity.setColumn(themeFooterDto.getColumn());
            footerEntity.setSort(themeFooterDto.getSort());
            footerEntity.setTheme(themeEntity);
            footerEntity.setLimit(themeFooterDto.getLimit());
            footerEntity.setTitle(themeFooterDto.getTitle());
            footerEntity.setUrl(themeFooterDto.getUrl());
            footerEntity.setKey(themeFooterDto.getKey());
            footerEntity.setValue(themeFooterDto.getValue());
            footerEntity.setIcon(themeFooterDto.getIcon());
            footerEntity.setCategoryId(themeFooterDto.getCategoryId());
            footerEntity.setThemeFooterName(themeFooterDto.getThemeFooterName());
            footerEntity.setDescription(themeFooterDto.getDescription());
            footerEntity.setContent(themeFooterDto.getContent());
            if (CommonUtil.isNullOrEmpty(footerEntity.getLocale()))
            {
            	footerEntity.setLocale(themeDto.getLocale());
            }
            
            if (!themeEntity.getType().equals(ThemeFooterType.FOOTER_LINKS) 
            		&& !CommonUtil.isNullOrEmpty(themeFooterDto.getTitle())) {
                ThemeFooterEntity duplicateRecord = themeFooterRepository.findByTitleAndThemeThemeId(themeFooterDto.getTitle(),
                        themeEntity.getThemeId());

                if (duplicateRecord != null && (themeFooterDto.getFooterId() == null ||
                        !duplicateRecord.getFooterId().equals(themeFooterDto.getFooterId()))) {
                    throw new DuplicateRecordException(Error.ERROR_THEME_TITLE.getDescription());
                }
            }


            // Handle JSON conversion for imagePath
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                String jsonString = objectMapper.writeValueAsString(themeFooterDto.getImagePath());
                footerEntity.setImagePath(jsonString);
            } catch (Exception e) {
                throw new RuntimeException("Error processing imagePath JSON", e);
            }

            return footerEntity;
        }).collect(Collectors.toList());
    }


    public static ThemeEntity compareToEntity(ThemeEntity existThemeEntity, ThemeDto themeDto,
            ThemeFooterValueRepository themeFooterValueRepository) {

        existThemeEntity.setName(themeDto.getThemeName());
        existThemeEntity.setSortOrder(themeDto.getSortOrder());
        existThemeEntity.setType(themeDto.getType());
        existThemeEntity.setStatus(themeDto.getStatus());
        existThemeEntity.setTitle(themeDto.getTitle());
        existThemeEntity.setSubTitle(themeDto.getSubtitle());
        existThemeEntity.setThemeFooter(updateToThemeFooter(existThemeEntity, themeDto, themeFooterValueRepository));
         return existThemeEntity;
    }
	public static Sort createSort(ThemeDto themeDto) {
    	List<Sort.Order> orders = new ArrayList<>();

		 // Sort by themeId (ASC or DESC)
		 if (!CommonUtil.isNullOrEmpty(themeDto.getThemeId())) {
		     if (themeDto.getThemeId().equals("ASC")) {
		         orders.add(Sort.Order.asc("themeId"));
		     }
		     if (themeDto.getThemeId().equals("DESC")) {
		         orders.add(Sort.Order.desc("themeId"));
		     }
		 }
		
		 // Sort by channelId (ASC or DESC)
		 if (!CommonUtil.isNullOrEmpty(themeDto.getChannelId())) {
		     if (themeDto.getChannelId().equals("ASC")) {
		         orders.add(Sort.Order.asc("channelId"));
		     }
		     if (themeDto.getChannelId().equals("DESC")) {
		         orders.add(Sort.Order.desc("channelId"));
		     }
		 }
		
		 // Sort by type (ASC or DESC)
		 if (themeDto.getSortType() != null) {
		     if (themeDto.getSortType().equals("ASC")) {
		         orders.add(Sort.Order.asc("type"));
		     }
		     if (themeDto.getSortType().equals("DESC")) {
		         orders.add(Sort.Order.desc("type"));
		     }
		 }
		
		 // Sort by themeName (ASC or DESC)
		 if (!CommonUtil.isNullOrEmpty(themeDto.getThemeName())) {
		     if (themeDto.getThemeName().equals("ASC")) {
		         orders.add(Sort.Order.asc("name"));
		     }
		     if (themeDto.getThemeName().equals("DESC")) {
		         orders.add(Sort.Order.desc("name"));
		     }
		 }
		
		 // Sort by sortOrder (ASC or DESC)
		 if (!CommonUtil.isNullOrEmpty(themeDto.getOrder())) {
		     if (themeDto.getOrder().equals("ASC")) {
		         orders.add(Sort.Order.asc("sortOrder"));
		     }
		     if (themeDto.getOrder().equals("DESC")) {
		         orders.add(Sort.Order.desc("sortOrder"));
		     }
		 }
		 
		// Sort by statusOrder (ASC or DESC)
		 if (!CommonUtil.isNullOrEmpty(themeDto.getStatusOrder())) {
		     if (themeDto.getStatusOrder().equals("ASC")) {
		         orders.add(Sort.Order.asc("status"));
		     }
		     if (themeDto.getStatusOrder().equals("DESC")) {
		         orders.add(Sort.Order.desc("status"));
		     }
		 }
		
		 // Return the sorted orders, or unsorted if no conditions are met
		 return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
		}
	
	public static Comparator<ThemeDto> getComparator(Sort sort) {
		 if (sort.isUnsorted()) {
		        return Comparator.comparing(ThemeDto::getThemeId); // Default sorting
		    }

	    // Extract the field to sort by and direction
	    Sort.Order order = sort.iterator().next(); // Assumes single field sorting
	    String property = order.getProperty();
	    boolean isDescending = order.isDescending();

	    // Comparator based on the property
	    Comparator<ThemeDto> comparator;
	    switch (property.toLowerCase()) {
	        case "themeid":
	            comparator = Comparator.comparing(ThemeDto::getThemeId);
	            break;
	        case "themename":
	            comparator = Comparator.comparing(ThemeDto::getThemeName);
	            break;
	        case "sortorder":
	            comparator = Comparator.comparing(ThemeDto::getSortOrder);
	            break;
	        default:
	            throw new IllegalArgumentException("Invalid sort property: " + property);
	    }

	    return isDescending ? comparator.reversed() : comparator;
	}

	
}