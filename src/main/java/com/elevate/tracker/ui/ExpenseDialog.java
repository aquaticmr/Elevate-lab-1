package com.elevate.tracker.ui;

import com.elevate.tracker.dao.CategoryDAO;
import com.elevate.tracker.model.Category;
import com.elevate.tracker.model.Expense;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExpenseDialog extends Dialog<Expense> {

    private final Expense expense; // Null if adding, non-null if editing
    private final CategoryDAO categoryDAO;

    private TextField txtAmount;
    private ComboBox<Category> comboCategory;
    private DatePicker dpDate;
    private TextField txtDescription;

    public ExpenseDialog(Expense expenseToEdit) {
        this.expense = expenseToEdit;
        this.categoryDAO = new CategoryDAO();

        setTitle(expense == null ? "Add New Expense" : "Edit Expense");
        
        DialogPane dialogPane = getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
        
        // Buttons
        ButtonType btnTypeSave = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnTypeCancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(btnTypeSave, btnTypeCancel);

        // Customize Dialog Buttons styling to fit theme
        Button btnSave = (Button) dialogPane.lookupButton(btnTypeSave);
        btnSave.getStyleClass().add("button");
        
        Button btnCancel = (Button) dialogPane.lookupButton(btnTypeCancel);
        btnCancel.getStyleClass().add("button-secondary");

        // Layout
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(16);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Form Controls
        txtAmount = new TextField();
        txtAmount.setPromptText("0.00");
        
        comboCategory = new ComboBox<>();
        List<Category> categories = categoryDAO.getAllCategories();
        comboCategory.setItems(FXCollections.observableArrayList(categories));
        comboCategory.setPromptText("Select Category");
        comboCategory.setMaxWidth(Double.MAX_VALUE);

        dpDate = new DatePicker(LocalDate.now());
        dpDate.setPromptText("YYYY-MM-DD");
        dpDate.setMaxWidth(Double.MAX_VALUE);

        txtDescription = new TextField();
        txtDescription.setPromptText("Description (optional)");

        // Labels
        Label lblAmount = new Label("Amount (₹):");
        lblAmount.setTextFill(Color.WHITE);
        Label lblCategory = new Label("Category:");
        lblCategory.setTextFill(Color.WHITE);
        Label lblDate = new Label("Date:");
        lblDate.setTextFill(Color.WHITE);
        Label lblDesc = new Label("Description:");
        lblDesc.setTextFill(Color.WHITE);

        grid.add(lblAmount, 0, 0);
        grid.add(txtAmount, 1, 0);
        grid.add(lblCategory, 0, 1);
        grid.add(comboCategory, 1, 1);
        grid.add(lblDate, 0, 2);
        grid.add(dpDate, 1, 2);
        grid.add(lblDesc, 0, 3);
        grid.add(txtDescription, 1, 3);

        dialogPane.setContent(grid);

        // Prepopulate if editing
        if (expense != null) {
            txtAmount.setText(String.valueOf(expense.getAmount()));
            txtDescription.setText(expense.getDescription());
            
            // Set date
            try {
                LocalDate date = LocalDate.parse(expense.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                dpDate.setValue(date);
            } catch (Exception e) {
                dpDate.setValue(LocalDate.now());
            }

            // Select category
            for (Category c : categories) {
                if (c.getId() == expense.getCategoryId()) {
                    comboCategory.setValue(c);
                    break;
                }
            }
        }

        // Result Converter
        setResultConverter(dialogButton -> {
            if (dialogButton == btnTypeSave) {
                try {
                    double amount = Double.parseDouble(txtAmount.getText().trim());
                    Category selectedCat = comboCategory.getValue();
                    LocalDate selectedDate = dpDate.getValue();
                    String description = txtDescription.getText().trim();

                    if (selectedCat == null) {
                        showWarning("Validation Error", "Please select a category.");
                        return null;
                    }

                    if (selectedDate == null) {
                        showWarning("Validation Error", "Please pick a date.");
                        return null;
                    }

                    if (amount <= 0) {
                        showWarning("Validation Error", "Amount must be greater than zero.");
                        return null;
                    }

                    String dateStr = selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                    Expense exp = (expense == null) ? new Expense() : expense;
                    exp.setCategoryId(selectedCat.getId());
                    exp.setCategoryName(selectedCat.getName());
                    exp.setCategoryColor(selectedCat.getColor());
                    exp.setAmount(amount);
                    exp.setDate(dateStr);
                    exp.setDescription(description.isEmpty() ? null : description);
                    
                    return exp;
                } catch (NumberFormatException e) {
                    showWarning("Validation Error", "Please enter a valid amount.");
                    return null;
                }
            }
            return null;
        });
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        // Style alert
        DialogPane alertPane = alert.getDialogPane();
        alertPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        alertPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
        alert.showAndWait();
    }
}
