package com.example.exccompare.engine;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class BaseRowData {
    private String sheetName;
    private int rowIndex;
    private Map<String, String> cellValues = new HashMap<>();

    public void addCell(String header, String value) {
        cellValues.put(header, value);
    }

    public String getCell(String header) {
        return cellValues.get(header);
    }
}
