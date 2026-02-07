package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Simple Excel reader utility for data-driven tests.
 * Expected header row (example for login tests):
 * testCaseId | username | password | expectedResult | expectedError
 */
public class ExcelUtil {

    /**
     * Creates the Excel file with 2 test cases (valid login, invalid login) if it doesn't exist.
     */
    public static void createExcelFileIfNotExists(String resourcePath) {
        try {
            // Get the resource path
            String resourcesDir = "src/test/resources";
            Path excelPath = Paths.get(resourcesDir, resourcePath);
            
            // If file doesn't exist, create it
            if (!Files.exists(excelPath)) {
                Files.createDirectories(excelPath.getParent());
                
                try (XSSFWorkbook workbook = new XSSFWorkbook();
                     FileOutputStream out = new FileOutputStream(excelPath.toFile())) {
                    
                    Sheet sheet = workbook.createSheet("LoginTests");
                    
                    // Create header row
                    Row headerRow = sheet.createRow(0);
                    headerRow.createCell(0).setCellValue("testCaseId");
                    headerRow.createCell(1).setCellValue("username");
                    headerRow.createCell(2).setCellValue("password");
                    headerRow.createCell(3).setCellValue("expectedResult");
                    headerRow.createCell(4).setCellValue("expectedError");
                    
                    // Test Case 1: Valid Login
                    Row row1 = sheet.createRow(1);
                    row1.createCell(0).setCellValue("TCLOGIN_001_validLogin");
                    row1.createCell(1).setCellValue("standard_user");
                    row1.createCell(2).setCellValue("secret_sauce");
                    row1.createCell(3).setCellValue("SUCCESS");
                    row1.createCell(4).setCellValue("");
                    
                    // Test Case 2: Invalid Login
                    Row row2 = sheet.createRow(2);
                    row2.createCell(0).setCellValue("TCLOGIN_002_invalidLogin");
                    row2.createCell(1).setCellValue("standard_user");
                    row2.createCell(2).setCellValue("wrongpass");
                    row2.createCell(3).setCellValue("ERROR");
                    row2.createCell(4).setCellValue("Invalid username or password");
                    
                    workbook.write(out);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Excel file: " + resourcePath, e);
        }
    }

    public static List<Object[]> readSheet(String resourcePath, String sheetName) {
        // Create Excel file if it doesn't exist
        createExcelFileIfNotExists(resourcePath);
        
        List<Object[]> data = new ArrayList<>();

        try (InputStream is = ExcelUtil.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                // Try reading from file system if not found in classpath
                Path excelPath = Paths.get("src/test/resources", resourcePath);
                if (Files.exists(excelPath)) {
                    try (Workbook workbook = new XSSFWorkbook(excelPath.toFile())) {
                        return readDataFromWorkbook(workbook, sheetName);
                    }
                }
                throw new IllegalArgumentException("Excel resource not found on classpath: " + resourcePath);
            }

            try (Workbook workbook = new XSSFWorkbook(is)) {
                return readDataFromWorkbook(workbook, sheetName);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel resource: " + resourcePath, e);
        }
    }
    
    private static List<Object[]> readDataFromWorkbook(Workbook workbook, String sheetName) {
        List<Object[]> data = new ArrayList<>();
        
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalArgumentException("Sheet not found: " + sheetName);
        }

        Iterator<Row> rowIterator = sheet.iterator();
        // Skip header
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            String testCaseId = getCellString(row.getCell(0));
            String username = getCellString(row.getCell(1));
            String password = getCellString(row.getCell(2));
            String expectedResult = getCellString(row.getCell(3));
            String expectedError = getCellString(row.getCell(4));

            data.add(new Object[]{testCaseId, username, password, expectedResult, expectedError});
        }
        
        return data;
    }

    private static String getCellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getDateCellValue().toString();
            }
            return String.valueOf((long) cell.getNumericCellValue());
        } else if (cell.getCellType() == CellType.BOOLEAN) {
            return Boolean.toString(cell.getBooleanCellValue());
        } else if (cell.getCellType() == CellType.BLANK) {
            return "";
        }
        return cell.toString().trim();
    }
}

