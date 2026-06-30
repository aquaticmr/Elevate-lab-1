package com.compressortool.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;

public class FlatUIHelper {

    // Theme Color Palette
    public static final Color COLOR_BG = new Color(30, 30, 36);        // #1e1e24
    public static final Color COLOR_PANEL = new Color(42, 42, 53);     // #2a2a35
    public static final Color COLOR_PRIMARY = new Color(99, 102, 241);  // #6366f1
    public static final Color COLOR_PRIMARY_HOVER = new Color(129, 140, 248); // #818cf8
    public static final Color COLOR_ACCENT = new Color(6, 182, 212);    // #06b6d4
    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);  // #10b981
    public static final Color COLOR_DANGER = new Color(239, 68, 68);    // #ef4444
    public static final Color COLOR_TEXT = new Color(243, 244, 246);    // #f3f4f6
    public static final Color COLOR_TEXT_MUTED = new Color(156, 163, 175); // #9ca3af
    public static final Color COLOR_CONSOLE_BG = new Color(17, 24, 39);  // #111827
    public static final Color COLOR_BORDER = new Color(55, 65, 81);     // #374151

    // Fonts
    public static final Font FONT_HEADER_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER_SUBTITLE = new Font("Segoe UI", Font.ITALIC, 11);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    /**
     * Creates a premium styled modern button with rounded corners and hover effects.
     */
    public static JButton createModernButton(String text, Icon icon, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                boolean pressed = getModel().isPressed();
                boolean rollover = getModel().isRollover();
                
                Color bg = baseColor;
                if (pressed) {
                    bg = baseColor.darker();
                } else if (rollover) {
                    bg = hoverColor;
                }
                
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setIcon(icon);
        button.setFont(FONT_BOLD);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add subtle scale animation / repaint triggers on hover
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });
        
        return button;
    }

    /**
     * Custom Dashed/Dotted Border with rounded corners.
     */
    public static class DashedRoundBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int cornerRadius;
        private final float[] dashPattern;

        public DashedRoundBorder(Color color, int thickness, int cornerRadius, float[] dashPattern) {
            this.color = color;
            this.thickness = thickness;
            this.cornerRadius = cornerRadius;
            this.dashPattern = dashPattern;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            float strokePad = (float) thickness / 2;
            Stroke stroke = new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f, dashPattern, 0.0f);
            g2.setStroke(stroke);
            g2.setColor(color);
            
            RoundRectangle2D rect = new RoundRectangle2D.Float(
                    x + strokePad,
                    y + strokePad,
                    width - thickness,
                    height - thickness,
                    cornerRadius,
                    cornerRadius
            );
            g2.draw(rect);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + 5, thickness + 5, thickness + 5, thickness + 5);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.top = insets.right = insets.bottom = thickness + 5;
            return insets;
        }
    }

    // Vector Icon Implementations using Graphics2D (high-DPI friendly)
    
    public static class VectorIcon implements Icon {
        public enum IconType {
            FOLDER, FILE, ZIP, TRASH, CHECK, CLOSE, PLUS, COMPRESS, EXTRACT, LOG
        }

        private final IconType type;
        private final int size;
        private final Color primaryColor;

        public VectorIcon(IconType type, int size) {
            this(type, size, null);
        }

        public VectorIcon(IconType type, int size, Color primaryColor) {
            this.type = type;
            this.size = size;
            this.primaryColor = primaryColor;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);

            Color baseColor = (primaryColor != null) ? primaryColor : c.getForeground();
            
            switch (type) {
                case FOLDER:
                    drawFolder(g2, baseColor);
                    break;
                case FILE:
                    drawFile(g2, baseColor);
                    break;
                case ZIP:
                    drawZip(g2, baseColor);
                    break;
                case TRASH:
                    drawTrash(g2, baseColor);
                    break;
                case CHECK:
                    drawCheck(g2, baseColor);
                    break;
                case CLOSE:
                    drawClose(g2, baseColor);
                    break;
                case PLUS:
                    drawPlus(g2, baseColor);
                    break;
                case COMPRESS:
                    drawCompress(g2, baseColor);
                    break;
                case EXTRACT:
                    drawExtract(g2, baseColor);
                    break;
                case LOG:
                    drawLog(g2, baseColor);
                    break;
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        private void drawFolder(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : new Color(245, 158, 11)); // Amber default
            // Draw a stylish folder
            Path2D path = new Path2D.Double();
            path.moveTo(size * 0.1, size * 0.8);
            path.lineTo(size * 0.9, size * 0.8);
            path.lineTo(size * 0.9, size * 0.35);
            path.lineTo(size * 0.5, size * 0.35);
            path.lineTo(size * 0.4, size * 0.23);
            path.lineTo(size * 0.1, size * 0.23);
            path.closePath();
            g2.fill(path);
            
            // Highlight folder lip
            g2.setColor(g2.getColor().brighter());
            Path2D lip = new Path2D.Double();
            lip.moveTo(size * 0.1, size * 0.8);
            lip.lineTo(size * 0.9, size * 0.8);
            lip.lineTo(size * 0.9, size * 0.42);
            lip.lineTo(size * 0.1, size * 0.42);
            lip.closePath();
            g2.fill(lip);
        }

        private void drawFile(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_TEXT_MUTED);
            // Draw document with folded corner
            Path2D path = new Path2D.Double();
            path.moveTo(size * 0.2, size * 0.15);
            path.lineTo(size * 0.65, size * 0.15);
            path.lineTo(size * 0.8, size * 0.3);
            path.lineTo(size * 0.8, size * 0.85);
            path.lineTo(size * 0.2, size * 0.85);
            path.closePath();
            
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
            
            // Draw folded corner inner line
            g2.draw(new Line2D.Double(size * 0.65, size * 0.15, size * 0.65, size * 0.3));
            g2.draw(new Line2D.Double(size * 0.65, size * 0.3, size * 0.8, size * 0.3));

            // File content lines
            g2.draw(new Line2D.Double(size * 0.35, size * 0.45, size * 0.65, size * 0.45));
            g2.draw(new Line2D.Double(size * 0.35, size * 0.6, size * 0.65, size * 0.6));
            g2.draw(new Line2D.Double(size * 0.35, size * 0.72, size * 0.5, size * 0.72));
        }

        private void drawZip(Graphics2D g2, Color color) {
            // Draw folder, but with a zip pattern down the middle
            drawFolder(g2, color != null ? color : COLOR_ACCENT);
            
            // Draw zipper teeth in center
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke((float)size * 0.06f));
            g2.draw(new Line2D.Double(size * 0.5, size * 0.42, size * 0.5, size * 0.75));
            
            g2.setColor(Color.WHITE);
            // Draw teeth alternating
            for (double y = size * 0.46; y <= size * 0.7; y += size * 0.08) {
                g2.fillRect((int)(size * 0.46), (int)y, (int)(size * 0.08), (int)(size * 0.04));
                g2.fillRect((int)(size * 0.52), (int)(y + size * 0.04), (int)(size * 0.08), (int)(size * 0.04));
            }
        }

        private void drawTrash(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_DANGER);
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            // Lid
            g2.draw(new Line2D.Double(size * 0.15, size * 0.25, size * 0.85, size * 0.25));
            g2.draw(new Line2D.Double(size * 0.35, size * 0.25, size * 0.35, size * 0.15));
            g2.draw(new Line2D.Double(size * 0.35, size * 0.15, size * 0.65, size * 0.15));
            g2.draw(new Line2D.Double(size * 0.65, size * 0.25, size * 0.65, size * 0.15));
            
            // Body
            Path2D body = new Path2D.Double();
            body.moveTo(size * 0.25, size * 0.25);
            body.lineTo(size * 0.3, size * 0.85);
            body.lineTo(size * 0.7, size * 0.85);
            body.lineTo(size * 0.75, size * 0.25);
            g2.draw(body);
            
            // Inside lines
            g2.draw(new Line2D.Double(size * 0.42, size * 0.38, size * 0.42, size * 0.72));
            g2.draw(new Line2D.Double(size * 0.58, size * 0.38, size * 0.58, size * 0.72));
        }

        private void drawCheck(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_SUCCESS);
            
            // Draw circle
            g2.fill(new Ellipse2D.Double(size * 0.05, size * 0.05, size * 0.9, size * 0.9));
            
            // Draw white checkmark inside
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke((float)size * 0.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D check = new Path2D.Double();
            check.moveTo(size * 0.28, size * 0.5);
            check.lineTo(size * 0.45, size * 0.68);
            check.lineTo(size * 0.72, size * 0.35);
            g2.draw(check);
        }

        private void drawClose(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_TEXT_MUTED);
            g2.setStroke(new BasicStroke((float)size * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(size * 0.25, size * 0.25, size * 0.75, size * 0.75));
            g2.draw(new Line2D.Double(size * 0.75, size * 0.25, size * 0.25, size * 0.75));
        }

        private void drawPlus(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_TEXT);
            g2.setStroke(new BasicStroke((float)size * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Double(size * 0.2, size * 0.5, size * 0.8, size * 0.5));
            g2.draw(new Line2D.Double(size * 0.5, size * 0.2, size * 0.5, size * 0.8));
        }

        private void drawCompress(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_PRIMARY);
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            // Draw two boxes pointing inwards or files being zipped
            // Draw box outlines
            g2.draw(new Rectangle2D.Double(size * 0.1, size * 0.1, size * 0.35, size * 0.35));
            g2.draw(new Rectangle2D.Double(size * 0.55, size * 0.1, size * 0.35, size * 0.35));
            
            // Draw central Zip box
            g2.setColor(COLOR_ACCENT);
            g2.fill(new RoundRectangle2D.Double(size * 0.25, size * 0.55, size * 0.5, size * 0.35, 6, 6));
            
            // Draw arrows pointing to Zip box
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke((float)size * 0.06f));
            g2.draw(new Line2D.Double(size * 0.25, size * 0.48, size * 0.35, size * 0.55));
            g2.draw(new Line2D.Double(size * 0.75, size * 0.48, size * 0.65, size * 0.55));
        }

        private void drawExtract(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_PRIMARY);
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            // Draw Zip box at top
            g2.setColor(COLOR_ACCENT);
            g2.fill(new RoundRectangle2D.Double(size * 0.25, size * 0.1, size * 0.5, size * 0.35, 6, 6));
            
            // Draw target folders/files below
            g2.setColor(color != null ? color : COLOR_PRIMARY);
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Rectangle2D.Double(size * 0.1, size * 0.55, size * 0.35, size * 0.35));
            g2.draw(new Rectangle2D.Double(size * 0.55, size * 0.55, size * 0.35, size * 0.35));
            
            // Draw arrows pointing outwards
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke((float)size * 0.06f));
            g2.draw(new Line2D.Double(size * 0.35, size * 0.48, size * 0.25, size * 0.55));
            g2.draw(new Line2D.Double(size * 0.65, size * 0.48, size * 0.75, size * 0.55));
        }

        private void drawLog(Graphics2D g2, Color color) {
            g2.setColor(color != null ? color : COLOR_TEXT_MUTED);
            g2.setStroke(new BasicStroke((float)size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            g2.draw(new Rectangle2D.Double(size * 0.1, size * 0.1, size * 0.8, size * 0.8));
            g2.draw(new Line2D.Double(size * 0.25, size * 0.3, size * 0.75, size * 0.3));
            g2.draw(new Line2D.Double(size * 0.25, size * 0.5, size * 0.75, size * 0.5));
            g2.draw(new Line2D.Double(size * 0.25, size * 0.7, size * 0.55, size * 0.7));
        }
    }

    public static void showMessage(Component parent, String message, String title, int messageType) {
        if ("true".equals(System.getProperty("demo.mode"))) {
            System.out.println("[DEMO-MODE DIALOG] Title: " + title + " | Message: " + message);
            Window window = SwingUtilities.getWindowAncestor(parent);
            if (window instanceof MainFrame) {
                ((MainFrame) window).log("[DEMO-MODE DIALOG] " + title + ": " + message);
            } else if (parent instanceof MainFrame) {
                ((MainFrame) parent).log("[DEMO-MODE DIALOG] " + title + ": " + message);
            }
        } else {
            JOptionPane.showMessageDialog(parent, message, title, messageType);
        }
    }
}
