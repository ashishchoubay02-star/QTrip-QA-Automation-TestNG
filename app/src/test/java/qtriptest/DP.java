package qtriptest;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.DataProvider;

public class DP {

    /**
     * Excel ki jis sheet ka naam test method ke naam jaisa hai (e.g. "TestCase01"),
     * usse data padhta hai.
     *  - Row 0 = header -> skip
     *  - Column 0 = serial number -> skip
     *  - Baaki columns -> test method ke parameters
     */
    @DataProvider(name = "data-provider")
    public Object[][] dpMethod(Method m) throws IOException {
        String path = System.getProperty("user.dir") + File.separator + "src" + File.separator
                + "test" + File.separator + "resources" + File.separator + "DatasetsforQTrip.xlsx";

        List<List<String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter(); // number/text dono ko String banata hai

        try (FileInputStream fis = new FileInputStream(new File(path));
                XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFSheet sheet = workbook.getSheet(m.getName());
            if (sheet == null) {
                throw new IllegalStateException("Sheet not found in Excel: " + m.getName());
            }

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // header
                List<String> values = new ArrayList<>();
                for (Cell cell : row) {
                    if (cell.getColumnIndex() == 0) continue; // serial no.
                    // Number cells "123456.0" format me (Crio assessment isi format ko expect karta hai)
                    String value = (cell.getCellType() == CellType.NUMERIC)
                            ? String.valueOf(cell.getNumericCellValue())
                            : formatter.formatCellValue(cell).trim();
                    if (!value.isEmpty()) values.add(value);
                }
                if (!values.isEmpty()) rows.add(values);
            }
        }

        Object[][] data = new Object[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            data[i] = rows.get(i).toArray();
        }
        return data;
    }
}
