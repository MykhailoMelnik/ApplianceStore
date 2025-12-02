package com.appliancestore.controller;

import com.appliancestore.dto.OrderItemDTO;
import com.appliancestore.service.ApplianceService;
import com.appliancestore.service.OrderService;
import com.appliancestore.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/cart")
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {
    
    private final ApplianceService applianceService;
    private final OrderService orderService;
    private final UserService userService;
    
    public CartController(ApplianceService applianceService, OrderService orderService, UserService userService) {
        this.applianceService = applianceService;
        this.orderService = orderService;
        this.userService = userService;
    }
    
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<OrderItemDTO> cart = getCart(session);
        BigDecimal total = calculateTotal(cart);
        model.addAttribute("cartItems", cart);
        model.addAttribute("total", total);
        return "cart/view";
    }
    
    @PostMapping("/add")
    public String addToCart(@RequestParam Long applianceId,
                           @RequestParam(defaultValue = "1") Integer quantity,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            var applianceDTO = applianceService.findById(applianceId);
            
            if (applianceDTO.getStockQuantity() < quantity) {
                redirectAttributes.addFlashAttribute("errorMessage", "Not enough stock available");
                return "redirect:/appliances";
            }
            
            List<OrderItemDTO> cart = getCart(session);
            
            boolean found = false;
            for (OrderItemDTO item : cart) {
                if (item.getApplianceId().equals(applianceId)) {
                    item.setQuantity(item.getQuantity() + quantity);
                    item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                OrderItemDTO cartItem = new OrderItemDTO();
                cartItem.setApplianceId(applianceId);
                cartItem.setApplianceName(applianceDTO.getName());
                cartItem.setQuantity(quantity);
                cartItem.setPrice(applianceDTO.getPrice());
                cartItem.setSubtotal(applianceDTO.getPrice().multiply(BigDecimal.valueOf(quantity)));
                cart.add(cartItem);
            }
            
            session.setAttribute("cart", cart);
            redirectAttributes.addFlashAttribute("successMessage", "cart.item.added");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "cart.error.adding");
        }
        
        return "redirect:/appliances";
    }
    
    @PostMapping("/update")
    public String updateCart(@RequestParam Long applianceId,
                             @RequestParam Integer quantity,
                             HttpSession session) {
        List<OrderItemDTO> cart = getCart(session);
        
        for (OrderItemDTO item : cart) {
            if (item.getApplianceId().equals(applianceId)) {
                if (quantity <= 0) {
                    cart.remove(item);
                } else {
                    item.setQuantity(quantity);
                    item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(quantity)));
                }
                break;
            }
        }
        
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }
    
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long applianceId, HttpSession session) {
        List<OrderItemDTO> cart = getCart(session);
        cart.removeIf(item -> item.getApplianceId().equals(applianceId));
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }
    
    @PostMapping("/checkout")
    public String checkout(HttpSession session, Authentication authentication, RedirectAttributes redirectAttributes) {
        List<OrderItemDTO> cart = getCart(session);
        
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "cart.empty");
            return "redirect:/cart";
        }
        
        try {
            // Get user ID from authentication
            String username = authentication.getName();
            var userDTO = userService.findByUsername(username);
            Long userId = userDTO.getId();
            
            // Create order from cart
            com.appliancestore.dto.OrderDTO orderDTO = new com.appliancestore.dto.OrderDTO();
            orderDTO.setOrderItems(cart);
            
            orderService.createOrder(userId, orderDTO);
            
            // Clear cart
            session.removeAttribute("cart");
            
            redirectAttributes.addFlashAttribute("successMessage", "cart.order.placed");
            return "redirect:/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "cart.error.placing");
            return "redirect:/cart";
        }
    }
    
    @SuppressWarnings("unchecked")
    private List<OrderItemDTO> getCart(HttpSession session) {
        List<OrderItemDTO> cart = (List<OrderItemDTO>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
    
    private BigDecimal calculateTotal(List<OrderItemDTO> cart) {
        return cart.stream()
            .map(OrderItemDTO::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

