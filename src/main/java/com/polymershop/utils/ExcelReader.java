//package com.polymershop.utils;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//public class ExcelReader {
//private Workbook workbook;
//private Sheet sheet;
//private String filePath;
//
//public ExcelReader(String filePath) {
//    this.filePath = filePath;
//    try {
//        FileInputStream fis = new FileInputStream(filePath);
//        workbook = new XSSFWorkbook(fis);
//    } catch (IOException e) {
//        e.printStackTrace();
//    }
//}
//
//public void selectSheet(String sheetName) {
//    sheet = workbook.getSheet(sheetName);
//    if (sheet == null) {
//        throw new RuntimeException("Sheet '" + sheetName + "' not found in the Excel file.");
//    }
//}
//
//public void selectSheet(int sheetIndex) {
//    sheet = workbook.getSheetAt(sheetIndex);
//    if (sheet == null) {
//        throw new RuntimeException("Sheet at index " + sheetIndex + " not found in the Excel file.");
//    }
//}
//
//public List getTestData() {
//    if (sheet == null) {
//        throw new RuntimeException("No sheet selected. Call selectSheet() first.");
//    }
//
//    List testDataList = new ArrayList<>();
//    Row headerRow = sheet.getRow(0);
//    
//    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//        Row dataRow = sheet.getRow(i);
//        if (dataRow != null) {
//            Map testData = new HashMap<>();
//            
//            for (int j = 0; j < headerRow.getLastCellNum(); j++) {
//                Cell headerCell = headerRow.getCell(j);
//                Cell dataCell = dataRow.getCell(j);
//                
//                if (headerCell != null) {
//                    String headerValue = getCellValueAsString(headerCell);
//                    String dataValue = (dataCell != null) ? getCellValueAsString(dataCell) : "";
//                    testData.put(headerValue, dataValue);
//                }
//            }
//            
//            testDataList.add(testData);
//        }
//    }
//    
//    return testDataList;
//}
//
//public Object[][] getTestDataAsObjectArray() {
//    List testDataList = getTestData();
//    Object[][] testData = new Object[testDataList.size()][1];
//    
//    for (int i = 0; i < testDataList.size(); i++) {
//        testData[i][0] = testDataList.get(i);
//    }
//    
//    return testData;
//}
//
//private String getCellValueAsString(Cell cell) {
//    if (cell == null) {
//        return "";
//    }
//    
//    switch (cell.getCellType()) {
//        case STRING:
//            return cell.getStringCellValue();
//        case NUMERIC:
//            if (DateUtil.isCellDateFormatted(cell)) {
//                return cell.getDateCellValue().toString();
//            } else {
//                // Convert to string to avoid decimal places for whole numbers
//                double value = cell.getNumericCellValue();
//                if (value == Math.floor(value)) {
//                    return String.format("%.0f", value);
//                } else {
//                    return String.valueOf(value);
//                }
//            }
//        case BOOLEAN:
//            return String.valueOf(cell.getBooleanCellValue());
//        case FORMULA:
//            return cell.getCellFormula();
//        default:
//            return "";
//    }
//}
//
//public void close() {
//    if (workbook != null) {
//        try {
//            workbook.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//}
//}

package com.polymershop.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ExcelReader {
    private Workbook workbook;

    // Constructor 1: From file path (existing behavior)
    public ExcelReader(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            this.workbook = new XSSFWorkbook(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Excel file: " + filePath, e);
        }
    }

    // ✅ Constructor 2: From InputStream (for resources in classpath)
    public ExcelReader(InputStream inputStream) {
        try {
            this.workbook = new XSSFWorkbook(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Excel file from InputStream", e);
        }
    }

    public Object[][] getTestData(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new RuntimeException("Sheet not found: " + sheetName);
        }

        int rowCount = sheet.getPhysicalNumberOfRows();
        int colCount = sheet.getRow(0).getPhysicalNumberOfCells();

        Object[][] data = new Object[rowCount - 1][colCount];

        for (int i = 1; i < rowCount; i++) { // skip header row
            Row row = sheet.getRow(i);
            for (int j = 0; j < colCount; j++) {
                Cell cell = row.getCell(j);
                data[i - 1][j] = getCellValue(cell);
            }
        }
        return data;
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                return DateUtil.isCellDateFormatted(cell)
                        ? cell.getDateCellValue()
                        : cell.getNumericCellValue();
            case BOOLEAN: return cell.getBooleanCellValue();
            case FORMULA: return cell.getCellFormula();
            case BLANK: return "";
            default: return "";
        }
    }
}