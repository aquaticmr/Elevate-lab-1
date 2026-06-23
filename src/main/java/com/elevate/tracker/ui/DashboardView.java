package com.elevate.tracker.ui;

import com.elevate.tracker.dao.ExpenseDAO;
import com.elevate.tracker.model.Expense;
import javafx.collections.FXCollections;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import java.util.ArrayList;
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

    private ComboBox<String> comboMonth;
    private Button btnRefresh;

    private final SwingNode pieChartNode;
    private final SwingNode barChartNode;

    // Persist datasets to enable real-time updates without resetting SwingNode content
    private final DefaultPieDataset pieDataset = new DefaultPieDataset();
    private final DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
    private PiePlot piePlot;
    private CategoryPlot barPlot;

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
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.setMaxWidth(Double.MAX_VALUE);

        VBox titleBox = new VBox(4);
        Label title = Theme.createTitle("Financial Dashboard");
        Label subtitle = Theme.createSubtitle("Track your monthly spending, habits, and trends");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Month Filter ComboBox
        comboMonth = new ComboBox<>();
        comboMonth.setPromptText("Filter Month");
        comboMonth.setPrefWidth(140);
        comboMonth.setOnAction(e -> updateMonthlyMetrics());

        // Refresh Button
        btnRefresh = new Button("🔄 Refresh");
        btnRefresh.getStyleClass().add("button-secondary");
        btnRefresh.setOnAction(e -> refreshData());

        headerRow.getChildren().addAll(titleBox, spacer, comboMonth, btnRefresh);
        this.getChildren().add(headerRow);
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

        // Create JFreeChart Pie Chart once
        JFreeChart pieChart = ChartFactory.createPieChart(
                null, 
                pieDataset,
                true,
                true,
                false
        );
        piePlot = (PiePlot) pieChart.getPlot();
        pieChart.setBackgroundPaint(new java.awt.Color(39, 39, 58, 0)); // transparent
        piePlot.setBackgroundPaint(new java.awt.Color(36, 36, 50));
        piePlot.setOutlineVisible(false);
        piePlot.setLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        piePlot.setLabelPaint(java.awt.Color.WHITE);
        piePlot.setLabelBackgroundPaint(new java.awt.Color(50, 50, 65));
        piePlot.setLabelOutlinePaint(null);
        piePlot.setLabelShadowPaint(null);

        if (pieChart.getLegend() != null) {
            pieChart.getLegend().setBackgroundPaint(new java.awt.Color(39, 39, 58, 0));
            pieChart.getLegend().setItemPaint(java.awt.Color.LIGHT_GRAY);
            pieChart.getLegend().setItemFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
            pieChart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
        }
        setSwingNodeContent(pieChartNode, pieChart);

        // Create JFreeChart Bar Chart once
        JFreeChart barChart = ChartFactory.createBarChart(
                null,
                null,
                null,
                barDataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                false,
                true,
                false
        );
        barPlot = barChart.getCategoryPlot();
        barChart.setBackgroundPaint(new java.awt.Color(39, 39, 58, 0)); // transparent
        barPlot.setBackgroundPaint(new java.awt.Color(36, 36, 50));
        barPlot.setOutlineVisible(false);

        org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) barPlot.getRenderer();
        renderer.setSeriesPaint(0, new java.awt.Color(77, 150, 255));
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());

        barPlot.setDomainGridlinePaint(new java.awt.Color(80, 80, 100));
        barPlot.setRangeGridlinePaint(new java.awt.Color(80, 80, 100));

        CategoryAxis domainAxis = barPlot.getDomainAxis();
        domainAxis.setTickLabelPaint(java.awt.Color.LIGHT_GRAY);
        domainAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));

        ValueAxis rangeAxis = barPlot.getRangeAxis();
        rangeAxis.setTickLabelPaint(java.awt.Color.LIGHT_GRAY);
        rangeAxis.setTickLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        
        setSwingNodeContent(barChartNode, barChart);

        // Chart Card 1 Container
        VBox pieCard = new VBox(12);
        pieCard.getStyleClass().add("glass-pane");
        pieCard.setPadding(Theme.PADDING_MEDIUM);
        HBox.setHgrow(pieCard, Priority.ALWAYS);
        pieCard.setPrefWidth(400);

        Label pieTitle = new Label("Category Breakdown");
        pieTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        pieTitle.setTextFill(Color.WHITE);
        pieCard.getChildren().addAll(pieTitle, pieChartNode);

        // Chart Card 2 Container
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
        // 1. Refresh available months in ComboBox dynamically
        List<String> months = new ArrayList<>();
        List<Expense> allExpenses = expenseDAO.getAllExpenses();
        
        for (Expense exp : allExpenses) {
            if (exp.getDate().length() >= 7) {
                String m = exp.getDate().substring(0, 7);
                if (!months.contains(m)) {
                    months.add(m);
                }
            }
        }

        String previouslySelected = comboMonth.getValue();
        comboMonth.setItems(FXCollections.observableArrayList(months));

        // Determine default month
        if (previouslySelected != null && months.contains(previouslySelected)) {
            comboMonth.setValue(previouslySelected);
        } else if (!months.isEmpty()) {
            // Default to current calendar month if present in DB, else latest month
            String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
            if (months.contains(currentMonth)) {
                comboMonth.setValue(currentMonth);
            } else {
                // Find latest month
                String latestMonth = months.get(0);
                for (String m : months) {
                    if (m.compareTo(latestMonth) > 0) {
                        latestMonth = m;
                    }
                }
                comboMonth.setValue(latestMonth);
            }
        }

        // 2. Update Charts & Cards
        updateMonthlyMetrics();
        updateHistoricalTrend();
    }

    private void updateMonthlyMetrics() {
        String selectedMonth = comboMonth.getValue();
        if (selectedMonth == null) {
            return;
        }

        // 1. Calculate Metrics
        double totalSpent = 0;
        int activeCategoriesCount = 0;
        List<ExpenseDAO.CategorySummary> categorySummaries = expenseDAO.getMonthlyCategorySummary(selectedMonth);
        
        for (ExpenseDAO.CategorySummary summary : categorySummaries) {
            totalSpent += summary.getTotalAmount();
        }
        activeCategoriesCount = categorySummaries.size();
        double budgetRemaining = MONTHLY_BUDGET - totalSpent;

        // 2. Redraw Metric Cards
        cardsContainer.getChildren().clear();

        totalSpentCard = Theme.createCard(
                "Spent this Month (" + selectedMonth + ")",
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

        // 3. Update Pie Chart Dataset (triggers JFreeChart listener automatically)
        pieDataset.clear();
        for (ExpenseDAO.CategorySummary summary : categorySummaries) {
            pieDataset.setValue(summary.getCategoryName(), summary.getTotalAmount());
        }

        // 4. Update section colors
        for (ExpenseDAO.CategorySummary summary : categorySummaries) {
            try {
                piePlot.setSectionPaint(summary.getCategoryName(), java.awt.Color.decode(summary.getCategoryColor()));
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
    }

    private void updateHistoricalTrend() {
        List<ExpenseDAO.MonthlySummary> monthlySummaries = expenseDAO.getLast6MonthsSummary();
        
        // Update Bar Chart Dataset (triggers JFreeChart listener automatically)
        barDataset.clear();
        for (ExpenseDAO.MonthlySummary summary : monthlySummaries) {
            barDataset.addValue(summary.getTotalAmount(), "Total Spent", summary.getMonth());
        }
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
