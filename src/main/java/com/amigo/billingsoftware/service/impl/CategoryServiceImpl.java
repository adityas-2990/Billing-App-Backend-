package com.amigo.billingsoftware.service.impl;

import com.amigo.billingsoftware.entity.CategoryEntity;
import com.amigo.billingsoftware.io.CategoryRequest;
import com.amigo.billingsoftware.io.CategoryResponse;
import com.amigo.billingsoftware.repository.CategoryRepository;
import com.amigo.billingsoftware.service.CategoryService;
import com.amigo.billingsoftware.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final FileUploadService fileUploadService;
    @Override
    public CategoryResponse add(CategoryRequest request , MultipartFile file) {
        String imgUrl = fileUploadService.uploadFile(file);
        CategoryEntity newCategory = convertToEntity(request);
        newCategory.setImgUrl(imgUrl);
        newCategory = categoryRepository.save(newCategory);
        return convertToResponse(newCategory);
    }

    @Override
    public List<CategoryResponse> read() {
        List<CategoryEntity> categoryEntities = categoryRepository.findAll();
        List<CategoryResponse> categories = new ArrayList<>();
        for(CategoryEntity category : categoryEntities){
            CategoryResponse c = convertToResponse(category);
            categories.add(c);
        }
        return categories;
    }

    @Override
    public void delete(String categoryId) {
        CategoryEntity existingCategory = categoryRepository.findByCategoryId(categoryId)
                .orElseThrow(()-> new RuntimeException("Category Not Found: " + categoryId));
        fileUploadService.deleteFile(existingCategory.getImgUrl());
        categoryRepository.delete(existingCategory);
    }

    private CategoryResponse convertToResponse(CategoryEntity newCategory) {
        return CategoryResponse.builder().
                categoryId(newCategory.getCategoryId()).
                name(newCategory.getName()).
                description(newCategory.getDescription()).
                bgColor(newCategory.getBgColor()).
                imgUrl(newCategory.getImgUrl()).
                createdAt(newCategory.getCreatedAt()).
                updatedAt(newCategory.getUpdatedAt()).
                build();
    }

    private CategoryEntity convertToEntity(CategoryRequest request) {
        return CategoryEntity.builder().
                categoryId(UUID.randomUUID().toString()).
                name(request.getName()).
                description(request.getDescription()).
                bgColor(request.getBgColor()).
                build();
    }
}
