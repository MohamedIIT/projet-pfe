package com.example.exccompare.repository;

import com.example.exccompare.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByJobRunIdAndFileTypeAndSheetName(UUID jobRunId, String fileType, String sheetName);

    void deleteByJobRunId(UUID jobRunId);
}
