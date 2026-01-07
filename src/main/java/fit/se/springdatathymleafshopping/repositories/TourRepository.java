package fit.se.springdatathymleafshopping.repositories;

import fit.se.springdatathymleafshopping.entities.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TourRepository extends JpaRepository<Tour, Integer> {
    // Tìm theo địa điểm (Search Engine)
    List<Tour> findByDestinationContainingIgnoreCase(String destination);
    // Tìm theo tên
    List<Tour> findByNameContainingIgnoreCase(String name);
    // Trong file TourRepository.java
    @Query("SELECT t FROM Tour t WHERE t.name LIKE %?1% OR t.destination LIKE %?1%")
    List<Tour> search(String keyword);
}