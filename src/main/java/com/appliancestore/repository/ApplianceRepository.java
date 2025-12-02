package com.appliancestore.repository;

import com.appliancestore.entity.Appliance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ApplianceRepository extends JpaRepository<Appliance, Long> {
    List<Appliance> findByCategoryId(Long categoryId);
    
    @Query("SELECT a FROM Appliance a WHERE a.name LIKE %:keyword% OR a.description LIKE %:keyword%")
    List<Appliance> searchByNameOrDescription(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM Appliance a WHERE a.price BETWEEN :minPrice AND :maxPrice")
    List<Appliance> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    Page<Appliance> findByStockQuantityGreaterThan(Integer stockQuantity, Pageable pageable);
    
    @Query("SELECT a FROM Appliance a WHERE a.stockQuantity > 0")
    Page<Appliance> findAvailableAppliances(Pageable pageable);
}


