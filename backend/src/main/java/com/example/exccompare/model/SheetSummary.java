package com.example.exccompare.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "sheet_summary")
@Data
@NoArgsConstructor
public class SheetSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private JobRun jobRun;

    @Column(name = "sheet_name", nullable = false)
    private String sheetName;

    @Column(name = "total_rows_source")
    private Integer totalRowsSource = 0;

    @Column(name = "total_rows_target")
    private Integer totalRowsTarget = 0;

    @Column(name = "coverage_rate", precision = 5, scale = 2)
    private BigDecimal coverageRate;

    @Column(name = "mismatch_count")
    private Integer mismatchCount = 0;

    @Column(name = "missing_left_count")
    private Integer missingLeftCount = 0;

    @Column(name = "missing_right_count")
    private Integer missingRightCount = 0;
}
