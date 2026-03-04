package com.example.exccompare.controller;

import com.example.exccompare.model.GlobalConfig;
import com.example.exccompare.repository.GlobalConfigRepository;
import com.example.exccompare.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
@Slf4j
public class ConfigurationController {

    private final FileService fileService;
    private final GlobalConfigRepository configRepository;

    @PostMapping("/yaml")
    public ResponseEntity<Map<String, String>> uploadGlobalConfig(
            @RequestParam("configFile") MultipartFile configFile) {
        try {
            String path = fileService.saveFile(configFile);

            GlobalConfig config = new GlobalConfig();
            config.setYamlFilePath(path);
            config.setUploadedBy("ADMIN"); // simplified for now

            configRepository.save(config);

            return ResponseEntity.ok(Map.of("message", "Global configuration updated successfully", "path", path));
        } catch (Exception e) {
            log.error("Failed to upload config", e);
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/yaml/status")
    public ResponseEntity<Map<String, Object>> getConfigStatus() {
        return configRepository.findTopByOrderByIdDesc()
                .map(config -> ResponseEntity.ok(Map.of(
                        "hasConfig", (Object) true,
                        "uploadedAt", config.getUploadedAt().toString(),
                        "fileName", config.getYamlFilePath().substring(config.getYamlFilePath().lastIndexOf("/") + 1))))
                .orElse(ResponseEntity.ok(Map.of("hasConfig", false)));
    }
}
