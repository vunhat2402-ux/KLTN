package fit.se.springdatathymleafshopping.services;

import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TourService {

    @Autowired
    private TourRepository tourRepository;

    public List<Tour> findAllTours() {
        return tourRepository.findAll();
    }

    public Optional<Tour> findTourById(Integer id) {
        return tourRepository.findById(id);
    }

    // Nghiệp vụ: Tìm kiếm thông minh cho App Mobile
    public List<Tour> searchTours(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return tourRepository.findAll();
        }
        // Ưu tiên tìm theo địa điểm, nếu không có thì tìm theo tên tour
        List<Tour> byDest = tourRepository.findByDestinationContainingIgnoreCase(keyword);
        if (!byDest.isEmpty()) {
            return byDest;
        }
        return tourRepository.findByNameContainingIgnoreCase(keyword);
    }

    public void saveTour(Tour tour) {
        tourRepository.save(tour);
    }

    public void deleteTour(Integer id) {
        tourRepository.deleteById(id);
    }
}