package com.dessert.repository;

import com.dessert.entity.Dessert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DessertRepository extends JpaRepository<Dessert, Long> {
    List<Dessert> findByCategoryId(Long categoryId);
}