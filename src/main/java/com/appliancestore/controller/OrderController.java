package com.appliancestore.controller;

import com.appliancestore.dto.OrderDTO;
import com.appliancestore.entity.Order;
import com.appliancestore.service.ApplianceService;
import com.appliancestore.service.OrderService;
import com.appliancestore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {
    
    private final OrderService orderService;
    private final ApplianceService applianceService;
    private final UserService userService;
    
    public OrderController(OrderService orderService, ApplianceService applianceService, UserService userService) {
        this.orderService = orderService;
        this.applianceService = applianceService;
        this.userService = userService;
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'CUSTOMER')")
    @GetMapping
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            Model model) {
        
        // Get user ID from authentication
        String username = authentication.getName();
        var userDTO = userService.findByUsername(username);
        Long userId = userDTO.getId();
        
        Pageable pageable = PageRequest.of(page, size);
        Page<OrderDTO> orders = orderService.getUserOrders(userId, pageable);
        model.addAttribute("orders", orders);
        return "orders/list";
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/all")
    public String listAllOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "orders/list";
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'CUSTOMER')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("orderDTO", new OrderDTO());
        model.addAttribute("appliances", applianceService.findAll());
        return "orders/form";
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'CUSTOMER')")
    @PostMapping
    public String create(@Valid @ModelAttribute("orderDTO") OrderDTO orderDTO,
                        BindingResult bindingResult,
                        Authentication authentication,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("appliances", applianceService.findAll());
            return "orders/form";
        }
        
        // Get user ID from authentication
        String username = authentication.getName();
        var userDTO = userService.findByUsername(username);
        Long userId = userDTO.getId();
        try {
            orderService.createOrder(userId, orderDTO);
            return "redirect:/orders";
        } catch (Exception e) {
            bindingResult.reject("error.order", e.getMessage());
            model.addAttribute("appliances", applianceService.findAll());
            return "orders/form";
        }
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam Order.OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return "redirect:/orders/all";
    }
}


