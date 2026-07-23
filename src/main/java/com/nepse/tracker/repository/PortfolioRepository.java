package com.nepse.tracker.repository;
import com.nepse.tracker.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findByUserEmail(String userEmail);
    boolean existsByNameIgnoreCaseAndUserEmail(String name, String email);

    List<Portfolio> name(String name);
}