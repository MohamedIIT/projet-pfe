package com.example.exccompare.repository;

import com.example.exccompare.model.CellDiff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CellDiffRepository extends JpaRepository<CellDiff, Long> {

    Page<CellDiff> findByJobRunIdAndSheetName(UUID jobRunId, String sheetName, Pageable pageable);

    // Filter by type
    Page<CellDiff> findByJobRunIdAndSheetNameAndDiffType(UUID jobRunId, String sheetName, CellDiff.DiffType diffType,
            Pageable pageable);
}
