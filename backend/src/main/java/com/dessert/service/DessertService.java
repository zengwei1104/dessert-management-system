package com.dessert.service;

import com.dessert.entity.Dessert;
import com.dessert.repository.DessertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DessertService {
    @Autowired
    private DessertRepository dessertRepository;

    public List<Dessert> findAll() {
        return dessertRepository.findAll();
    }

    public Dessert save(Dessert dessert) {
        return dessertRepository.save(dessert);
    }

    public void deleteById(Long id) {
        dessertRepository.deleteById(id);
    }
}