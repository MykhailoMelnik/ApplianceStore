package com.appliancestore.controller;

import com.appliancestore.dto.ApplianceDTO;
import com.appliancestore.service.ApplianceService;
import com.appliancestore.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {
    
    private final ApplianceService applianceService;
    private final CategoryService categoryService;
    
    public ApplianceController(ApplianceService applianceService, CategoryService categoryService) {
        this.applianceService = applianceService;
        this.categoryService = categoryService;
    }
    
    @GetMapping
    public String listAppliances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir,
            Model model) {
        
        Sort sort = sortDir.equalsIgnoreCase("DESC") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ApplianceDTO> appliances = applianceService.findAll(pageable);
        model.addAttribute("appliances", appliances);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("currentPage", page);
        model.addAttribute("currentSize", size);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentSortDir", sortDir);
        return "appliances/list";
    }
    
    @GetMapping("/{id}")
    public String viewAppliance(@PathVariable Long id, Model model) {
        model.addAttribute("appliance", applianceService.findById(id));
        return "appliances/details";
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("applianceDTO", new ApplianceDTO());
        model.addAttribute("categories", categoryService.findAll());
        return "appliances/form";
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    @PostMapping
    public String create(@Valid @ModelAttribute("applianceDTO") ApplianceDTO applianceDTO,
                        BindingResult bindingResult,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "appliances/form";
        }
        
        applianceService.create(applianceDTO);
        return "redirect:/appliances";
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("applianceDTO", applianceService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        return "appliances/form";
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("applianceDTO") ApplianceDTO applianceDTO,
                        BindingResult bindingResult,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "appliances/form";
        }
        
        applianceService.update(id, applianceDTO);
        return "redirect:/appliances";
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        applianceService.delete(id);
        return "redirect:/appliances";
    }
}


