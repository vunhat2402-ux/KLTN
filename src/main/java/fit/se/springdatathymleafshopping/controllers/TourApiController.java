package fit.se.springdatathymleafshopping.controllers;

import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tours")
@CrossOrigin(origins = "*")
public class TourApiController {
    @Autowired private TourRepository tourRepo;

    @GetMapping
    public List<Tour> getAll() { return tourRepo.findAll(); }

    @GetMapping("/search")
    public List<Tour> search(@RequestParam String keyword) {
        return tourRepo.findByDestinationContainingIgnoreCase(keyword);
    }
}