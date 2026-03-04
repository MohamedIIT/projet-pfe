package com.example.exccompare.repository;

import com.example.exccompare.model.JobRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobRunRepository extends JpaRepository<JobRun, UUID> {
}
