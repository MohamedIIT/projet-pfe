package com.example.exccompare.service;

import com.example.exccompare.config.YamlConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.FileInputStream;
import java.io.InputStream;

@Service
@Slf4j
public class YamlParserService {

    public YamlConfig loadConfig(String yamlFilePath) {
        log.info("Loading YAML configuration from {}", yamlFilePath);
        LoaderOptions options = new LoaderOptions();
        Yaml yaml = new Yaml(new Constructor(YamlConfig.class, options));

        try (InputStream inputStream = new FileInputStream(yamlFilePath)) {
            return yaml.load(inputStream);
        } catch (Exception e) {
            log.error("Error parsing YAML config: {}", yamlFilePath, e);
            throw new RuntimeException("Failed to parse YAML config", e);
        }
    }
}
