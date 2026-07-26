package com.nepse.tracker.repository;

import com.nepse.tracker.entity.NepseDailySummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface NepseDailySummaryRepository extends JpaRepository<NepseDailySummary, Long> {

    List<NepseDailySummary> findTop20ByOrderBySummaryDateDesc();

    Optional<NepseDailySummary> findBySummaryDate(LocalDate summaryDate);
}