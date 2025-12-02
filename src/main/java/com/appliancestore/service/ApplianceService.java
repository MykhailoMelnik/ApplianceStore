package com.appliancestore.service;

import com.appliancestore.dto.ApplianceDTO;
import com.appliancestore.entity.Appliance;
import com.appliancestore.entity.Category;
import com.appliancestore.repository.ApplianceRepository;
import com.appliancestore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplianceService {
    
    private final ApplianceRepository applianceRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    
    public List<ApplianceDTO> findAll() {
        return applianceRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public Page<ApplianceDTO> findAll(Pageable pageable) {
        return applianceRepository.findAvailableAppliances(pageable)
            .map(this::convertToDTO);
    }
    
    public ApplianceDTO findById(Long id) {
        Appliance appliance = applianceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appliance not found with id: " + id));
        return convertToDTO(appliance);
    }
    
    public List<ApplianceDTO> findByCategory(Long categoryId) {
        return applianceRepository.findByCategoryId(categoryId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public ApplianceDTO create(ApplianceDTO applianceDTO) {
        Category category = categoryRepository.findById(applianceDTO.getCategoryId())
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        Appliance appliance = modelMapper.map(applianceDTO, Appliance.class);
        appliance.setCategory(category);
        
        Appliance saved = applianceRepository.save(appliance);
        return convertToDTO(saved);
    }
    
    @Transactional
    public ApplianceDTO update(Long id, ApplianceDTO applianceDTO) {
        Appliance appliance = applianceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appliance not found"));
        
        Category category = categoryRepository.findById(applianceDTO.getCategoryId())
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        appliance.setName(applianceDTO.getName());
        appliance.setDescription(applianceDTO.getDescription());
        appliance.setPrice(applianceDTO.getPrice());
        appliance.setStockQuantity(applianceDTO.getStockQuantity());
        appliance.setCategory(category);
        
        Appliance saved = applianceRepository.save(appliance);
        return convertToDTO(saved);
    }
    
    @Transactional
    public void delete(Long id) {
        applianceRepository.deleteById(id);
    }
    
    private ApplianceDTO convertToDTO(Appliance appliance) {
        ApplianceDTO dto = modelMapper.map(appliance, ApplianceDTO.class);
        dto.setCategoryId(appliance.getCategory().getId());
        dto.setCategoryName(appliance.getCategory().getName());
        return dto;
    }
}


