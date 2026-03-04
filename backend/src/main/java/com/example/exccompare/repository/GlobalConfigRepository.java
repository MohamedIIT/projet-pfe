package com.example.exccompare.repository;

import com.example.exccompare.model.GlobalConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GlobalConfigRepository extends JpaRepository<GlobalConfig, Long> {
    Optional<GlobalConfig> findTopByOrderByIdDesc();
}
