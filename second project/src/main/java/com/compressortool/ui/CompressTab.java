package com.compressortool.ui;

import com.compressortool.core.CompressionEngine;
import com.compressortool.ui.FlatUIHelper.DashedRoundBorder;
import com.compressortool.ui.FlatUIHelper.VectorIcon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;

public class CompressTab extends JPanel {

    private final MainFrame parentFrame;
    private final List<File> selectedFiles = new ArrayList<>();
    
    private DefaultTableModel tableModel;
    private JTable filesTable;
    private JTextField destPathField;
    private JSlider levelSlider;
    private JLabel sliderLabel;
    private JButton compressButton;
    private JPanel dropAreaPanel;

    public CompressTab(MainFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(15, 15));
        setBackground(FlatUIHelper.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Drag & Drop Area
        initDropArea();
        add(dropAreaPanel, BorderLayout.NORTH);

        // 2. Table Area (Center)
        initTableArea();
        
        // 3. Options & Run Area (South)
        initOptionsArea();
    }

    private void initDropArea() {
        dropAreaPanel = new JPanel();
        dropAreaPanel.setLayout(new GridBagLayout());
        dropAreaPanel.setBackground(FlatUIHelper.COLOR_PANEL);
        dropAreaPanel.setPreferredSize(new Dimension(0, 110));
        
        // Dashed border
        float[] dash = {6.0f, 4.0f};
        dropAreaPanel.setBorder(new DashedRoundBorder(FlatUIHelper.COLOR_BORDER, 2, 12, dash));
        dropAreaPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Layout contents inside drop area
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel iconLabel = new JLabel(new VectorIcon(VectorIcon.IconType.FOLDER, 36, FlatUIHelper.COLOR_ACCENT));
        dropAreaPanel.add(iconLabel, gbc);

        gbc.gridy = 1;
        JLabel titleLabel = new JLabel("Drag & Drop Files or Folders Here");
        titleLabel.setFont(FlatUIHelper.FONT_BOLD);
        titleLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        dropAreaPanel.add(titleLabel, gbc);

        gbc.gridy = 2;
        JLabel subLabel = new JLabel("Or click to browse standard file chooser");
        subLabel.setFont(FlatUIHelper.FONT_SMALL);
        subLabel.setForeground(FlatUIHelper.COLOR_TEXT_MUTED);
        dropAreaPanel.add(subLabel, gbc);

        // Drag and Drop support
        dropAreaPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @SuppressWarnings("unchecked")
            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) return false;
                try {
                    List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    for (File f : files) {
                        addFile(f);
                    }
                    suggestDestPath();
                    return true;
                } catch (Exception e) {
                    parentFrame.log("[ERROR] Drag & Drop failed: " + e.getMessage());
                }
                return false;
            }
        });

        // Click to browse support
        dropAreaPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chooseFiles();
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                dropAreaPanel.setBackground(FlatUIHelper.COLOR_PANEL.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                dropAreaPanel.setBackground(FlatUIHelper.COLOR_PANEL);
            }
        });
    }

    private void initTableArea() {
        String[] columnNames = {"Name", "Type", "Size", "Path", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Only Action column is editable (delete button)
            }
        };

        filesTable = new JTable(tableModel);
        filesTable.setBackground(FlatUIHelper.COLOR_PANEL);
        filesTable.setForeground(FlatUIHelper.COLOR_TEXT);
        filesTable.setFont(FlatUIHelper.FONT_NORMAL);
        filesTable.setRowHeight(32);
        filesTable.setShowGrid(false);
        filesTable.setFillsViewportHeight(true);
        filesTable.getTableHeader().setBackground(FlatUIHelper.COLOR_BG);
        filesTable.getTableHeader().setForeground(FlatUIHelper.COLOR_TEXT);
        filesTable.getTableHeader().setFont(FlatUIHelper.FONT_BOLD);
        
        // Setup row selection colors
        filesTable.setSelectionBackground(FlatUIHelper.COLOR_PRIMARY);
        filesTable.setSelectionForeground(Color.WHITE);

        // Customize columns
        filesTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        filesTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        filesTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        filesTable.getColumnModel().getColumn(3).setPreferredWidth(250);
        filesTable.getColumnModel().getColumn(4).setPreferredWidth(60);

        // Action Column: Delete Button Renderer & Editor
        filesTable.getColumnModel().getColumn(4).setCellRenderer(new DeleteButtonRenderer());
        filesTable.getColumnModel().getColumn(4).setCellEditor(new DeleteButtonEditor());

        JScrollPane scrollPane = new JScrollPane(filesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1));
        scrollPane.getViewport().setBackground(FlatUIHelper.COLOR_PANEL);
        
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(FlatUIHelper.COLOR_BG);
        
        JPanel labelPanel = new JPanel(new BorderLayout());
        labelPanel.setBackground(FlatUIHelper.COLOR_BG);
        JLabel tableTitle = new JLabel("Selected Items");
        tableTitle.setFont(FlatUIHelper.FONT_BOLD);
        tableTitle.setForeground(FlatUIHelper.COLOR_TEXT);
        labelPanel.add(tableTitle, BorderLayout.WEST);
        
        JButton clearAllBtn = new JButton("Clear All");
        clearAllBtn.setFont(FlatUIHelper.FONT_SMALL);
        clearAllBtn.setForeground(FlatUIHelper.COLOR_DANGER);
        clearAllBtn.setContentAreaFilled(false);
        clearAllBtn.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        clearAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearAllBtn.addActionListener(e -> clearAll());
        labelPanel.add(clearAllBtn, BorderLayout.EAST);

        centerPanel.add(labelPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private void initOptionsArea() {
        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new GridBagLayout());
        optionsPanel.setBackground(FlatUIHelper.COLOR_PANEL);
        optionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FlatUIHelper.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Target Output Field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel destLabel = new JLabel("Output ZIP File:");
        destLabel.setFont(FlatUIHelper.FONT_BOLD);
        destLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        optionsPanel.add(destLabel, gbc);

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
        optionsPanel.add(destPathField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton browseBtn = FlatUIHelper.createModernButton("Browse...", null, FlatUIHelper.COLOR_BORDER, FlatUIHelper.COLOR_BORDER.brighter());
        browseBtn.addActionListener(e -> chooseDestFile());
        optionsPanel.add(browseBtn, gbc);

        // Compression Level Slider
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel levelLabel = new JLabel("Level (Deflate):");
        levelLabel.setFont(FlatUIHelper.FONT_BOLD);
        levelLabel.setForeground(FlatUIHelper.COLOR_TEXT);
        optionsPanel.add(levelLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        levelSlider = new JSlider(0, 9, 6);
        levelSlider.setBackground(FlatUIHelper.COLOR_PANEL);
        levelSlider.setPaintTicks(true);
        levelSlider.setMajorTickSpacing(1);
        levelSlider.setSnapToTicks(true);
        levelSlider.addChangeListener(e -> updateSliderLabel());
        optionsPanel.add(levelSlider, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        sliderLabel = new JLabel("6 (Default)");
        sliderLabel.setFont(FlatUIHelper.FONT_BOLD);
        sliderLabel.setForeground(FlatUIHelper.COLOR_ACCENT);
        optionsPanel.add(sliderLabel, gbc);

        // Compress Button
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setBackground(FlatUIHelper.COLOR_BG);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        compressButton = FlatUIHelper.createModernButton(
                "Compress Files",
                new VectorIcon(VectorIcon.IconType.COMPRESS, 18, Color.WHITE),
                FlatUIHelper.COLOR_PRIMARY,
                FlatUIHelper.COLOR_PRIMARY_HOVER
        );
        compressButton.addActionListener(e -> startCompression());
        bottomRow.add(compressButton, BorderLayout.EAST);

        JPanel mainSouthPanel = new JPanel(new BorderLayout(5, 5));
        mainSouthPanel.setBackground(FlatUIHelper.COLOR_BG);
        mainSouthPanel.add(optionsPanel, BorderLayout.CENTER);
        mainSouthPanel.add(bottomRow, BorderLayout.SOUTH);

        add(mainSouthPanel, BorderLayout.SOUTH);
    }

    private void updateSliderLabel() {
        int val = levelSlider.getValue();
        if (val == 0) {
            sliderLabel.setText("0 (Store)");
        } else if (val == 1) {
            sliderLabel.setText("1 (Fastest)");
        } else if (val == 9) {
            sliderLabel.setText("9 (Best)");
        } else if (val == 6) {
            sliderLabel.setText("6 (Default)");
        } else {
            sliderLabel.setText(String.valueOf(val));
        }
    }

    public void addFile(File file) {
        if (file == null || !file.exists()) return;
        // Avoid duplicates
        for (File f : selectedFiles) {
            if (f.getAbsolutePath().equals(file.getAbsolutePath())) {
                return;
            }
        }
        selectedFiles.add(file);
        
        String name = file.getName();
        String type = file.isDirectory() ? "Folder" : "File";
        String size = file.isDirectory() ? "--" : CompressionEngine.formatSize(file.length());
        String path = file.getAbsolutePath();
        
        tableModel.addRow(new Object[]{name, type, size, path, "Delete"});
        parentFrame.log("[INFO] Added to selection: " + path);
    }

    private void clearAll() {
        selectedFiles.clear();
        tableModel.setRowCount(0);
        destPathField.setText("");
        parentFrame.log("[INFO] Selected files list cleared.");
    }

    private void chooseFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        chooser.setDialogTitle("Select Files & Folders to Compress");
        
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            for (File f : files) {
                addFile(f);
            }
            suggestDestPath();
        }
    }

    public void suggestDestPath() {
        if (selectedFiles.isEmpty() || !destPathField.getText().trim().isEmpty()) {
            return;
        }
        File firstFile = selectedFiles.get(0);
        File parent = firstFile.getParentFile();
        if (parent != null) {
            String zipName = firstFile.getName();
            if (!firstFile.isDirectory() && zipName.contains(".")) {
                zipName = zipName.substring(0, zipName.lastIndexOf('.'));
            }
            destPathField.setText(new File(parent, zipName + ".zip").getAbsolutePath());
        }
    }

    public JButton getCompressButton() {
        return compressButton;
    }

    public JTextField getDestPathField() {
        return destPathField;
    }

    public List<File> getSelectedFiles() {
        return selectedFiles;
    }

    private void chooseDestFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setDialogTitle("Specify Destination ZIP Archive");
        if (!destPathField.getText().trim().isEmpty()) {
            chooser.setSelectedFile(new File(destPathField.getText().trim()));
        }
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File dest = chooser.getSelectedFile();
            String path = dest.getAbsolutePath();
            if (!path.toLowerCase().endsWith(".zip")) {
                path += ".zip";
            }
            destPathField.setText(path);
        }
    }

    private void startCompression() {
        if (selectedFiles.isEmpty()) {
            FlatUIHelper.showMessage(this, "Please select at least one file or folder to compress.", "No Files Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String destPath = destPathField.getText().trim();
        if (destPath.isEmpty()) {
            FlatUIHelper.showMessage(this, "Please specify the destination ZIP archive file path.", "No Destination Specified", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File destFile = new File(destPath);
        int compressionLevel = levelSlider.getValue();

        // Run in background thread using SwingWorker
        setInputsEnabled(false);
        parentFrame.startTaskProgress("Compressing files...");

        SwingWorker<Void, Object> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                parentFrame.log("[INFO] Starting compression to: " + destFile.getAbsolutePath());
                parentFrame.log("[INFO] Compression level set to: " + compressionLevel);
                
                CompressionEngine.compress(selectedFiles, destFile, compressionLevel, new CompressionEngine.ProgressListener() {
                    @Override
                    public void onProgress(double percentage, String currentFile, long bytesProcessed, long totalBytes, double speedMbPerSec) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.updateTaskProgress(percentage, "Archiving: " + currentFile, speedMbPerSec);
                        });
                    }

                    @Override
                    public void onComplete(CompressionEngine.CompressionStats stats) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.log("[SUCCESS] Compression Completed Successfully!");
                            parentFrame.log("-----------------------------------------");
                            parentFrame.log(stats.toString());
                            parentFrame.log("-----------------------------------------");
                            
                            parentFrame.completeTaskProgress();
                            setInputsEnabled(true);
                            FlatUIHelper.showMessage(CompressTab.this, 
                                "Compression completed successfully!\nSaved to: " + destFile.getName() + "\nSaved Space: " + 
                                String.format(java.util.Locale.US, "%.1f%%", (1.0 - stats.ratio) * 100.0), 
                                "Compression Completed", JOptionPane.INFORMATION_MESSAGE);
                        });
                    }

                    @Override
                    public void onError(String message, Throwable t) {
                        SwingUtilities.invokeLater(() -> {
                            parentFrame.log("[ERROR] Compression failed: " + message);
                            t.printStackTrace();
                            parentFrame.completeTaskProgress();
                            setInputsEnabled(true);
                            FlatUIHelper.showMessage(CompressTab.this, "Error during compression: " + message, "Compression Error", JOptionPane.ERROR_MESSAGE);
                        });
                    }
                });
                return null;
            }
        };

        worker.execute();
    }

    private void setInputsEnabled(boolean enabled) {
        compressButton.setEnabled(enabled);
        destPathField.setEnabled(enabled);
        levelSlider.setEnabled(enabled);
        dropAreaPanel.setEnabled(enabled);
        filesTable.setEnabled(enabled);
    }

    // Custom Button rendering inside Table for Delete Row
    private class DeleteButtonRenderer extends JButton implements TableCellRenderer {
        public DeleteButtonRenderer() {
            setOpaque(true);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder());
            setIcon(new VectorIcon(VectorIcon.IconType.TRASH, 16, FlatUIHelper.COLOR_DANGER));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(FlatUIHelper.COLOR_PANEL);
            return this;
        }
    }

    private class DeleteButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
        private final JButton button;
        private int clickedRow;

        public DeleteButtonEditor() {
            button = new JButton();
            button.setOpaque(true);
            button.setContentAreaFilled(false);
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setIcon(new VectorIcon(VectorIcon.IconType.TRASH, 16, FlatUIHelper.COLOR_DANGER));
            button.addActionListener(this);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            clickedRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Delete";
        }

        @Override
        public boolean isCellEditable(EventObject anEvent) {
            return true;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            fireEditingStopped();
            if (clickedRow >= 0 && clickedRow < selectedFiles.size()) {
                File removed = selectedFiles.remove(clickedRow);
                tableModel.removeRow(clickedRow);
                parentFrame.log("[INFO] Removed from selection: " + removed.getAbsolutePath());
                suggestDestPath();
            }
        }
    }
}
