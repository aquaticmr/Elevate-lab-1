package com.elevate.tracker.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Theme {
    // Cohesive Premium Colors
    public static final String COLOR_BG = "#1E1E2A";
    public static final String COLOR_SIDEBAR = "#151522";
    public static final String COLOR_CARD = "#27273A";
    public static final String COLOR_ACCENT = "#4D96FF";
    public static final String COLOR_TEXT_PRIMARY = "#FFFFFF";
    public static final String COLOR_TEXT_SECONDARY = "#A0A0B5";
    public static final String COLOR_BORDER = "#3E3E55";

    public static final Insets PADDING_LARGE = new Insets(24);
    public static final Insets PADDING_MEDIUM = new Insets(16);
    public static final Insets PADDING_SMALL = new Insets(8);

    public static Label createTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 24));
        label.setTextFill(Color.valueOf(COLOR_TEXT_PRIMARY));
        return label;
    }

    public static Label createSubtitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.NORMAL, 14));
        label.setTextFill(Color.valueOf(COLOR_TEXT_SECONDARY));
        return label;
    }

    public static VBox createCard(String titleText, String valueText, String icon, String gradientStart, String gradientEnd) {
        VBox card = new VBox(8);
        card.setPadding(PADDING_MEDIUM);
        card.setPrefWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        
        // Dynamic gradient style for cards
        card.setStyle(String.format("-fx-background-color: linear-gradient(to bottom right, %s, %s); " +
                "-fx-background-radius: 16px; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 4); " +
                "-fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 16px; -fx-border-width: 1px;", 
                gradientStart, gradientEnd));

        HBox header = new HBox();
        header.setMaxWidth(Double.MAX_VALUE);
        Label title = new Label(titleText);
        title.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        title.setTextFill(Color.valueOf("#E0E0FF"));
        
        Label emoji = new Label(icon);
        emoji.setFont(Font.font("System", 20));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(title, spacer, emoji);

        Label value = new Label(valueText);
        value.setFont(Font.font("System", FontWeight.BOLD, 28));
        value.setTextFill(Color.WHITE);

        card.getChildren().addAll(header, value);
        return card;
    }
}
