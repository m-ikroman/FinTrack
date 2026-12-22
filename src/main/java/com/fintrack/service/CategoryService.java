package com.fintrack.service;

import com.fintrack.dto.CategoryDTO;
import com.fintrack.entity.Category;
import com.fintrack.entity.Profile;
import com.fintrack.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    @Transactional
    public CategoryDTO saveCategory(CategoryDTO request){
        Profile profile = profileService.getCurrentProfile();

        if (categoryRepository.existsByNameAndProfileId(request.getName(), profile.getId())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category Existed");
        }

        Category category = toCategory(request, profile);
        category = categoryRepository.save(category);

        return toResponseDTO(category);
    }

    public List<CategoryDTO> getCategories(){
        Profile profile = profileService.getCurrentProfile();
        List<Category> categories = categoryRepository.findByProfileId(profile.getId());

        return categories.stream().map(category -> toResponseDTO(category)).toList();
    }

    public List<CategoryDTO> getCategoriesByType(String type){
        Profile profile = profileService.getCurrentProfile();
        List<Category> categories = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return categories.stream().map(this::toResponseDTO).toList();
    }

    private Category toCategory(CategoryDTO categoryDTO, Profile profile){
        return Category.builder()
                .name(categoryDTO.getName())
                .type(categoryDTO.getType())
                .icon(categoryDTO.getIcon())
                .profile(profile)
                .build();
    }

    private CategoryDTO toResponseDTO(Category category){
        return CategoryDTO.builder()
                .id(category.getId())
                .profileId( category.getProfile() != null? category.getProfile().getId() : null )
                .name(category.getName())
                .type(category.getType())
                .icon(category.getIcon())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    @Transactional
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO request) {
        Profile profile = profileService.getCurrentProfile();
        Category category = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Category not found"));
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setType(request.getType());
        category = categoryRepository.save(category);

        return toResponseDTO(category);
    }
}
