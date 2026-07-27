package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.canivora.dto.BlogCategoryDto;
import org.canivora.dto.BlogCategoryDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;
import org.canivora.service.BlogCategoryService;
import org.canivora.service.BlogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequestMapping(value = "/api/v1/blog-category")
@RestController
@Slf4j
@RequiredArgsConstructor
public class BlogCategoryController {
    private final BlogCategoryService blogService;

    @PostMapping
    @Operation(summary = "Add blog-Category", description = "Add blog-Category Details")
    public ResponseEntity<RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto>> addBlog(@RequestBody BlogCategoryDto blogCategoryDto) {
        return new ResponseEntity<>(blogService.addBlogCategory(blogCategoryDto), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get blog-Category By Id", description = "Get blog-Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, BlogCategoryDto>> getBlogById(
            @RequestParam(required = false) String blogCategoryId) {
        return new ResponseEntity<>(blogService.getBlogCategoryById(blogCategoryId), HttpStatus.OK);
    }

    @DeleteMapping("/{blogCategoryId}")
    @Operation(summary = "Delete blog-Category By Id", description = "Delete blog-Category By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteBlogById(@PathVariable("blogCategoryId") String blogCategoryId) {
        return new ResponseEntity<>(blogService.deleteBlogCategoryById(blogCategoryId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update blog-Category", description = "update blog-Category Details")
    public ResponseEntity<RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto>> updateBlog(@RequestBody BlogCategoryDto blogCategoryDto) {
        return new ResponseEntity<>(blogService.updateBlogCategory(blogCategoryDto), HttpStatus.OK);
    }

    @PutMapping("/uploadBlogCategoryImage")
    @Operation(summary = "Update blog-Category image and logo", description = "Update blog-Category image")
    public ResponseEntity<RequestWrapperDTO<String, Object>> uploadBlogCategoryImage(
            @RequestParam("blogCategoryId") String blogCategoryId,
            @RequestPart(value = "image", required = false) MultipartFile image ){
        return new ResponseEntity<>(blogService.uploadBlogCategoryImage(blogCategoryId, image), HttpStatus.OK);
    }

    @GetMapping("/sortBlog")
    @Operation(summary = "sort blog", description = "sort blog")
    public ResponseEntity<RequestWrapperDTO<BlogCategoryDto, List<BlogCategoryDto>>> sortBlog(
            @RequestParam(required = false) String blogCategoryId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Status status,
            @RequestParam int page,
            @RequestParam int size) {
        BlogCategoryDto blogCategoryDto = new BlogCategoryDto();
        blogCategoryDto.setBlogCategoryId(blogCategoryId);
        blogCategoryDto.setStatus(status);
        blogCategoryDto.setTitle(title);
        return new ResponseEntity<>(blogService.sortBlog(blogCategoryDto, page, size), HttpStatus.OK);
    }

    @GetMapping("/searchBlog/{blogQuery}/{page}/{size}")
    @Operation(summary = "Get All blog list", description = "Get all blog List")
    public ResponseEntity<RequestWrapperDTO<String, List<BlogCategoryDto>>> searchChannel(
            @RequestParam(required = false) String blogCategoryId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Status status,
            @PathVariable("blogQuery") String blogQuery,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
        BlogCategoryDto blogCategoryDto = new BlogCategoryDto();
        blogCategoryDto.setBlogCategoryId(blogCategoryId);
        blogCategoryDto.setStatus(status);
        blogCategoryDto.setTitle(title);
        return new ResponseEntity<>(blogService.searchBlogCategory(blogQuery, blogCategoryDto, page, size), HttpStatus.OK);
    }

    @DeleteMapping("/deleteImage/{blogCategoryId}")
    @Operation(summary = "Delete blog-Category images By Id", description = "Delete blog-Category images By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteImage(@PathVariable("blogCategoryId") String blogCategoryId) {
        return new ResponseEntity<>(blogService.deleteImage(blogCategoryId), HttpStatus.OK);
    }
    @GetMapping("/getAllBlogCategory")
    @Operation(summary = "Get All blog list", description = "Get all blog List")
    public ResponseEntity<RequestWrapperDTO<Object, List<BlogCategoryDto>>> getAllBlogCategory(){
         return new ResponseEntity<>(blogService.allBlogCategory(), HttpStatus.OK);

    }




}
