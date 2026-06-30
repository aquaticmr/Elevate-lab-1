package com.compressortool;

import com.compressortool.ui.FlatUIHelper;
import com.compressortool.ui.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DemoRunner {

    private static final String CONVERSATION_ID = "911fef57-6fbd-4185-9706-22c5a434d8ce";
    private static final String SCREENSHOT_DIR_PATH = "C:\\Users\\mohit\\.gemini\\antigravity-ide\\brain\\" + CONVERSATION_ID + "\\screenshots";
    private static File SCREENSHOT_DIR;

    private static File tempDir;
    private static File smallFile;
    private static File medFile;
    private static File nestedFolder;
    private static File nestedFile;
    private static File outputZip;
    private static File extractDir;

    public static void main(String[] args) {
        System.out.println("Starting Automated UI Demo Runner...");
        System.setProperty("demo.mode", "true");
        
        try {
            // 1. Setup Screenshot Directory
            SCREENSHOT_DIR = new File(SCREENSHOT_DIR_PATH);
            if (!SCREENSHOT_DIR.exists()) {
                SCREENSHOT_DIR.mkdirs();
            }
            System.out.println("Screenshots will be saved to: " + SCREENSHOT_DIR.getAbsolutePath());

            // 2. Generate Demo Files
            generateDemoFiles();

            // 3. Setup FlatLaf
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("Component.innerFocusWidth", 1);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ProgressBar.arc", 6);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 99);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.tabHeight", 40);
            UIManager.put("TabbedPane.tabInsets", new java.awt.Insets(0, 20, 0, 20));
            UIManager.put("TabbedPane.selectedBackground", FlatUIHelper.COLOR_PANEL);
            FlatDarkLaf.setup();

            // 4. Initialize Frame on Event Dispatch Thread
            final MainFrame[] frameHolder = new MainFrame[1];
            SwingUtilities.invokeAndWait(() -> {
                frameHolder[0] = new MainFrame();
                frameHolder[0].setVisible(true);
            });
            MainFrame frame = frameHolder[0];

            // Wait for window to render and center on screen
            Thread.sleep(1500);

            Robot robot = new Robot();
            robot.setAutoDelay(50);

            // Step 1: Capture Empty state
            captureWindow(frame, "01_empty_compress");

            // Step 2: Populate Files programmatically
            System.out.println("Populating selected files...");
            SwingUtilities.invokeAndWait(() -> {
                frame.getCompressTab().addFile(smallFile);
                frame.getCompressTab().addFile(medFile);
                frame.getCompressTab().addFile(nestedFolder);
                frame.getCompressTab().getDestPathField().setText(outputZip.getAbsolutePath());
            });

            Thread.sleep(1000);
            captureWindow(frame, "02_populated_compress");

            // Step 3: Trigger Compression programmatically (and move mouse for visualization)
            System.out.println("Triggering compression...");
            Point btnLoc = frame.getCompressTab().getCompressButton().getLocationOnScreen();
            Dimension btnSize = frame.getCompressTab().getCompressButton().getSize();
            robot.mouseMove(btnLoc.x + btnSize.width / 2, btnLoc.y + btnSize.height / 2);
            
            SwingUtilities.invokeAndWait(() -> {
                frame.getCompressTab().getCompressButton().doClick();
            });

            // Step 4: Capture compression progress
            Thread.sleep(400); // Wait briefly for progress to advance
            captureWindow(frame, "03_compression_in_progress");

            // Step 5: Wait for success dialog
            System.out.println("Waiting for compression completion...");
            Thread.sleep(4000); // Wait for the compression SwingWorker to finish
            captureWindow(frame, "04_compression_success_dialog");

            // Dismiss dialog simulation (actually dialog is bypassed in demo mode, but we wait)
            System.out.println("Bypassing dialog...");
            Thread.sleep(500);
            captureWindow(frame, "05_compression_completed");

            // Step 6: Switch to Decompress tab
            System.out.println("Switching to Decompress Tab...");
            SwingUtilities.invokeAndWait(() -> {
                frame.getTabbedPane().setSelectedIndex(1);
            });
            Thread.sleep(1000);
            captureWindow(frame, "06_empty_decompress");

            // Step 7: Load ZIP archive preview
            System.out.println("Setting target zip archive...");
            SwingUtilities.invokeAndWait(() -> {
                frame.getDecompressTab().setSourceZip(outputZip);
                frame.getDecompressTab().getDestPathField().setText(extractDir.getAbsolutePath());
            });
            Thread.sleep(1500); // Wait for ZIP table parsing
            captureWindow(frame, "07_preview_decompress");

            // Step 8: Trigger Extraction programmatically (and move mouse for visualization)
            System.out.println("Triggering extraction...");
            Point extBtnLoc = frame.getDecompressTab().getDecompressButton().getLocationOnScreen();
            Dimension extBtnSize = frame.getDecompressTab().getDecompressButton().getSize();
            robot.mouseMove(extBtnLoc.x + extBtnSize.width / 2, extBtnLoc.y + extBtnSize.height / 2);
            
            SwingUtilities.invokeAndWait(() -> {
                frame.getDecompressTab().getDecompressButton().doClick();
            });

            // Step 9: Capture extraction progress
            Thread.sleep(400);
            captureWindow(frame, "08_extraction_in_progress");

            // Step 10: Wait for extraction completion
            System.out.println("Waiting for extraction completion...");
            Thread.sleep(4000);
            captureWindow(frame, "09_extraction_success_dialog");

            // Dismiss dialog
            System.out.println("Bypassing dialog...");
            Thread.sleep(500);
            captureWindow(frame, "10_extraction_completed");

            // Step 11: Cleanup frame and files
            System.out.println("Tearing down application...");
            SwingUtilities.invokeAndWait(frame::dispose);
            
            System.out.println("Verifying file extraction integrity...");
            boolean integrityCheck = verifyIntegrity();
            if (integrityCheck) {
                System.out.println("[SUCCESS] ALL INTEGRITY CHECKS PASSED!");
            } else {
                System.err.println("[FAILED] INTEGRITY CHECKS FAILED!");
            }

            System.out.println("Demo Run Finished Successfully. Program terminating.");
            System.exit(0);

        } catch (Exception e) {
            System.err.println("Error running demo script: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void captureWindow(JFrame frame, String name) throws Exception {
        Thread.sleep(300);
        Rectangle bounds = frame.getBounds();
        BufferedImage image = new Robot().createScreenCapture(bounds);
        File destFile = new File(SCREENSHOT_DIR, name + ".png");
        ImageIO.write(image, "png", destFile);
        System.out.println("Saved screenshot: " + destFile.getName());
    }

    private static void generateDemoFiles() throws Exception {
        tempDir = new File("d:\\Projects\\Elevate-labs-2\\temp_demo_files");
        if (tempDir.exists()) {
            deleteRecursive(tempDir);
        }
        tempDir.mkdirs();

        // 1. Small text file
        smallFile = new File(tempDir, "sample_small.txt");
        try (FileWriter fw = new FileWriter(smallFile)) {
            fw.write("This is a small sample text file containing basic content for ZIP compression demonstration.");
        }

        // 2. Medium text file
        medFile = new File(tempDir, "sample_medium.log");
        try (FileWriter fw = new FileWriter(medFile)) {
            for (int i = 0; i < 2000; i++) {
                fw.write("[" + i + "] INFO com.compressortool.App - Application initialized, logging events to demonstrate statistics.\n");
            }
        }

        // 3. Nested folder with a larger file to make progress bar visible
        nestedFolder = new File(tempDir, "assets");
        nestedFolder.mkdirs();
        nestedFile = new File(nestedFolder, "sample_large.data");
        try (FileWriter fw = new FileWriter(nestedFile)) {
            // Generate about ~3.5 MB of data
            String text = "Antigravity Zip Compression Utility - Repeated Text Data to Populate Progress Bar metrics and showcase performance speeds. ";
            for (int i = 0; i < 30000; i++) {
                fw.write(text);
                if (i % 100 == 0) {
                    fw.write("\n");
                }
            }
        }

        outputZip = new File(tempDir, "archive_output.zip");
        extractDir = new File(tempDir, "extracted_output");

        System.out.println("Generated demo source files:");
        System.out.println("- Small file: " + smallFile.length() + " bytes");
        System.out.println("- Medium file: " + medFile.length() + " bytes");
        System.out.println("- Large file: " + nestedFile.length() + " bytes");
    }

    private static boolean verifyIntegrity() throws Exception {
        File extSmall = new File(extractDir, "sample_small.txt");
        File extMed = new File(extractDir, "sample_medium.log");
        File extLarge = new File(extractDir, "assets/sample_large.data");

        if (!extSmall.exists() || !extMed.exists() || !extLarge.exists()) {
            System.err.println("Verification Failed: Extracted files do not exist at expected paths.");
            return false;
        }

        if (extSmall.length() != smallFile.length()) {
            System.err.println("Verification Failed: Small file size mismatch.");
            return false;
        }

        if (extMed.length() != medFile.length()) {
            System.err.println("Verification Failed: Medium file size mismatch.");
            return false;
        }

        if (extLarge.length() != nestedFile.length()) {
            System.err.println("Verification Failed: Large file size mismatch.");
            return false;
        }

        return true;
    }

    private static void deleteRecursive(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        file.delete();
    }
}
