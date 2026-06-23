package com.elevate.tracker.ui;

import com.elevate.tracker.dao.CategoryDAO;
import com.elevate.tracker.model.Category;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class CategoriesView extends VBox {

    private final MainLayout mainLayout;
    private final CategoryDAO categoryDAO;

    private TableView<Category> table;
    private Button btnEdit;
    private Button btnDelete;

    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();

    public CategoriesView(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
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
        Label title = Theme.createTitle("Categories Manager");
        Label subtitle = Theme.createSubtitle("Define spending groups and select personalized color codes");
        header.getChildren().addAll(title, subtitle);
        this.getChildren().add(header);
    }

    private void initControls() {
        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);
        controlRow.setMaxWidth(Double.MAX_VALUE);

        Button btnAdd = new Button("➕ Add Category");
        btnAdd.setOnAction(e -> handleAddCategory());

        btnEdit = new Button("✏️ Edit");
        btnEdit.getStyleClass().add("button-secondary");
        btnEdit.setDisable(true);
        btnEdit.setOnAction(e -> handleEditCategory());

        btnDelete = new Button("🗑️ Delete");
        btnDelete.getStyleClass().add("button-danger");
        btnDelete.setDisable(true);
        btnDelete.setOnAction(e -> handleDeleteCategory());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        controlRow.getChildren().addAll(btnAdd, btnEdit, btnDelete, spacer);
        this.getChildren().add(controlRow);
    }

    private void initTable() {
        table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Category, String> colName = new TableColumn<>("Name");
        colName.setPrefWidth(250);
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setCellFactory(column -> new TableCell<Category, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
                }
            }
        });

        TableColumn<Category, String> colColor = new TableColumn<>("Color Badge");
        colColor.setPrefWidth(200);
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colColor.setCellFactory(column -> new TableCell<Category, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.setPadding(new Insets(4, 12, 4, 12));
                    badge.setFont(Font.font("System", FontWeight.BOLD, 12));
                    badge.setTextFill(Color.WHITE);
                    badge.setStyle("-fx-background-color: " + item + "; -fx-background-radius: 12px;");
                    setGraphic(badge);
                }
            }
        });

        table.getColumns().addAll(colName, colColor);
        table.setItems(categoryList);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = (newSelection != null);
            btnEdit.setDisable(!hasSelection);
            btnDelete.setDisable(!hasSelection);
        });

        table.setPlaceholder(new Label("No categories found. Click 'Add Category' to create one!"));
    }

    public void refreshData() {
        List<Category> categories = categoryDAO.getAllCategories();
        categoryList.setAll(categories);
    }

    private void handleAddCategory() {
        CategoryDialog dialog = new CategoryDialog(null);
        dialog.initOwner(getScene().getWindow());
        dialog.showAndWait().ifPresent(newCategory -> {
            if (categoryDAO.insertCategory(newCategory)) {
                refreshData();
            } else {
                showError("Database Error", "Could not save the category. Make sure it has a unique name.");
            }
        });
    }

    private void handleEditCategory() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        CategoryDialog dialog = new CategoryDialog(selected);
        dialog.initOwner(getScene().getWindow());
        dialog.showAndWait().ifPresent(updatedCategory -> {
            if (categoryDAO.updateCategory(updatedCategory)) {
                refreshData();
            } else {
                showError("Database Error", "Could not update the category.");
            }
        });
    }

    private void handleDeleteCategory() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Category");
        alert.setContentText("Are you sure you want to delete the category '" + selected.getName() + "'?\n\nWARNING: This will delete ALL expenses belonging to this category!");

        DialogPane alertPane = alert.getDialogPane();
        alertPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        alertPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (categoryDAO.deleteCategory(selected.getId())) {
                    refreshData();
                } else {
                    showError("Database Error", "Could not delete the category.");
                }
            }
        });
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
