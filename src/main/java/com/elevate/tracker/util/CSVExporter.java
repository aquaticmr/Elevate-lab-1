package com.elevate.tracker.util;

import com.elevate.tracker.model.Expense;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {

    public static void exportExpensesToCSV(List<Expense> expenses, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // Write Header
            writer.write("ID,Date,Category,Amount,Description");
            writer.newLine();

            // Write Data
            for (Expense exp : expenses) {
                StringBuilder sb = new StringBuilder();
                sb.append(exp.getId()).append(",");
                sb.append(escapeCSV(exp.getDate())).append(",");
                sb.append(escapeCSV(exp.getCategoryName())).append(",");
                sb.append(exp.getAmount()).append(",");
                sb.append(escapeCSV(exp.getDescription()));
                writer.write(sb.toString());
                writer.newLine();
            }
        }
    }

    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }
}
