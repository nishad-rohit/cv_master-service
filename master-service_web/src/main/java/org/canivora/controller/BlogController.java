package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.dto.BlogDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.service.BlogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/blog")
@RestController
@Slf4j
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    @Operation(summary = "Add Blog", description = "Add Blog Details")
    public ResponseEntity<RequestWrapperDTO<BlogDto, BlogDto>> addBlog(@RequestBody BlogDto blogDto) {
        return new ResponseEntity<>(blogService.addBlog(blogDto), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get Blog By Id", description = "Get Blog By Id")
    public ResponseEntity<RequestWrapperDTO<String, List<BlogDto>>> getBlogById(
            @RequestParam(required = false) String blogId,
            @RequestParam("locale") String locale,
            @RequestParam(required = false) boolean isFeatured) {
        return new ResponseEntity<>(blogService.getBlogById(blogId, locale, isFeatured), HttpStatus.OK);
    }

    @DeleteMapping("/{blogId}")
    @Operation(summary = "Delete blog By Id", description = "Delete blog By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteBlogById(@PathVariable("blogId") String blogId) {
        return new ResponseEntity<>(blogService.deleteBlogById(blogId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update Blog", description = "update Blog Details")
    public ResponseEntity<RequestWrapperDTO<BlogDto, BlogDto>> updateBlog(@RequestBody BlogDto blogDto) {
        return new ResponseEntity<>(blogService.updateBlog(blogDto), HttpStatus.OK);
    }

    @PutMapping("/uploadABlogBannerAndThumbnail")
    @Operation(summary = "Update blog image and logo", description = "Update blog image")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadABlogBannerAndThumbnail(
            @RequestParam("blogId") String blogId,
            @RequestPart(value = "bannerImage", required = false) MultipartFile bannerImage,
            @RequestPart(value ="thumbnailImage", required = false) MultipartFile thumbnailImage){
        return new ResponseEntity<>(blogService.uploadABlogBannerAndThumbnail(blogId, bannerImage, thumbnailImage), HttpStatus.OK);
    }

    @GetMapping("/sortBlog")
    @Operation(summary = "sort blog", description = "sort blog")
    public ResponseEntity<RequestWrapperDTO<BlogDto, List<BlogDto>>> sortBlog(
            @RequestParam(required = false) String blogId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String locale,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) boolean isFeatured,
            @RequestParam(required = false) String metaTitle,
            @RequestParam(required = false) String blogCategoryId,
            @RequestParam int page,
            @RequestParam int size) {
        BlogDto blogDto = new BlogDto();
        blogDto.setBlogId(blogId);
        blogDto.setLocale(locale);
        blogDto.setAuthor(author);
        blogDto.setStatus(status);
        blogDto.setIsFeatured(isFeatured);
        blogDto.setMetaTitle(metaTitle);
        blogDto.setTitle(title);
        blogDto.setBlogCategoryId(blogCategoryId);
        return new ResponseEntity<>(blogService.sortBlog(blogDto, page, size), HttpStatus.OK);
    }

    @GetMapping("/searchBlog/{blogQuery}/{page}/{size}")
    @Operation(summary = "Get All blog list", description = "Get all blog List")
    public ResponseEntity<RequestWrapperDTO<String, List<BlogDto>>> searchChannel(
            @RequestParam(required = false) String blogId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String locale,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) boolean isFeatured,
            @RequestParam(required = false) String metaTitle,
            @RequestParam(required = false) String blogCategoryId,
            @PathVariable("blogQuery") String blogQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
        BlogDto blogDto = new BlogDto();
        blogDto.setBlogId(blogId);
        blogDto.setBlogCategoryId(blogCategoryId);
        blogDto.setLocale(locale);
        blogDto.setAuthor(author);
        blogDto.setStatus(status);
        blogDto.setIsFeatured(isFeatured);
        blogDto.setMetaTitle(metaTitle);
        blogDto.setTitle(title);
        return new ResponseEntity<>(blogService.searchChannel(blogQuery, blogDto, page, size), HttpStatus.OK);
    }

    @DeleteMapping("/deleteBannerImageOrThumbnailImage/{blogId}/{isBannerImage}")
    @Operation(summary = "Delete channel images By Id", description = "Delete channel images By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteBannerImageOrThumbnailImage(@PathVariable("blogId") String blogId,
            @PathVariable("isBannerImage") Boolean isBannerImage) {
        return new ResponseEntity<>(blogService.deleteBannerImageOrThumbnailImage(blogId, isBannerImage), HttpStatus.OK);
    }




}
