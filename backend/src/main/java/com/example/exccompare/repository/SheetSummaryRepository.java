package com.example.exccompare.repository;

import com.example.exccompare.model.SheetSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SheetSummaryRepository extends JpaRepository<SheetSummary, Long> {
    List<SheetSummary> findByJobRunId(UUID jobRunId);
}
