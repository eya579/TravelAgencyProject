package com.travel.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    @Autowired
    private HotelRepository repo;

    // CREATE
    @PostMapping
    public Hotel create(@RequestBody Hotel h) {
        return repo.save(h);
    }

    // READ
    @GetMapping
    public List<Hotel> getAll() {
        return repo.findAll();
    }

    // UPDATE
    @PutMapping("/{id}")
    public Hotel update(@PathVariable Long id, @RequestBody Hotel h) {
        return repo.findById(id).map(hotel -> {
            hotel.setNom(h.getNom());
            hotel.setVille(h.getVille());
            hotel.setPrix(h.getPrix());
            return repo.save(hotel);
        }).orElseThrow(() -> new RuntimeException("Hotel pas trouvé"));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}