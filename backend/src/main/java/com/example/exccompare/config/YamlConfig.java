package com.example.exccompare.config;

import lombok.Data;
import java.util.List;

@Data
public class YamlConfig {
    private List<SheetConfig> sheets;
}
