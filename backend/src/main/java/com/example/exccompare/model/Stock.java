package com.example.exccompare.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stock")
@Data
@NoArgsConstructor
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_run_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private JobRun jobRun;

    @Column(name = "file_type") // e.g., "SOURCE" or "TARGET"
    private String fileType;

    @Column(name = "sheet_name")
    private String sheetName;

    @Column(name = "row_index")
    private Integer rowIndex;

    @Column(name = "row_data", columnDefinition = "TEXT")
    private String rowData;

    @Column(name = "join_key")
    private String joinKey;
}
