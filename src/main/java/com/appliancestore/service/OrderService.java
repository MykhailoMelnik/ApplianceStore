package com.appliancestore.service;

import com.appliancestore.dto.OrderDTO;
import com.appliancestore.dto.OrderItemDTO;
import com.appliancestore.entity.*;
import com.appliancestore.repository.ApplianceRepository;
import com.appliancestore.repository.OrderRepository;
import com.appliancestore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;
    
    @Transactional
    public OrderDTO createOrder(Long userId, OrderDTO orderDTO) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Order order = new Order();
        order.setUser(user);
        order.setStatus(Order.OrderStatus.PENDING);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItemDTO itemDTO : orderDTO.getOrderItems()) {
            Appliance appliance = applianceRepository.findById(itemDTO.getApplianceId())
                .orElseThrow(() -> new RuntimeException("Appliance not found: " + itemDTO.getApplianceId()));
            
            if (appliance.getStockQuantity() < itemDTO.getQuantity()) {
                throw new RuntimeException("Insufficient stock for appliance: " + appliance.getName());
            }
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setAppliance(appliance);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(appliance.getPrice());
            orderItem.setSubtotal(appliance.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            
            order.getOrderItems().add(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
            
            // Update stock
            appliance.setStockQuantity(appliance.getStockQuantity() - itemDTO.getQuantity());
            applianceRepository.save(appliance);
        }
        
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        
        return convertToDTO(savedOrder);
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE') or (hasRole('CUSTOMER') and #userId == authentication.principal.id)")
    public List<OrderDTO> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return orderRepository.findByUser(user).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public Page<OrderDTO> getUserOrders(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return orderRepository.findByUser(user, pageable)
            .map(this::convertToDTO);
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE')")
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(status);
        Order saved = orderRepository.save(order);
        
        return convertToDTO(saved);
    }
    
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = modelMapper.map(order, OrderDTO.class);
        dto.setUserId(order.getUser().getId());
        dto.setUsername(order.getUser().getUsername());
        
        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
            .map(item -> {
                OrderItemDTO itemDTO = modelMapper.map(item, OrderItemDTO.class);
                itemDTO.setApplianceId(item.getAppliance().getId());
                itemDTO.setApplianceName(item.getAppliance().getName());
                return itemDTO;
            })
            .collect(Collectors.toList());
        
        dto.setOrderItems(itemDTOs);
        return dto;
    }
}


