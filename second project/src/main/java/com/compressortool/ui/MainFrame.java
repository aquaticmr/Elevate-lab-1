package com.compressortool.ui;

import com.compressortool.ui.FlatUIHelper.VectorIcon;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private CompressTab compressTab;
    private DecompressTab decompressTab;
    
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JLabel speedLabel;
    private JTextArea logTextArea;
    private JScrollPane logScrollPane;
    
    private boolean isConsoleVisible = true;
    private final SimpleDateFormat logTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);

    public MainFrame() {
        super("Antigravity ZIP - File Compressor & Decompressor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 650));
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        // Main Content Panel
        JPanel contentPane = new JPanel(new BorderLayout(0, 0));
        contentPane.setBackground(FlatUIHelper.COLOR_BG);
        setContentPane(contentPane);

        // 1. Header (North)
        initHeader(contentPane);

        // 2. Tabs (Center)
        initTabs(contentPane);

        // 3. Footer (South)
        initFooter(contentPane);
        
        // Log startup message
        log("[INFO] Antigravity ZIP utility initialized successfully.");
        log("[INFO] Ready for compression/decompression operations.");
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }

    public CompressTab getCompressTab() {
        return compressTab;
    }

    public DecompressTab getDecompressTab() {
        return decompressTab;
    }

    private void initHeader(JPanel parent) {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout(15, 0));
        headerPanel.setBackground(FlatUIHelper.COLOR_PANEL);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, FlatUIHelper.COLOR_PRIMARY),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Logo / Icon
        JLabel logoLabel = new JLabel(new VectorIcon(VectorIcon.IconType.ZIP, 40, FlatUIHelper.COLOR_PRIMARY));
        headerPanel.add(logoLabel, BorderLayout.WEST);

        // Text labels (Title + Subtitle)
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Antigravity ZIP");
        titleLabel.setFont(FlatUIHelper.FONT_HEADER_TITLE);
        titleLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        
        JLabel subtitleLabel = new JLabel("High-Performance Java Desktop Compression & Extraction Utility");
        subtitleLabel.setFont(FlatUIHelper.FONT_HEADER_SUBTITLE);
        subtitleLabel.setForeground(FlatUIHelper.COLOR_TEXT_MUTED);

        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        headerPanel.add(textPanel, BorderLayout.CENTER);

        parent.add(headerPanel, BorderLayout.NORTH);
    }

    private void initTabs(JPanel parent) {
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(FlatUIHelper.COLOR_BG);
        tabbedPane.setForeground(FlatUIHelper.COLOR_TEXT);
        tabbedPane.setFont(FlatUIHelper.FONT_BOLD);
        
        // Set styling rules for JTabbedPane
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create Tabs
        compressTab = new CompressTab(this);
        decompressTab = new DecompressTab(this);

        tabbedPane.addTab("Compress Archive", new VectorIcon(VectorIcon.IconType.COMPRESS, 16, FlatUIHelper.COLOR_PRIMARY), compressTab);
        tabbedPane.addTab("Extract Archive", new VectorIcon(VectorIcon.IconType.EXTRACT, 16, FlatUIHelper.COLOR_ACCENT), decompressTab);

        parent.add(tabbedPane, BorderLayout.CENTER);
    }

    private void initFooter(JPanel parent) {
        JPanel footerPanel = new JPanel(new BorderLayout(5, 5));
        footerPanel.setBackground(FlatUIHelper.COLOR_BG);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        // --- A. Progress Section ---
        JPanel progressSection = new JPanel(new BorderLayout(5, 5));
        progressSection.setOpaque(false);
        progressSection.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel labelPanel = new JPanel(new BorderLayout());
        labelPanel.setOpaque(false);
        
        statusLabel = new JLabel("Status: Idle");
        statusLabel.setFont(FlatUIHelper.FONT_BOLD);
        statusLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        labelPanel.add(statusLabel, BorderLayout.WEST);

        speedLabel = new JLabel("");
        speedLabel.setFont(FlatUIHelper.FONT_SMALL);
        speedLabel.setForeground(FlatUIHelper.COLOR_ACCENT);
        labelPanel.add(speedLabel, BorderLayout.EAST);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(FlatUIHelper.COLOR_PRIMARY);
        progressBar.setBackground(FlatUIHelper.COLOR_PANEL);
        progressBar.setBorder(BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1));
        progressBar.setPreferredSize(new Dimension(0, 20));

        progressSection.add(labelPanel, BorderLayout.NORTH);
        progressSection.add(progressBar, BorderLayout.CENTER);
        
        footerPanel.add(progressSection, BorderLayout.NORTH);

        // --- B. Log Console ---
        JPanel consolePanel = new JPanel(new BorderLayout(5, 5));
        consolePanel.setOpaque(false);

        JPanel consoleHeader = new JPanel(new BorderLayout());
        consoleHeader.setOpaque(false);
        JLabel consoleTitle = new JLabel("Console Output Log");
        consoleTitle.setFont(FlatUIHelper.FONT_BOLD);
        consoleTitle.setForeground(FlatUIHelper.COLOR_TEXT_MUTED);
        consoleHeader.add(consoleTitle, BorderLayout.WEST);

        JButton toggleConsoleBtn = new JButton("Hide Console");
        toggleConsoleBtn.setFont(FlatUIHelper.FONT_SMALL);
        toggleConsoleBtn.setForeground(FlatUIHelper.COLOR_ACCENT);
        toggleConsoleBtn.setIcon(new VectorIcon(VectorIcon.IconType.LOG, 12, FlatUIHelper.COLOR_ACCENT));
        toggleConsoleBtn.setContentAreaFilled(false);
        toggleConsoleBtn.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        toggleConsoleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        toggleConsoleBtn.addActionListener(e -> {
            isConsoleVisible = !isConsoleVisible;
            logScrollPane.setVisible(isConsoleVisible);
            toggleConsoleBtn.setText(isConsoleVisible ? "Hide Console" : "Show Console");
            footerPanel.revalidate();
            footerPanel.repaint();
        });
        consoleHeader.add(toggleConsoleBtn, BorderLayout.EAST);
        consolePanel.add(consoleHeader, BorderLayout.NORTH);

        logTextArea = new JTextArea();
        logTextArea.setBackground(FlatUIHelper.COLOR_CONSOLE_BG);
        logTextArea.setForeground(FlatUIHelper.COLOR_TEXT);
        logTextArea.setCaretColor(FlatUIHelper.COLOR_TEXT);
        logTextArea.setEditable(false);
        logTextArea.setFont(FlatUIHelper.FONT_MONO);
        logTextArea.setMargin(new Insets(8, 8, 8, 8));

        logScrollPane = new JScrollPane(logTextArea);
        logScrollPane.setPreferredSize(new Dimension(0, 120));
        logScrollPane.setBorder(BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1));
        consolePanel.add(logScrollPane, BorderLayout.CENTER);

        footerPanel.add(consolePanel, BorderLayout.CENTER);

        parent.add(footerPanel, BorderLayout.SOUTH);
    }

    /**
     * Log messages with a timestamp prefix.
     */
    public void log(String message) {
        String timestamp = logTimeFormat.format(new Date());
        String logLine = "[" + timestamp + "] " + message;
        logTextArea.append(logLine + "\n");
        System.out.println(logLine);
        // Auto scroll to bottom
        logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
    }

    public void startTaskProgress(String statusText) {
        progressBar.setValue(0);
        progressBar.setString("0%");
        statusLabel.setText("Status: " + statusText);
        speedLabel.setText("Speed: --");
        log("[INFO] Operation started: " + statusText);
    }

    public void updateTaskProgress(double percentage, String currentFile, double speedMbPerSec) {
        int val = (int) (percentage * 100);
        progressBar.setValue(val);
        progressBar.setString(val + "%");
        
        statusLabel.setText("Status: " + currentFile);
        
        if (speedMbPerSec > 0) {
            speedLabel.setText(String.format(Locale.US, "Speed: %.2f MB/s", speedMbPerSec));
        } else {
            speedLabel.setText("Speed: Calculating...");
        }
        
        // Log file updates periodically to avoid cluttering the log console
        if (val % 10 == 0 || val == 100) {
            log("[PROGRESS] Completed: " + val + "% | " + currentFile);
        }
    }

    public void completeTaskProgress() {
        progressBar.setValue(100);
        progressBar.setString("100%");
        statusLabel.setText("Status: Operation finished.");
        speedLabel.setText("");
    }
}
