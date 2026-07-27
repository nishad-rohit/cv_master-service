package org.canivora.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.canivora.exception.MasterCheckedBusinessException;
import org.canivora.service.FeatureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.*;
import org.canivora.dto.FeatureDto;
import org.canivora.dto.FeatureHierarchyDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(value = "/api/v1/features")
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RequiredArgsConstructor
public class FeatureController {
    private final FeatureService featureService;
     @PostMapping
    @Operation(summary = "Add  Feature", description = "Add  Feature")
    public ResponseEntity<RequestWrapperDTO<FeatureDto, List<FeatureDto>>> addFeature(
            @RequestBody FeatureDto feature) throws MasterCheckedBusinessException {
        return new ResponseEntity<>(featureService.addFeature(feature), HttpStatus.OK);
    }
    @GetMapping(value = {"", "/{page}/{size}"})
    @Operation(summary = "Get All Features", description = "Get All Features")
    public ResponseEntity<RequestWrapperDTO<Object, List<FeatureDto>>> getAllFeatures(
            @PathVariable(name = "page", required = false) @Nullable Integer page,
            @PathVariable(name = "size", required = false) @Nullable Integer size) {
        return new ResponseEntity<>(featureService.getAllFeatures(page, size), HttpStatus.OK);
    }

    @GetMapping("/{featureId}")
    @Operation(summary = "Get  Feature By Id", description = "Get  Feature By Id")
    public ResponseEntity<RequestWrapperDTO<String, List<FeatureDto>>> getFeatureById(
            @PathVariable("featureId") String featureId) {
        return new ResponseEntity<>(featureService.getFeatureById(featureId), HttpStatus.OK);
    }
    @PostMapping("/getByIds")
    @Operation(summary = "Get Features By Ids", description = "Get Feature By Ids")
    public ResponseEntity<RequestWrapperDTO<Object, List<FeatureDto>>> getFeaturesByIds(@RequestParam Set<String> featureIds) {
        return new ResponseEntity<>(featureService.getFeaturesByIds(featureIds), HttpStatus.OK);
    }

    @GetMapping("/findFeatureByFeatureId/{featureId}")
    @Operation(summary = "Get Features By Ids", description = "Get Feature By Ids")
    public ResponseEntity<RequestWrapperDTO<String, FeatureDto>> findFeatureByFeatureId(
            @PathVariable("featureId") String featureId) {
        return new ResponseEntity<>(featureService.findFeatureByFeatureId(featureId), HttpStatus.OK);
    }

    @PostMapping("/list")
    @Operation(summary = "Add List Of Feature", description = "Add List Of Feature")
    public ResponseEntity<RequestWrapperDTO<List<FeatureDto>, List<FeatureDto>>> addAllFeatures(@RequestBody List<FeatureDto> features) {
        return new ResponseEntity<>(featureService.addFeatures(features), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "Update Feature", description = "Update Feature")
    public ResponseEntity<RequestWrapperDTO<FeatureDto, List<FeatureDto>>> updateFeature(
            @RequestBody FeatureDto feature) throws MasterCheckedBusinessException {
        return new ResponseEntity<>(featureService.updateFeatures(feature), HttpStatus.OK);
    }

    @DeleteMapping("/{featureId}")
    @Operation(summary = "Add Feature By Id", description = "Add Feature By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteFeature(@PathVariable("featureId") String featureId) {
        return new ResponseEntity<>(featureService.deleteFeature(featureId), HttpStatus.OK);
    }
//
//    @DeleteMapping("/access-rights")
//    @Operation(summary = "Delete Access Rights From Features", description = "Delete Access Rights From Features")
//    public ResponseEntity<RequestWrapperDTO<FeatureDto, Object>> deleteFeatureAccessRightAssociation(@RequestBody FeatureDto feature) {
//        return new ResponseEntity<>(featureAccessRightService.deleteFeatureAccessRightAssociation(feature), HttpStatus.OK);
//    }

    @PostMapping("/hierarchies")
    @Operation(summary = "Get Feature Hierarchies By Feature Ids", description = "Get Feature Hierarchies By Ids")
    public ResponseEntity<RequestWrapperDTO<FeatureHierarchyDto, FeatureHierarchyDto>> getFeatureHierarchies(
            @RequestBody FeatureHierarchyDto featureHierarchyDto) {
         return new ResponseEntity<>(featureService.getFeatureHierarchies(featureHierarchyDto), HttpStatus.OK);

    }

    @GetMapping(value = "/getAllFeature")
    @Operation(summary = "Get All Features", description = "Get All Features")
    public ResponseEntity<RequestWrapperDTO<Object, List<FeatureDto>>> getAllFeature() {
        return new ResponseEntity<>(featureService.getAllFeature(), HttpStatus.OK);
    }

    @Operation(summary = "search feature", description = "search feature")
    @GetMapping("/searchFeatures/{query}/{page}/{size}")
    public ResponseEntity<RequestWrapperDTO<Object, List<FeatureDto>> > searchRole(
    		@RequestParam(required = false) String featureId,
            @RequestParam(required = false) String featureName,
            @RequestParam(required = false) String featureParent,
            @RequestParam(required = false) boolean status,
            @PathVariable("query") String query,
            @PathVariable(name = "page") Integer page,
            @PathVariable(name = "size") Integer size) {
    	FeatureDto featureDto = new FeatureDto();
        featureDto.setFeatureId(featureId);
        featureDto.setStatus(status);
        featureDto.setFeatureName(featureName);
        featureDto.setFeatureParent(featureParent);
        return new ResponseEntity<>(featureService.searchFeatures(query, featureDto, page, size), HttpStatus.OK);
    }

    @GetMapping("/sortFeature")
    @Operation(summary = "sort feature", description = "sort feature")
    public ResponseEntity<RequestWrapperDTO<FeatureDto, List<FeatureDto>>> sortFeature(
            @RequestParam(required = false) String featureId,
            @RequestParam(required = false) String featureName,
            @RequestParam(required = false) String featureParent,
            @RequestParam(required = false) boolean status,
            @RequestParam int page,
            @RequestParam int size) {
        FeatureDto featureDto = new FeatureDto();
        featureDto.setFeatureId(featureId);
        featureDto.setStatus(status);
        featureDto.setFeatureName(featureName);
        featureDto.setFeatureParent(featureParent);
        return new ResponseEntity<>(featureService.sortFeature(featureDto, page, size), HttpStatus.OK);
    }
    @GetMapping("/filterFeature")
    @Operation(summary = "filter feature ", description = "filter feature ")
    public ResponseEntity<RequestWrapperDTO<Object, List<FeatureDto>>> filterFeature(@RequestParam(required = false) String parentId,
                                                                               @RequestParam(required = false) Boolean status,
                                                                               @RequestParam(name = "page") Integer page,
                                                                               @RequestParam(name = "size") Integer size) {
        return new ResponseEntity<>(featureService.filterFeature(parentId, status, page, size), HttpStatus.OK);
    }
}
