package com.example.exccompare.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_run")
@Data
@NoArgsConstructor
public class JobRun {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    @Column(name = "source_file_path", columnDefinition = "TEXT")
    private String sourceFilePath;

    @Column(name = "target_file_path", columnDefinition = "TEXT")
    private String targetFilePath;

    @Column(name = "yaml_config_path", columnDefinition = "TEXT")
    private String yamlConfigPath;

    @Column(name = "progress_percent")
    private Integer progressPercent = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User user;

    @OneToOne(mappedBy = "jobRun", cascade = CascadeType.ALL, orphanRemoval = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Report report;

    @OneToMany(mappedBy = "jobRun", cascade = CascadeType.ALL, orphanRemoval = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private java.util.List<Stock> stocks = new java.util.ArrayList<>();

    public enum JobStatus {
        PENDING, RUNNING, COMPLETED, WARNING_COVERAGE_NOT_MET, FAILED
    }
}
