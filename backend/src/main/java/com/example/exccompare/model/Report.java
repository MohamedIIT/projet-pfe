package com.example.exccompare.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "report")
@Data
@NoArgsConstructor
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_run_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private JobRun jobRun;

    @Column(name = "report_data", columnDefinition = "TEXT")
    private String reportData;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
