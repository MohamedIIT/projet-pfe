package com.example.exccompare.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cell_diff", indexes = {
        @Index(name = "idx_celldiff_job_sheet", columnList = "job_id, sheet_name"),
        @Index(name = "idx_celldiff_type", columnList = "job_id, diff_type")
})
@Data
@NoArgsConstructor
public class CellDiff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    @JsonIgnore
    private JobRun jobRun;

    @Column(name = "sheet_name", nullable = false)
    private String sheetName;

    @Column(name = "row_key")
    private String rowKey;

    @Column(name = "column_name")
    private String columnName;

    @Enumerated(EnumType.STRING)
    @Column(name = "diff_type")
    private DiffType diffType;

    @Column(name = "source_value", columnDefinition = "TEXT")
    private String sourceValue;

    @Column(name = "target_value", columnDefinition = "TEXT")
    private String targetValue;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Column(name = "rule_violated")
    private String ruleViolated;

    public enum DiffType {
        MISMATCH, MISSING_LEFT, MISSING_RIGHT, TYPE_CHANGED
    }

    public enum Severity {
        ERROR, WARNING
    }
}
