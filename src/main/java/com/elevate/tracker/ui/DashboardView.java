package com.elevate.tracker.ui;

import com.elevate.tracker.dao.ExpenseDAO;
import com.elevate.tracker.model.Expense;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DashboardView extends VBox {

    private final MainLayout mainLayout;
    private final ExpenseDAO expenseDAO;

    private HBox cardsContainer;
    private HBox chartsContainer;

    private VBox totalSpentCard;
    private VBox budgetCard;
    private VBox categoriesCard;

    private final SwingNode pieChartNode;
    private final SwingNode barChartNode;

    private static final double MONTHLY_BUDGET = 50000.0;

    public DashboardView(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
        this.expenseDAO = new ExpenseDAO();
        
        this.pieChartNode = new SwingNode();
        this.barChartNode = new SwingNode();

        this.setSpacing(24);
        this.setPadding(Theme.PADDING_LARGE);
        
        initHeader();
        initCards();
        initCharts();
        
        refreshData();
    }

    private void initHeader() {
        VBox header = new VBox(4);
        Label title = Theme.createTitle("Financial Dashboard");
        Label subtitle = Theme.createSubtitle("Track your monthly spending, habits, and trends");
        header.getChildren().addAll(title, subtitle);
        this.getChildren().add(header);
    }

    private void initCards() {
        cardsContainer = new HBox(20);
        cardsContainer.setMaxWidth(Double.MAX_VALUE);
        this.getChildren().add(cardsContainer);
    }

    private void initCharts() {
        chartsContainer = new HBox(20);
        chartsContainer.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(chartsContainer, Priority.ALWAYS);

        // Chart Card 1: Pie Chart Container
        VBox pieCard = new VBox(12);
        pieCard.getStyleClass().add("glass-pane");
        pieCard.setPadding(Theme.PADDING_MEDIUM);
        HBox.setHgrow(pieCard, Priority.ALWAYS);
        pieCard.setPrefWidth(400);

        Label pieTitle = new Label("Category Breakdown");
        pieTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        pieTitle.setTextFill(Color.WHITE);
        pieCard.getChildren().addAll(pieTitle, pieChartNode);

        // Chart Card 2: Bar Chart Container
        VBox barCard = new VBox(12);
        barCard.getStyleClass().add("glass-pane");
        barCard.setPadding(Theme.PADDING_MEDIUM);
        HBox.setHgrow(barCard, Priority.ALWAYS);
        barCard.setPrefWidth(400);

        Label barTitle = new Label("Monthly Trend");
        barTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        barTitle.setTextFill(Color.WHITE);
        barCard.getChildren().addAll(barTitle, barChartNode);

        chartsContainer.getChildren().addAll(pieCard, barCard);
        this.getChildren().add(chartsContainer);
    }

    public void refreshData() {
        // Find correct analysis month (current, or latest in DB if current is empty and DB has records)
        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
        List<Expense> allExpenses = expenseDAO.getAllExpenses();
        
        if (!allExpenses.isEmpty()) {
            boolean hasCurrentMonthData = false;
            for (Expense exp : allExpenses) {
                if (exp.getDate().startsWith(currentMonth)) {
                    hasCurrentMonthData = true;
                    break;
                }
            }
            // If no data this month, look for the most recent month in the DB to populate the dashboard initial state
            if (!hasCurrentMonthData) {
                String maxDate = "";
                for (Expense exp : allExpenses) {
                    if (exp.getDate().compareTo(maxDate) > 0) {
                        maxDate = exp.getDate();
                    }
                }
                if (maxDate.length() >= 7) {
                    currentMonth = maxDate.substring(0, 7);
                }
            }
        }

        // 1. Calculate Metrics
        double totalSpent = 0;
        int activeCategoriesCount = 0;
        List<ExpenseDAO.CategorySummary> categorySummaries = expenseDAO.getMonthlyCategorySummary(currentMonth);
        for (ExpenseDAO.CategorySummary summary : categorySummaries) {
            totalSpent += summary.getTotalAmount();
        }
        activeCategoriesCount = categorySummaries.size();
        double budgetRemaining = MONTHLY_BUDGET - totalSpent;

        // 2. Clear and Redraw Cards
        cardsContainer.getChildren().clear();

        totalSpentCard = Theme.createCard(
                "Spent this Month (" + currentMonth + ")",
                String.format("₹%,.2f", totalSpent),
                "💸",
                "#FF5E62", "#FF9966"
        );

        String budgetColorStart = budgetRemaining >= 0 ? "#11998e" : "#cb2d3e";
        String budgetColorEnd = budgetRemaining >= 0 ? "#38ef7d" : "#ef473a";
        budgetCard = Theme.createCard(
                "Remaining Budget",
                String.format("₹%,.2f", budgetRemaining),
                budgetRemaining >= 0 ? "✅" : "⚠️",
                budgetColorStart, budgetColorEnd
        );

        categoriesCard = Theme.createCard(
                "Active Categories",
                String.valueOf(activeCategoriesCount),
                "🏷️",
                "#7F00FF", "#E100FF"
        );

        cardsContainer.getChildren().addAll(totalSpentCard, budgetCard, categoriesCard);

        // 3. Render JFreeChart Pie Chart
        renderPieChart(categorySummaries, currentMonth);

        // 4. Render JFreeChart Bar Chart
        List<ExpenseDAO.MonthlySummary> monthlySummaries = expenseDAO.getLast6MonthsSummary();
        renderBarChart(monthlySummaries);
    }

    private void renderPieChart(List<ExpenseDAO.CategorySummary> summaries, String monthStr) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (ExpenseDAO.CategorySummary summary : summaries) {
            dataset.setValue(summary.getCategoryName(), summary.getTotalAmount());
        }

        JFreeChart pieChart = ChartFactory.createPieChart(
                null, // No internal title (using JavaFX label)
                dataset,
                true,
                true,
                false
        );

        PiePlot plot = (PiePlot) pieChart.getPlot();
        pieChart.setBackgroundPaint(new java.awt.Color(39, 39, 58, 0)); // transparent background
        plot.setBackgroundPaint(new java.awt.Color(36, 36, 50));
        plot.setOutlineVisible(false);

        // Custom slice colors
        for (ExpenseDAO.CategorySummary summary : summaries) {
            try {
                plot.setSectionPaint(summary.getCategoryName(), java.awt.Color.decode(summary.getCategoryColor()));
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }

        plot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        plot.setLabelPaint(java.awt.Color.WHITE);
        plot.setLabelBackgroundPaint(new java.awt.Color(50, 50, 65));
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);

        if (pieChart.getLegend() != null) {
            pieChart.getLegend().setBackgroundPaint(new java.awt.Color(39, 39, 58, 0));
            pieChart.getLegend().setItemPaint(java.awt.Color.LIGHT_GRAY);
            pieChart.getLegend().setItemFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
            pieChart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        }

        setSwingNodeContent(pieChartNode, pieChart);
    }

    private void renderBarChart(List<ExpenseDAO.MonthlySummary> summaries) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (ExpenseDAO.MonthlySummary summary : summaries) {
            dataset.addValue(summary.getTotalAmount(), "Total Spent", summary.getMonth());
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                null,
                null,
                null,
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        CategoryPlot plot = barChart.getCategoryPlot();
        barChart.setBackgroundPaint(new java.awt.Color(39, 39, 58, 0)); // transparent background
        plot.setBackgroundPaint(new java.awt.Color(36, 36, 50));
        plot.setOutlineVisible(false);

        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new java.awt.Color(77, 150, 255));
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());

        plot.setDomainGridlinePaint(new java.awt.Color(80, 80, 100));
        plot.setRangeGridlinePaint(new java.awt.Color(80, 80, 100));

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelPaint(java.awt.Color.LIGHT_GRAY);
        domainAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));

        ValueAxis rangeAxis = plot.getRangeAxis();
        rangeAxis.setTickLabelPaint(java.awt.Color.LIGHT_GRAY);
        rangeAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));

        setSwingNodeContent(barChartNode, barChart);
    }

    private void setSwingNodeContent(final SwingNode swingNode, final JFreeChart chart) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            org.jfree.chart.ChartPanel panel = new org.jfree.chart.ChartPanel(chart);
            panel.setPreferredSize(new java.awt.Dimension(380, 280));
            panel.setBackground(new java.awt.Color(36, 36, 50));
            swingNode.setContent(panel);
        });
    }
}
