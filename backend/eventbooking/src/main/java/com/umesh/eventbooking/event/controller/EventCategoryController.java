package com.umesh.eventbooking.event.controller;

import com.umesh.eventbooking.event.dto.CategoryCreateRequest;
import com.umesh.eventbooking.event.dto.CategoryResponse;
import com.umesh.eventbooking.event.dto.CategoryUpdateRequest;
import com.umesh.eventbooking.event.dto.EventResponse;
import com.umesh.eventbooking.event.service.EventCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/categories")
public class EventCategoryController {
    private final EventCategoryService eventCategoryService;
    public EventCategoryController(EventCategoryService categoryService){
        this.eventCategoryService=categoryService;
    }
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories(){
        return ResponseEntity.ok(eventCategoryService.getAllCategories());
    }
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(eventCategoryService.createCategory(request));
    }
    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable Long categoryId, @Valid @RequestBody CategoryUpdateRequest request){
        return ResponseEntity.ok(eventCategoryService.updateCategory(categoryId,request));
    }
    @DeleteMapping("/{categoryId}")
    public  ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId){
        eventCategoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
