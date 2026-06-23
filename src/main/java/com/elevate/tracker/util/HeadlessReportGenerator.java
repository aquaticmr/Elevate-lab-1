package com.elevate.tracker.util;

import com.elevate.tracker.database.DatabaseManager;
import com.elevate.tracker.dao.ExpenseDAO;
import com.elevate.tracker.model.Expense;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HeadlessReportGenerator {

    public static void run() {
        System.out.println("=== Starting Headless Expense Tracker Generator ===");
        
        // 1. Initialize Database
        DatabaseManager.initializeDatabase();
        System.out.println("[DB] Database initialized.");

        // 2. Seed Mock Data
        seedDemoData();
        System.out.println("[DB] Demo data seeded.");

        // 3. Get Current Month YYYY-MM
        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
        // For fallback if data is for June 2026
        if (currentMonth.compareTo("2026-06") < 0) {
            currentMonth = "2026-06";
        }
        System.out.println("[Report] Using analysis month: " + currentMonth);

        // 4. Generate Monthly Category SQL Summary to Console
        ExpenseDAO expenseDAO = new ExpenseDAO();
        List<ExpenseDAO.CategorySummary> categorySummaries = expenseDAO.getMonthlyCategorySummary(currentMonth);
        System.out.println("\n--- MONTHLY SUMMARY FOR " + currentMonth + " ---");
        double grandTotal = 0;
        for (ExpenseDAO.CategorySummary summary : categorySummaries) {
            System.out.printf("Category: %-25s | Amount: ₹%8.2f | Color: %s%n",
                    summary.getCategoryName(), summary.getTotalAmount(), summary.getCategoryColor());
            grandTotal += summary.getTotalAmount();
        }
        System.out.printf("GRAND TOTAL SPENT: ₹%.2f%n\n", grandTotal);

        // 5. Ensure screenshots directory exists
        File screenshotsDir = new File("screenshots");
        if (!screenshotsDir.exists()) {
            screenshotsDir.mkdirs();
        }

        // 6. Generate JFreeChart Pie Chart
        generatePieChart(categorySummaries, currentMonth, new File(screenshotsDir, "pie_chart.png"));

        // 7. Generate JFreeChart Bar Chart
        List<ExpenseDAO.MonthlySummary> monthlySummaries = expenseDAO.getLast6MonthsSummary();
        generateBarChart(monthlySummaries, new File(screenshotsDir, "bar_chart.png"));

        // 8. Export CSV File
        List<Expense> allExpenses = expenseDAO.getAllExpenses();
        File csvFile = new File("expenses_export.csv");
        try {
            CSVExporter.exportExpensesToCSV(allExpenses, csvFile);
            System.out.println("[CSV] Exported all data to: " + csvFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("[CSV] Failed to export CSV: " + e.getMessage());
        }

        System.out.println("\n=== Headless Generation Completed Successfully! ===");
    }

    private static void generatePieChart(List<ExpenseDAO.CategorySummary> summaries, String monthStr, File outputFile) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (ExpenseDAO.CategorySummary summary : summaries) {
            dataset.setValue(summary.getCategoryName(), summary.getTotalAmount());
        }

        JFreeChart pieChart = ChartFactory.createPieChart(
                "Expenses by Category (" + monthStr + ")",
                dataset,
                true, // Legend
                true, // Tooltips
                false // URLs
        );

        PiePlot plot = (PiePlot) pieChart.getPlot();
        
        // Premium Dark Theme styling
        pieChart.setBackgroundPaint(new java.awt.Color(30, 30, 40));
        plot.setBackgroundPaint(new java.awt.Color(40, 40, 50));
        plot.setOutlineVisible(false);

        // Apply slice colors matching the categories
        for (ExpenseDAO.CategorySummary summary : summaries) {
            try {
                plot.setSectionPaint(summary.getCategoryName(), java.awt.Color.decode(summary.getCategoryColor()));
            } catch (NumberFormatException e) {
                // fallback if color code fails to decode
            }
        }

        // Label styling
        plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        plot.setLabelPaint(java.awt.Color.WHITE);
        plot.setLabelBackgroundPaint(new java.awt.Color(50, 50, 60));
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);

        // Title and Legend styling
        pieChart.getTitle().setPaint(java.awt.Color.WHITE);
        pieChart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));

        if (pieChart.getLegend() != null) {
            pieChart.getLegend().setBackgroundPaint(new java.awt.Color(30, 30, 40));
            pieChart.getLegend().setItemPaint(java.awt.Color.WHITE);
            pieChart.getLegend().setItemFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
            pieChart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        }

        try {
            ChartUtils.saveChartAsPNG(outputFile, pieChart, 800, 500);
            System.out.println("[Chart] Saved Pie Chart to: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("[Chart] Failed to save Pie Chart: " + e.getMessage());
        }
    }

    private static void generateBarChart(List<ExpenseDAO.MonthlySummary> summaries, File outputFile) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (ExpenseDAO.MonthlySummary summary : summaries) {
            dataset.addValue(summary.getTotalAmount(), "Total Spent", summary.getMonth());
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Monthly Expenses Trend (Last 6 Months)",
                "Month",
                "Amount (₹)",
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                false, // No legend
                true, // Tooltips
                false // URLs
        );

        CategoryPlot plot = barChart.getCategoryPlot();
        
        // Premium Dark Theme styling
        barChart.setBackgroundPaint(new java.awt.Color(30, 30, 40));
        plot.setBackgroundPaint(new java.awt.Color(40, 40, 50));
        plot.setOutlineVisible(false);

        // Customize bars
        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new java.awt.Color(77, 150, 255)); // Sleek accent blue
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter()); // Flat theme

        // Gridline styling
        plot.setDomainGridlinePaint(new java.awt.Color(80, 80, 100));
        plot.setRangeGridlinePaint(new java.awt.Color(80, 80, 100));

        // Axis styling
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelPaint(java.awt.Color.WHITE);
        domainAxis.setLabelPaint(java.awt.Color.WHITE);
        domainAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        domainAxis.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));

        ValueAxis rangeAxis = plot.getRangeAxis();
        rangeAxis.setTickLabelPaint(java.awt.Color.WHITE);
        rangeAxis.setLabelPaint(java.awt.Color.WHITE);
        rangeAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        rangeAxis.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));

        // Title styling
        barChart.getTitle().setPaint(java.awt.Color.WHITE);
        barChart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));

        try {
            ChartUtils.saveChartAsPNG(outputFile, barChart, 800, 500);
            System.out.println("[Chart] Saved Bar Chart to: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("[Chart] Failed to save Bar Chart: " + e.getMessage());
        }
    }

    private static void seedDemoData() {
        ExpenseDAO expenseDAO = new ExpenseDAO();
        if (!expenseDAO.getExpensesByFilter(null, null, null).isEmpty()) {
            return; // Already has data, skip seeding
        }

        // Seed mock expenses in Rupees (₹) - simplified subset
        // Food & Dining (1)
        expenseDAO.insertExpense(new Expense(1, 1250.00, "2026-06-18", "Dinner at restaurant"));
        expenseDAO.insertExpense(new Expense(1, 450.00, "2026-06-22", "Swiggy delivery"));
        expenseDAO.insertExpense(new Expense(1, 850.00, "2026-05-15", "Weekly groceries"));

        // Shopping (2)
        expenseDAO.insertExpense(new Expense(2, 5500.00, "2026-06-10", "Sneaker shoes"));
        expenseDAO.insertExpense(new Expense(2, 12500.00, "2026-05-22", "Mechanical Keyboard"));

        // Transportation (3)
        expenseDAO.insertExpense(new Expense(3, 1500.00, "2026-06-05", "Ola ride"));

        // Utilities & Bills (4)
        expenseDAO.insertExpense(new Expense(4, 3200.00, "2026-06-05", "Electricity bill"));

        // Entertainment (5)
        expenseDAO.insertExpense(new Expense(5, 1800.00, "2026-06-15", "Movie & popcorn"));
    }
}
