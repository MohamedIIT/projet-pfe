package com.example.exccompare.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "global_config")
@Data
@NoArgsConstructor
public class GlobalConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String yamlFilePath;

    private LocalDateTime uploadedAt = LocalDateTime.now();

    private String uploadedBy; // optional username
}
