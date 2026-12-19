package com.umesh.eventbooking.event.service;

import com.umesh.eventbooking.common.exception.ApiException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.dto.CategoryCreateRequest;
import com.umesh.eventbooking.event.dto.CategoryResponse;
import com.umesh.eventbooking.event.dto.CategoryUpdateRequest;
import com.umesh.eventbooking.event.entity.EventCategory;
import com.umesh.eventbooking.event.mapper.EventCategoryMapper;
import com.umesh.eventbooking.event.repository.EventCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventCategoryService {
    private final EventCategoryRepository eventCategoryRepository;
    private final EventCategoryMapper categoryMapper;
    public EventCategoryService(EventCategoryRepository eventCategoryRepository,EventCategoryMapper categoryMapper){
        this.eventCategoryRepository=eventCategoryRepository;
        this.categoryMapper=categoryMapper;
    }
    @Transactional
    public CategoryResponse createCategory(CategoryCreateRequest request){
        String name=request.name().trim();
       if(eventCategoryRepository.existsByNameAndIgnoreCase(name)){
           throw new ApiException(
                   HttpStatus.CONFLICT,
                   "Category already exists"
           );
       }
       EventCategory category=EventCategory.create(name,request.descriptions());
       EventCategory savedCategory=eventCategoryRepository.save(category);
       return categoryMapper.toResponse(savedCategory);
    }
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(){
        return eventCategoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }
    @Transactional
    public CategoryResponse updateCategory(Long categoryId,CategoryUpdateRequest request){
        EventCategory category=eventCategoryRepository.findById(categoryId).orElseThrow(()->
                new ResourceNotFoundException("Category not found"));
        String name=request.name().trim();
        boolean duplicate=eventCategoryRepository.existsByNameAndIgnoreCase(name);
        if(duplicate && category.getName().equalsIgnoreCase(name)){
            throw  new ApiException(HttpStatus.CONFLICT,"Category name already exists");
        }
        category.updateDetails(request);
        return categoryMapper.toResponse(category);
    }
    @Transactional
    public void deleteCategory(Long categoryId){
        EventCategory category=eventCategoryRepository.findById(categoryId).orElseThrow(()->
                new ResourceNotFoundException("Category not found"));
        eventCategoryRepository.delete(category);
    }
}
