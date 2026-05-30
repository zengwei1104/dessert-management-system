package com.dessert.controller;

import com.dessert.entity.Dessert;
import com.dessert.service.DessertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/desserts")
public class DessertController {
    @Autowired
    private DessertService dessertService;

    @GetMapping
    public List<Dessert> getAll() {
        return dessertService.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Dessert create(@RequestBody Dessert dessert) {
        return dessertService.save(dessert);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Dessert update(@PathVariable Long id, @RequestBody Dessert dessert) {
        dessert.setId(id);
        return dessertService.save(dessert);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        dessertService.deleteById(id);
    }
}