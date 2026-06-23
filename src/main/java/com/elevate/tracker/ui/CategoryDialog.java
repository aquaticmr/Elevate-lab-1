package com.elevate.tracker.ui;

import com.elevate.tracker.model.Category;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

public class CategoryDialog extends Dialog<Category> {

    private final Category category;

    private TextField txtName;
    private ColorPicker colorPicker;

    public CategoryDialog(Category categoryToEdit) {
        this.category = categoryToEdit;

        setTitle(category == null ? "Add Category" : "Edit Category");

        DialogPane dialogPane = getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        dialogPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");

        ButtonType btnTypeSave = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnTypeCancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(btnTypeSave, btnTypeCancel);

        Button btnSave = (Button) dialogPane.lookupButton(btnTypeSave);
        btnSave.getStyleClass().add("button");

        Button btnCancel = (Button) dialogPane.lookupButton(btnTypeCancel);
        btnCancel.getStyleClass().add("button-secondary");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(16);
        grid.setPadding(new Insets(20, 150, 10, 10));

        txtName = new TextField();
        txtName.setPromptText("Category name");

        colorPicker = new ColorPicker(Color.valueOf("#4D96FF"));
        colorPicker.setMaxWidth(Double.MAX_VALUE);

        Label lblName = new Label("Name:");
        lblName.setTextFill(Color.WHITE);
        Label lblColor = new Label("Color:");
        lblColor.setTextFill(Color.WHITE);

        grid.add(lblName, 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(lblColor, 0, 1);
        grid.add(colorPicker, 1, 1);

        dialogPane.setContent(grid);

        if (category != null) {
            txtName.setText(category.getName());
            try {
                colorPicker.setValue(Color.valueOf(category.getColor()));
            } catch (Exception e) {
                colorPicker.setValue(Color.GRAY);
            }
        }

        setResultConverter(dialogButton -> {
            if (dialogButton == btnTypeSave) {
                String name = txtName.getText().trim();
                Color color = colorPicker.getValue();

                if (name.isEmpty()) {
                    showWarning("Validation Error", "Please enter a category name.");
                    return null;
                }

                String hexColor = toHex(color);

                Category cat = (category == null) ? new Category() : category;
                cat.setName(name);
                cat.setColor(hexColor);
                return cat;
            }
            return null;
        });
    }

    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        DialogPane alertPane = alert.getDialogPane();
        alertPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        alertPane.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
        alert.showAndWait();
    }
}
