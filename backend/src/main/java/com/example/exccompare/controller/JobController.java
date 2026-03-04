package com.example.exccompare.controller;

import com.example.exccompare.model.CellDiff;
import com.example.exccompare.model.JobRun;
import com.example.exccompare.repository.CellDiffRepository;
import com.example.exccompare.repository.JobRunRepository;
import com.example.exccompare.service.FileService;
import com.example.exccompare.service.JobService;
import com.example.exccompare.model.SheetSummary;
import com.example.exccompare.repository.SheetSummaryRepository;
import com.example.exccompare.service.ReportService;
import com.example.exccompare.model.GlobalConfig;
import com.example.exccompare.repository.GlobalConfigRepository;
import com.example.exccompare.repository.UserRepository;
import com.example.exccompare.model.User;
import org.springframework.security.core.Authentication;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Slf4j
public class JobController {

    private final JobService jobService;
    private final FileService fileService;
    private final JobRunRepository jobRunRepository;
    private final CellDiffRepository cellDiffRepository;
    private final SheetSummaryRepository sheetSummaryRepository;
    private final ReportService reportService;
    private final GlobalConfigRepository configRepository;
    private final UserRepository userRepository;

    @PostMapping("/compare")
    public ResponseEntity<Map<String, Object>> startComparison(
            @RequestParam("sourceFile") MultipartFile sourceFile,
            @RequestParam("targetFile") MultipartFile targetFile,
            @RequestParam(value = "jobName", required = false) String jobName,
            Authentication authentication) {

        try {
            String sourcePath = fileService.saveFile(sourceFile);
            String targetPath = fileService.saveFile(targetFile);

            String configPath = configRepository.findTopByOrderByIdDesc()
                    .map(GlobalConfig::getYamlFilePath)
                    .orElseThrow(() -> new IllegalStateException("Global YAML configuration missing"));

            User user = (authentication != null) ? userRepository.findByEmail(authentication.getName()).orElse(null)
                    : null;
            String name = (jobName != null && !jobName.isEmpty()) ? jobName : "Compare_" + System.currentTimeMillis();

            JobRun job = jobService.createJob(name, sourcePath, targetPath, configPath, user);
            jobService.startCompareJob(job.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("jobId", job.getId().toString());
            response.put("status", "ACCEPTED");

            return ResponseEntity.accepted().body(response);

        } catch (Exception e) {
            log.error("Failed to start job", e);
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage(), "stack", e.toString()));
        }
    }

    @SuppressWarnings("null")
    @GetMapping("/{jobId}/status")
    public ResponseEntity<JobRun> getJobStatus(@PathVariable UUID jobId) {
        return jobRunRepository.findById(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{jobId}/diffs")
    public ResponseEntity<Page<CellDiff>> getJobDiffs(
            @PathVariable UUID jobId,
            @RequestParam String sheetName,
            @RequestParam(required = false) CellDiff.DiffType diffType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<CellDiff> diffs;
        if (diffType != null) {
            diffs = cellDiffRepository.findByJobRunIdAndSheetNameAndDiffType(jobId, sheetName, diffType, pageable);
        } else {
            diffs = cellDiffRepository.findByJobRunIdAndSheetName(jobId, sheetName, pageable);
        }

        return ResponseEntity.ok(diffs);
    }

    @GetMapping(value = "/{jobId}/report/html", produces = "text/html")
    public ResponseEntity<String> getHtmlReport(@PathVariable UUID jobId) {
        String html = reportService.generateHtmlReport(jobId);
        return ResponseEntity.ok(html);
    }

    @GetMapping(value = "/{jobId}/report/pdf", produces = "application/pdf")
    public ResponseEntity<byte[]> getPdfReport(@PathVariable UUID jobId) {
        byte[] pdf = reportService.generatePdfReport(jobId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=report-" + jobId + ".pdf")
                .body(pdf);
    }

    @GetMapping("/{jobId}/summary")
    public ResponseEntity<List<SheetSummary>> getJobSummary(@PathVariable UUID jobId) {
        List<SheetSummary> summaries = sheetSummaryRepository.findByJobRunId(jobId);
        return ResponseEntity.ok(summaries);
    }

    @GetMapping
    public ResponseEntity<List<JobRun>> getAllJobs() {
        return ResponseEntity.ok(jobRunRepository.findAll(org.springframework.data.domain.Sort
                .by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt")));
    }
}
