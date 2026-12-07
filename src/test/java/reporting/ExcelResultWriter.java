package reporting;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Ghi kết quả PASS/FAIL vào docs/QuanLyAmNhac_Test_Cases.xlsx.
 * Chỉ cập nhật những dòng có kết quả trong lần chạy; dòng khác giữ nguyên.
 * Đổi đường dẫn bằng -Dexcel.path=... nếu cần.
 */
public final class ExcelResultWriter {

    public record Result(String status, String message) { }

    private static final String TIME_HEADER = "Lần chạy gần nhất";
    private static final String NOTE_HEADER = "Chi tiết lỗi (nếu FAIL)";
    private static final int HEADER_ROW = 3; // dòng 4 trong Excel (index từ 0)
    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelResultWriter() { }

    /**
     * @param sheetName tên sheet
     * @param keyCol    cột (index từ 0) dùng để khớp: A=0 (mã TC) hoặc C=2 (tên method TestNG)
     * @param statusCol cột (index từ 0) chứa kết quả: J=9 (Y2) hoặc I=8 (Y4)
     * @param results   key -> kết quả
     */
    public static synchronized void update(String sheetName, int keyCol, int statusCol,
                                           Map<String, Result> results) {
        if (results.isEmpty()) {
            return;
        }
        Path path = Paths.get(System.getProperty("excel.path", "docs/QuanLyAmNhac_Test_Cases.xlsx"));
        if (!Files.exists(path)) {
            System.out.println("[ExcelResultWriter] Không thấy file " + path.toAbsolutePath() + " - bỏ qua.");
            return;
        }

        try (FileInputStream in = new FileInputStream(path.toFile());
             Workbook wb = WorkbookFactory.create(in)) {

            Sheet sheet = wb.getSheet(sheetName);
            if (sheet == null) {
                System.out.println("[ExcelResultWriter] Không có sheet " + sheetName);
                return;
            }
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            Row header = sheet.getRow(HEADER_ROW);
            int timeCol = findOrCreateHeader(sheet, header, TIME_HEADER, statusCol);
            int noteCol = findOrCreateHeader(sheet, header, NOTE_HEADER, statusCol);
            sheet.setColumnWidth(timeCol, 20 * 256);
            sheet.setColumnWidth(noteCol, 50 * 256);

            CellStyle pass = coloredStyle(wb, IndexedColors.LIGHT_GREEN, IndexedColors.DARK_GREEN);
            CellStyle fail = coloredStyle(wb, IndexedColors.ROSE, IndexedColors.DARK_RED);
            CellStyle other = coloredStyle(wb, IndexedColors.LIGHT_YELLOW, IndexedColors.BROWN);

            for (int r = HEADER_ROW + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String key = text(row.getCell(keyCol));
                Result res = results.get(key);
                if (res == null) {
                    continue; // không chạy lần này -> giữ nguyên
                }
                Cell status = row.getCell(statusCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                status.setCellValue(res.status());
                status.setCellStyle(switch (res.status()) {
                    case "PASS" -> pass;
                    case "FAIL" -> fail;
                    default -> other;
                });
                row.getCell(timeCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(stamp);
                row.getCell(noteCol, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                        .setCellValue("PASS".equals(res.status()) ? "" : res.message());
            }

            updateSummary(wb);

            try (FileOutputStream out = new FileOutputStream(path.toFile())) {
                wb.write(out);
            }
            System.out.println("[ExcelResultWriter] Đã cập nhật " + sheetName + " -> " + path);
        } catch (IOException | RuntimeException e) {
            // Thường do file Excel đang mở trong Excel (bị khoá). Không làm hỏng kết quả test.
            System.out.println("[ExcelResultWriter] Không ghi được Excel: " + e.getMessage());
        }
    }

    private static int findOrCreateHeader(Sheet sheet, Row header, String title, int styleFromCol) {
        short last = header.getLastCellNum();
        for (int c = 0; c < last; c++) {
            if (title.equals(text(header.getCell(c)))) {
                return c;
            }
        }
        Cell cell = header.createCell(Math.max(last, 0));
        cell.setCellValue(title);
        Cell ref = header.getCell(styleFromCol);
        if (ref != null) {
            cell.setCellStyle(ref.getCellStyle());
        }
        return cell.getColumnIndex();
    }

    private static CellStyle coloredStyle(Workbook wb, IndexedColors bg, IndexedColors fontColor) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(bg.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(fontColor.getIndex());
        style.setFont(font);
        return style;
    }

    /** Đếm lại PASS/FAIL trong 2 sheet và ghi vào dòng 8-9 của Tong_quan. */
    private static void updateSummary(Workbook wb) {
        Sheet overview = wb.getSheet("Tong_quan");
        if (overview == null) {
            return;
        }
        writeSummary(overview, 7, "Kết quả JUnit lần chạy gần nhất (Y2/Y3)", count(wb.getSheet("Y2_Test_Cases"), 9));
        writeSummary(overview, 8, "Kết quả Selenium lần chạy gần nhất (Y4)", count(wb.getSheet("Y4_Selenium"), 8));
    }

    private static int[] count(Sheet sheet, int statusCol) {
        int pass = 0, fail = 0, total = 0;
        if (sheet != null) {
            for (int r = HEADER_ROW + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || text(row.getCell(0)).isEmpty()) {
                    continue;
                }
                total++;
                String s = text(row.getCell(statusCol));
                if (s.startsWith("PASS")) pass++;
                else if (s.startsWith("FAIL")) fail++;
            }
        }
        return new int[] { pass, fail, total };
    }

    private static void writeSummary(Sheet sheet, int rowIdx, String label, int[] c) {
        Row row = sheet.getRow(rowIdx);
        if (row == null) {
            row = sheet.createRow(rowIdx);
        }
        Row styleRow = sheet.getRow(6); // dòng "Y4 – Selenium..." làm mẫu style
        for (int col = 0; col <= 1; col++) {
            Cell cell = row.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if (styleRow != null && styleRow.getCell(col) != null) {
                cell.setCellStyle(styleRow.getCell(col).getCellStyle());
            }
        }
        row.getCell(0).setCellValue(label);
        row.getCell(1).setCellValue(c[0] + "/" + c[2] + " PASS" + (c[1] > 0 ? ", " + c[1] + " FAIL" : ""));
    }

    private static String text(Cell cell) {
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }
}
