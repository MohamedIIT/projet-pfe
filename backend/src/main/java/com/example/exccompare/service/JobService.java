package com.example.exccompare.service;

import com.example.exccompare.config.YamlConfig;
import com.example.exccompare.engine.ComparisonEngine;
import com.example.exccompare.model.JobRun;
import com.example.exccompare.model.Notification;
import com.example.exccompare.model.Role;
import com.example.exccompare.model.User;
import com.example.exccompare.repository.JobRunRepository;
import com.example.exccompare.repository.NotificationRepository;
import com.example.exccompare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRunRepository jobRunRepository;
    private final YamlParserService yamlParserService;
    private final ComparisonEngine comparisonEngine;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public JobRun createJob(String name, String sourcePath, String targetPath, String yamlConfigPath, User user) {
        JobRun job = new JobRun();
        job.setName(name);
        job.setStatus(JobRun.JobStatus.PENDING);
        job.setSourceFilePath(sourcePath);
        job.setTargetFilePath(targetPath);
        job.setYamlConfigPath(yamlConfigPath);
        job.setUser(user);
        return jobRunRepository.save(job);
    }

    @SuppressWarnings("null")
    @Async
    @Transactional
    public void startCompareJob(UUID jobId) {
        JobRun job = jobRunRepository.findById(jobId).orElseThrow();
        try {
            log.info("Starting job: {}", jobId);
            job.setStatus(JobRun.JobStatus.RUNNING);
            job.setProgressPercent(10);
            jobRunRepository.save(job);

            YamlConfig config = yamlParserService.loadConfig(job.getYamlConfigPath());
            job.setProgressPercent(20);
            jobRunRepository.save(job);

            comparisonEngine.executeComparison(job, config);

            job.setProgressPercent(100);
            job.setStatus(JobRun.JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            jobRunRepository.save(job);
            log.info("Job {} completed successfully.", jobId);
            notifyAdmins(job, "COMPLETED");

        } catch (Exception e) {
            log.error("Job {} failed", jobId, e);
            job.setStatus(JobRun.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
            jobRunRepository.save(job);
            notifyAdmins(job, "FAILED");
        }
    }

    private void notifyAdmins(JobRun job, String status) {
        String testeurName = (job.getUser() != null) ? job.getUser().getFirstname() + " " + job.getUser().getLastname()
                : "Un Testeur";
        String message = String.format("La comparaison '%s' lancée par %s est terminée avec le statut : %s.",
                job.getName(), testeurName, status);

        userRepository.findByRole(Role.ADMIN).forEach(admin -> {
            Notification notification = new Notification();
            notification.setUser(admin);
            notification.setMessage(message);
            notification.setType("JOB_" + status);
            notificationRepository.save(notification);
        });
    }
}
