package com.elevate.tracker.ui;

import com.elevate.tracker.dao.CategoryDAO;
import com.elevate.tracker.dao.ExpenseDAO;
import com.elevate.tracker.model.Category;
import com.elevate.tracker.model.Expense;
import com.elevate.tracker.util.CSVExporter;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ExpensesView extends VBox {

    private final MainLayout mainLayout;
    private final ExpenseDAO expenseDAO;
    private final CategoryDAO categoryDAO;

    private TableView<Expense> table;
    private TextField txtSearch;
    private ComboBox<Category> comboCategoryFilter;
    private ComboBox<String> comboMonthFilter;

    private Button btnEdit;
    private Button btnDelete;

    private final ObservableList<Expense> expenseList = FXCollections.observableArrayList();

    public ExpensesView(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
        this.expenseDAO = new ExpenseDAO();
        this.categoryDAO = new CategoryDAO();

        this.setSpacing(20);
        this.setPadding(Theme.PADDING_LARGE);

        initHeader();
        initControls();
        initTable();

        refreshData();
    }

    private void initHeader() {
        VBox header = new VBox(4);
        Label title = Theme.createTitle("Expenses Manager");
        Label subtitle = Theme.createSubtitle("View, search, and manage your detailed transaction history");
        header.getChildren().addAll(title, subtitle);
        this.getChildren().add(header);
    }

    private void initControls() {
        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);
        controlRow.setMaxWidth(Double.MAX_VALUE);

        // Search Field
        txtSearch = new TextField();
        txtSearch.setPromptText("Search expenses...");
        txtSearch.setPrefWidth(220);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> filterExpenses());

        // Category Filter
        comboCategoryFilter = new ComboBox<>();
        comboCategoryFilter.setPromptText("Category");
        comboCategoryFilter.setPrefWidth(160);
        comboCategoryFilter.setOnAction(e -> filterExpenses());

        // Month Filter
        comboMonthFilter = new ComboBox<>();
        comboMonthFilter.setPromptText("Month");
        comboMonthFilter.setPrefWidth(120);
        comboMonthFilter.setOnAction(e -> filterExpenses());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Action Buttons
        Button btnAdd = new Button("➕ Add Expense");
        btnAdd.setOnAction(e -> handleAddExpense());

        btnEdit = new Button("✏️ Edit");
        btnEdit.getStyleClass().add("button-secondary");
        btnEdit.setDisable(true);
        btnEdit.setOnAction(e -> handleEditExpense());

        btnDelete = new Button("🗑️ Delete");
        btnDelete.getStyleClass().add("button-danger");
        btnDelete.setDisable(true);
        btnDelete.setOnAction(e -> handleDeleteExpense());

        Button btnExport = new Button("📥 Export CSV");
        btnExport.getStyleClass().add("button-secondary");
        btnExport.setOnAction(e -> handleExportCSV());

        controlRow.getChildren().addAll(txtSearch, comboCategoryFilter, comboMonthFilter, spacer, btnAdd, btnEdit, btnDelete, btnExport);
        this.getChildren().add(controlRow);
    }

    private void initTable() {
        table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Expense, String> colDate = new TableColumn<>("Date");
        colDate.setPrefWidth(110);
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Expense, String> colCategory = new TableColumn<>("Category");
        colCategory.setPrefWidth(160);
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        // Custom cell to render category indicator dots
        colCategory.setCellFactory(column -> new TableCell<Expense, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Expense exp = getTableView().getItems().get(getIndex());
                    HBox hbox = new HBox(8);
                    hbox.setAlignment(Pos.CENTER_LEFT);
                    
                    Circle dot = new Circle(5);
                    try {
                        dot.setFill(Color.valueOf(exp.getCategoryColor()));
                    } catch (Exception e) {
                        dot.setFill(Color.GRAY);
                    }
                    
                    Label label = new Label(item);
                    label.setTextFill(Color.WHITE);
                    
                    hbox.getChildren().addAll(dot, label);
                    setGraphic(hbox);
                }
            }
        });

        TableColumn<Expense, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        // Make description column stretch to fill screen
        colDesc.setPrefWidth(300);

        TableColumn<Expense, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setPrefWidth(120);
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setCellFactory(column -> new TableCell<Expense, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("₹%,.2f", item));
                    setAlignment(Pos.CENTER_RIGHT);
                    setStyle("-fx-font-weight: bold;");
                    if (item > 5000) {
                        setTextFill(Color.valueOf("#FF6B6B")); // Color big transactions red
                    } else {
                        setTextFill(Color.valueOf("#E0E0FF"));
                    }
                }
            }
        });

        table.getColumns().addAll(colDate, colCategory, colDesc, colAmount);
        table.setItems(expenseList);

        // Listen for table selection to enable/disable edit and delete buttons
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = (newSelection != null);
            btnEdit.setDisable(!hasSelection);
            btnDelete.setDisable(!hasSelection);
        });

        table.setPlaceholder(new Label("No expenses found. Click 'Add Expense' to create one!"));
    }

    public void refreshData() {
        // Refresh Category Filter values
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(0, "All Categories", "#888888"));
        categories.addAll(categoryDAO.getAllCategories());
        
        Category currentSelectedCat = comboCategoryFilter.getValue();
        comboCategoryFilter.setItems(FXCollections.observableArrayList(categories));
        // Restore selection if still exists
        if (currentSelectedCat != null) {
            for (Category c : categories) {
                if (c.getId() == currentSelectedCat.getId()) {
                    comboCategoryFilter.setValue(c);
                    break;
                }
            }
        } else {
            comboCategoryFilter.setValue(categories.get(0));
        }

        // Refresh Month Filter values
        List<String> months = new ArrayList<>();
        months.add("All Months");
        
        List<Expense> allExpenses = expenseDAO.getAllExpenses();
        for (Expense exp : allExpenses) {
            if (exp.getDate().length() >= 7) {
                String m = exp.getDate().substring(0, 7);
                if (!months.contains(m)) {
                    months.add(m);
                }
            }
        }
        
        String currentSelectedMonth = comboMonthFilter.getValue();
        comboMonthFilter.setItems(FXCollections.observableList(months));
        if (currentSelectedMonth != null && months.contains(currentSelectedMonth)) {
            comboMonthFilter.setValue(currentSelectedMonth);
        } else {
            comboMonthFilter.setValue(months.get(0));
        }

        filterExpenses();
    }

    private void filterExpenses() {
        Category selectedCat = comboCategoryFilter.getValue();
        Integer catId = (selectedCat == null || selectedCat.getId() == 0) ? null : selectedCat.getId();

        String selectedMonth = comboMonthFilter.getValue();
        String monthQuery = (selectedMonth == null || selectedMonth.equals("All Months")) ? null : selectedMonth;

        String search = txtSearch.getText();

        List<Expense> filtered = expenseDAO.getExpensesByFilter(catId, monthQuery, search);
        expenseList.setAll(filtered);
    }

    private void handleAddExpense() {
        ExpenseDialog dialog = new ExpenseDialog(null);
        dialog.initOwner(getScene().getWindow());
        dialog.showAndWait().ifPresent(newExpense -> {
            if (expenseDAO.insertExpense(newExpense)) {
                refreshData();
            } else {
                showError("Database Error", "Could not save the expense.");
            }
        });
    }

    private void handleEditExpense() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        ExpenseDialog dialog = new ExpenseDialog(selected);
        dialog.initOwner(getScene().getWindow());
        dialog.showAndWait().ifPresent(updatedExpense -> {
            if (expenseDAO.updateExpense(updatedExpense)) {
                refreshData();
            } else {
                showError("Database Error", "Could not update the expense.");
            }
        });
    }

    private void handleDeleteExpense() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Expense");
        alert.setContentText("Are you sure you want to delete this expense of ₹" + String.format("%.2f", selected.getAmount()) + "?");
        
        DialogPane alertPane = alert.getDialogPane();
        alertPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        alertPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (expenseDAO.deleteExpense(selected.getId())) {
                    refreshData();
                } else {
                    showError("Database Error", "Could not delete the expense.");
                }
            }
        });
    }

    private void handleExportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Expenses to CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("expenses_export.csv");
        
        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                CSVExporter.exportExpensesToCSV(expenseList, file);
                
                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Export Successful");
                success.setHeaderText(null);
                success.setContentText("Successfully exported " + expenseList.size() + " records to " + file.getName());
                
                DialogPane pane = success.getDialogPane();
                pane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
                pane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
                success.showAndWait();
            } catch (Exception e) {
                showError("Export Failed", "Error saving CSV file: " + e.getMessage());
            }
        }
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        DialogPane pane = alert.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        pane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
        alert.showAndWait();
    }
}
