package com.compressortool.ui;

import com.compressortool.core.CompressionEngine;
import com.compressortool.ui.FlatUIHelper.VectorIcon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DecompressTab extends JPanel {

    private final MainFrame parentFrame;
    private File selectedZipFile;
    
    private JTextField srcPathField;
    private JTextField destPathField;
    private DefaultTableModel tableModel;
    private JTable previewTable;
    private JButton decompressButton;
    private JLabel previewSummaryLabel;

    public DecompressTab(MainFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(15, 15));
        setBackground(FlatUIHelper.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Source & Destination Selection Area (North)
        initSelectionArea();

        // 2. Archive Preview Table (Center)
        initPreviewArea();

        // 3. Action Area (South)
        initActionArea();
    }

    private void initSelectionArea() {
        JPanel selectionPanel = new JPanel();
        selectionPanel.setLayout(new GridBagLayout());
        selectionPanel.setBackground(FlatUIHelper.COLOR_PANEL);
        selectionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Source ZIP Input
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel srcLabel = new JLabel("Source ZIP File:");
        srcLabel.setFont(FlatUIHelper.FONT_BOLD);
        srcLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        selectionPanel.add(srcLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        srcPathField = new JTextField();
        srcPathField.setBackground(FlatUIHelper.COLOR_BG);
        srcPathField.setForeground(FlatUIHelper.COLOR_TEXT);
        srcPathField.setCaretColor(FlatUIHelper.COLOR_TEXT);
        srcPathField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        srcPathField.setFont(FlatUIHelper.FONT_NORMAL);
        srcPathField.setEditable(false); // Only allow browse or drop
        selectionPanel.add(srcPathField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton browseSrcBtn = FlatUIHelper.createModernButton("Browse...", null, FlatUIHelper.COLOR_BORDER, FlatUIHelper.COLOR_BORDER.brighter());
        browseSrcBtn.addActionListener(e -> chooseSourceZip());
        selectionPanel.add(browseSrcBtn, gbc);

        // Destination Folder Input
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel destLabel = new JLabel("Extract To Folder:");
        destLabel.setFont(FlatUIHelper.FONT_BOLD);
        destLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        selectionPanel.add(destLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        destPathField = new JTextField();
        destPathField.setBackground(FlatUIHelper.COLOR_BG);
        destPathField.setForeground(FlatUIHelper.COLOR_TEXT);
        destPathField.setCaretColor(FlatUIHelper.COLOR_TEXT);
        destPathField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        destPathField.setFont(FlatUIHelper.FONT_NORMAL);
        selectionPanel.add(destPathField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton browseDestBtn = FlatUIHelper.createModernButton("Browse...", null, FlatUIHelper.COLOR_BORDER, FlatUIHelper.COLOR_BORDER.brighter());
        browseDestBtn.addActionListener(e -> chooseDestDirectory());
        selectionPanel.add(browseDestBtn, gbc);

        // Enable Drag & Drop of ZIP file onto text field
        srcPathField.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
            }

            @SuppressWarnings("unchecked")
            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) return false;
                try {
                    List<File> files = (List<File>) support.getTransferable().getTransferData(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
                    if (!files.isEmpty()) {
                        File f = files.get(0);
                        if (f.getName().toLowerCase().endsWith(".zip")) {
                            setSourceZip(f);
                            return true;
                        } else {
                            FlatUIHelper.showMessage(DecompressTab.this, "Please drop a valid .zip file.", "Invalid File Type", JOptionPane.WARNING_MESSAGE);
                        }
                    }
                } catch (Exception e) {
                    parentFrame.log("[ERROR] Drag & Drop ZIP failed: " + e.getMessage());
                }
                return false;
            }
        });

        add(selectionPanel, BorderLayout.NORTH);
    }

    private void initPreviewArea() {
        String[] columnNames = {"Name", "Type", "Size", "Compressed", "Ratio", "Date Modified"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // View-only preview table
            }
        };

        previewTable = new JTable(tableModel);
        previewTable.setBackground(FlatUIHelper.COLOR_PANEL);
        previewTable.setForeground(FlatUIHelper.COLOR_TEXT);
        previewTable.setFont(FlatUIHelper.FONT_NORMAL);
        previewTable.setRowHeight(28);
        previewTable.setShowGrid(false);
        previewTable.setFillsViewportHeight(true);
        previewTable.getTableHeader().setBackground(FlatUIHelper.COLOR_BG);
        previewTable.getTableHeader().setForeground(FlatUIHelper.COLOR_TEXT);
        previewTable.getTableHeader().setFont(FlatUIHelper.FONT_BOLD);
        
        // Setup row selection colors
        previewTable.setSelectionBackground(FlatUIHelper.COLOR_PRIMARY);
        previewTable.setSelectionForeground(Color.WHITE);

        // Customize columns
        previewTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        previewTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        previewTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        previewTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        previewTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        previewTable.getColumnModel().getColumn(5).setPreferredWidth(130);

        JScrollPane scrollPane = new JScrollPane(previewTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1));
        scrollPane.getViewport().setBackground(FlatUIHelper.COLOR_PANEL);
        
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(FlatUIHelper.COLOR_BG);
        
        JPanel labelPanel = new JPanel(new BorderLayout());
        labelPanel.setBackground(FlatUIHelper.COLOR_BG);
        JLabel tableTitle = new JLabel("Archive Contents Preview");
        tableTitle.setFont(FlatUIHelper.FONT_BOLD);
        tableTitle.setForeground(FlatUIHelper.COLOR_TEXT);
        labelPanel.add(tableTitle, BorderLayout.WEST);
        
        previewSummaryLabel = new JLabel("No ZIP archive loaded.");
        previewSummaryLabel.setFont(FlatUIHelper.FONT_SMALL);
        previewSummaryLabel.setForeground(FlatUIHelper.COLOR_TEXT_MUTED);
        labelPanel.add(previewSummaryLabel, BorderLayout.EAST);

        centerPanel.add(labelPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private void initActionArea() {
        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(FlatUIHelper.COLOR_BG);
        
        decompressButton = FlatUIHelper.createModernButton(
                "Extract All",
                new VectorIcon(VectorIcon.IconType.EXTRACT, 18, Color.WHITE),
                FlatUIHelper.COLOR_PRIMARY,
                FlatUIHelper.COLOR_PRIMARY_HOVER
        );
        decompressButton.addActionListener(e -> startDecompression());
        actionPanel.add(decompressButton, BorderLayout.EAST);
        
        add(actionPanel, BorderLayout.SOUTH);
    }

    public void setSourceZip(File file) {
        if (file == null || !file.exists()) return;
        this.selectedZipFile = file;
        srcPathField.setText(file.getAbsolutePath());
        
        // Auto suggest extract directory
        File parent = file.getParentFile();
        if (parent != null) {
            String folderName = file.getName();
            if (folderName.contains(".")) {
                folderName = folderName.substring(0, folderName.lastIndexOf('.'));
            }
            destPathField.setText(new File(parent, folderName).getAbsolutePath());
        }
        
        loadZipPreview();
    }

    private void chooseSourceZip() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setDialogTitle("Select ZIP Archive to Extract");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("ZIP Archives (*.zip)", "zip"));
        
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            setSourceZip(chooser.getSelectedFile());
        }
    }

    private void chooseDestDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Destination Directory");
        if (!destPathField.getText().trim().isEmpty()) {
            chooser.setSelectedFile(new File(destPathField.getText().trim()));
        }
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            destPathField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void loadZipPreview() {
        tableModel.setRowCount(0);
        parentFrame.log("[INFO] Loading metadata for archive: " + selectedZipFile.getAbsolutePath());
        
        try {
            List<CompressionEngine.ZipEntryMetadata> entries = CompressionEngine.getZipEntries(selectedZipFile);
            long totalUncompressedSize = 0;
            long totalCompressedSize = 0;
            int filesCount = 0;
            int dirsCount = 0;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

            for (CompressionEngine.ZipEntryMetadata entry : entries) {
                String type = entry.isDirectory ? "Folder" : "File";
                String originalSizeStr = entry.isDirectory ? "--" : CompressionEngine.formatSize(entry.size);
                String compressedSizeStr = entry.isDirectory ? "--" : CompressionEngine.formatSize(entry.compressedSize);
                
                String ratioStr = "--";
                if (!entry.isDirectory && entry.size > 0) {
                    double ratio = ((double) entry.compressedSize / entry.size) * 100.0;
                    ratioStr = String.format(Locale.US, "%.1f%%", ratio);
                }

                String modifiedDate = sdf.format(new Date(entry.time));

                tableModel.addRow(new Object[]{
                        entry.name,
                        type,
                        originalSizeStr,
                        compressedSizeStr,
                        ratioStr,
                        modifiedDate
                });

                if (entry.isDirectory) {
                    dirsCount++;
                } else {
                    filesCount++;
                    totalUncompressedSize += entry.size;
                    totalCompressedSize += entry.compressedSize;
                }
            }

            previewSummaryLabel.setText(String.format(Locale.US,
                    "Folders: %d | Files: %d | Size: %s (Comp: %s)",
                    dirsCount,
                    filesCount,
                    CompressionEngine.formatSize(totalUncompressedSize),
                    CompressionEngine.formatSize(totalCompressedSize)
            ));
            
            parentFrame.log("[INFO] Archive metadata loaded. Total files: " + filesCount + ", directories: " + dirsCount);

        } catch (Exception e) {
            parentFrame.log("[ERROR] Failed to load archive preview: " + e.getMessage());
            previewSummaryLabel.setText("Failed to load archive preview.");
            FlatUIHelper.showMessage(this, "Failed to read ZIP archive: " + e.getMessage(), "Read Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startDecompression() {
        if (selectedZipFile == null || !selectedZipFile.exists()) {
            FlatUIHelper.showMessage(this, "Please select a valid source ZIP archive file.", "No Archive Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String destPath = destPathField.getText().trim();
        if (destPath.isEmpty()) {
            FlatUIHelper.showMessage(this, "Please specify the destination directory.", "No Destination Specified", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File destDir = new File(destPath);

        // Run in background
        setInputsEnabled(false);
        parentFrame.startTaskProgress("Extracting ZIP archive...");

        SwingWorker<Void, Object> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                parentFrame.log("[INFO] Starting extraction of: " + selectedZipFile.getAbsolutePath());
                parentFrame.log("[INFO] Extracting to target folder: " + destDir.getAbsolutePath());
                
                CompressionEngine.decompress(selectedZipFile, destDir, new CompressionEngine.ProgressListener() {
                    @Override
                    public void onProgress(double percentage, String currentFile, long bytesProcessed, long totalBytes, double speedMbPerSec) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.updateTaskProgress(percentage, "Extracting: " + currentFile, speedMbPerSec);
                        });
                    }

                    @Override
                    public void onComplete(CompressionEngine.CompressionStats stats) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.log("[SUCCESS] Extraction Completed Successfully!");
                            parentFrame.log("-----------------------------------------");
                            parentFrame.log(stats.toString());
                            parentFrame.log("-----------------------------------------");
                            
                            parentFrame.completeTaskProgress();
                            setInputsEnabled(true);
                            FlatUIHelper.showMessage(DecompressTab.this, 
                                "ZIP file extracted successfully!\nExtracted to: " + destDir.getAbsolutePath(), 
                                "Extraction Completed", JOptionPane.INFORMATION_MESSAGE);
                        });
                    }

                    @Override
                    public void onError(String message, Throwable t) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.log("[ERROR] Extraction failed: " + message);
                            t.printStackTrace();
                            parentFrame.completeTaskProgress();
                            setInputsEnabled(true);
                            FlatUIHelper.showMessage(DecompressTab.this, "Error during extraction: " + message, "Extraction Error", JOptionPane.ERROR_MESSAGE);
                        });
                    }
                });
                return null;
            }
        };

        worker.execute();
    }

    private void setInputsEnabled(boolean enabled) {
        decompressButton.setEnabled(enabled);
        destPathField.setEnabled(enabled);
        srcPathField.setEnabled(enabled);
    }

    public JButton getDecompressButton() {
        return decompressButton;
    }

    public JTextField getDestPathField() {
        return destPathField;
    }

    public JTextField getSrcPathField() {
        return srcPathField;
    }

    public File getSelectedZipFile() {
        return selectedZipFile;
    }
}
