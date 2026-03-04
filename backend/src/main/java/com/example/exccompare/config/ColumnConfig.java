package com.example.exccompare.config;

import lombok.Data;
import java.util.List;

@Data
public class ColumnConfig {
    private String name;
    private String type; // STRING, NUMERIC, DATE
    private Boolean ignoreCase;
    private Double tolerance;
    private List<String> allowedValues;
}
