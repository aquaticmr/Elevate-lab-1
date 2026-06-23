package com.elevate.tracker;

import com.elevate.tracker.util.HeadlessReportGenerator;
import javafx.application.Application;

public class Main {
    public static void main(String[] args) {
        boolean headless = false;
        for (String arg : args) {
            if ("--headless".equalsIgnoreCase(arg)) {
                headless = true;
                break;
            }
        }

        if (headless) {
            HeadlessReportGenerator.run();
        } else {
            // Launch interactive GUI
            Application.launch(App.class, args);
        }
    }
}
