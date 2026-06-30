package com.compressortool;

import com.compressortool.ui.FlatUIHelper;
import com.compressortool.ui.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Setup modern FlatLaf Dark theme
        try {
            // Apply theme customization properties BEFORE setup
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("Component.innerFocusWidth", 1);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ProgressBar.arc", 6);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 99);
            
            // TabbedPane custom styling
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.tabHeight", 40);
            UIManager.put("TabbedPane.tabInsets", new java.awt.Insets(0, 20, 0, 20));
            UIManager.put("TabbedPane.selectedBackground", FlatUIHelper.COLOR_PANEL);
            
            // Apply dark theme
            FlatDarkLaf.setup();
            
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf theme: " + e.getMessage());
        }

        // Run UI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
