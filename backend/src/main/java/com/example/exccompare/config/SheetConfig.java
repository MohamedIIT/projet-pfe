package com.example.exccompare.config;

import lombok.Data;
import java.util.List;

@Data
public class SheetConfig {
    private String name;
    private List<String> joinKeys;
    private Double coverageRequired;
    private List<ColumnConfig> columns;
}
