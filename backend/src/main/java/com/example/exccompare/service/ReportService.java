package com.example.exccompare.service;

import com.example.exccompare.model.CellDiff;
import com.example.exccompare.model.JobRun;
import com.example.exccompare.model.SheetSummary;
import com.example.exccompare.repository.CellDiffRepository;
import com.example.exccompare.repository.JobRunRepository;
import com.example.exccompare.repository.SheetSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final JobRunRepository jobRunRepository;
    private final SheetSummaryRepository sheetSummaryRepository;
    private final CellDiffRepository cellDiffRepository;
    private final TemplateEngine templateEngine;

    @SuppressWarnings("null")
    public String generateHtmlReport(UUID jobId) {
        JobRun job = jobRunRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        List<SheetSummary> summaries = sheetSummaryRepository.findByJobRunId(jobId);

        // Fetch top 100 diffs across all sheets for the executive summary report
        Page<CellDiff> topDiffs = cellDiffRepository.findByJobRunIdAndSheetName(
                jobId, summaries.isEmpty() ? "" : summaries.get(0).getSheetName(), PageRequest.of(0, 100));

        Context context = new Context();
        context.setVariable("job", job);
        context.setVariable("summaries", summaries);
        context.setVariable("diffs", topDiffs.getContent());

        return templateEngine.process("report-template", context);
    }

    public byte[] generatePdfReport(UUID jobId) {
        try {
            String htmlContent = generateHtmlReport(jobId);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(htmlContent);
            renderer.layout();
            renderer.createPDF(outputStream);

            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate PDF Report for Job {}", jobId, e);
            throw new RuntimeException("PDF Generation failed", e);
        }
    }
}
