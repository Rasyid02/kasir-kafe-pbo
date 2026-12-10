package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class TemaUI {
    // Palet Warm Espresso & Paper
    public static final Color BG_MAIN = new Color(246, 243, 238);
    public static final Color BG_CARD = new Color(255, 255, 255);
    public static final Color BG_SUBTLE = new Color(239, 234, 226);
    public static final Color BORDER_LIGHT = new Color(226, 219, 209);
    public static final Color BORDER_INPUT = new Color(209, 200, 188);

    public static final Color TEXT_PRIMARY = new Color(28, 25, 23);
    public static final Color TEXT_SECONDARY = new Color(115, 107, 98);

    // Aksen Utama: Terracotta / Caramel
    public static final Color PRIMARY = new Color(184, 93, 59);
    public static final Color PRIMARY_HOVER = new Color(156, 74, 44);

    // Aksen Sukses: Deep Sage / Matcha
    public static final Color SUCCESS = new Color(47, 111, 85);
    public static final Color SUCCESS_HOVER = new Color(36, 87, 66);

    // Aksen Bahaya: Brick Rust
    public static final Color DANGER = new Color(185, 56, 44);
    public static final Color DANGER_HOVER = new Color(153, 43, 33);
    public static final Color DANGER_SOFT = new Color(253, 242, 240);
    public static final Color DANGER_SOFT_HOVER = new Color(249, 227, 223);

    public static final Color NEUTRAL_BTN = new Color(239, 234, 226);
    public static final Color NEUTRAL_HOVER = new Color(226, 219, 209);

    public static final Color SELECTION_BG = new Color(250, 241, 235);
    public static final Color ACCENT_AMBER = new Color(180, 122, 42);
    public static final Color AMBER_SOFT = new Color(252, 244, 231);
    public static final Color AMBER_SOFT_HOVER = new Color(246, 232, 208);

    // Palet Sidebar Espresso
    public static final Color SIDEBAR_BG = new Color(28, 25, 23);
    public static final Color SIDEBAR_SURFACE = new Color(39, 35, 32);
    public static final Color SIDEBAR_HOVER = new Color(49, 44, 40);
    public static final Color SIDEBAR_BORDER = new Color(56, 50, 45);
    public static final Color SIDEBAR_TEXT = new Color(245, 240, 235);
    public static final Color SIDEBAR_MUTED = new Color(158, 149, 139);

    public static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private static final String FONT_FAMILY = deteksiFont();

    public static String formatRupiah(double nominal) {
        return "Rp " + String.format(LOCALE_ID, "%,.0f", nominal);
    }

    private static String deteksiFont() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI";
        } else if (os.contains("mac")) {
            return "Helvetica Neue";
        }
        return "SansSerif";
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static void terapkanTemaGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("Panel.background", BG_CARD);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
    }

    public static JLabel buatJudulHalaman(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(font(Font.BOLD, 22));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel buatSubjudul(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(font(Font.PLAIN, 13));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static JLabel buatLabelSection(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(font(Font.BOLD, 14));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(font(Font.BOLD, 12));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static JTextField buatTextField(int columns) {
        JTextField tf = new JTextField(columns);
        styleInput(tf);
        return tf;
    }

    public static JTextField buatTextField(String text, int columns) {
        JTextField tf = new JTextField(text, columns);
        styleInput(tf);
        return tf;
    }

    public static JPasswordField buatPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        styleInput(pf);
        return pf;
    }

    private static void styleInput(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CARD);
        field.setCaretColor(PRIMARY);

        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1),
                new EmptyBorder(8, 11, 8, 11));
        Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                new EmptyBorder(8, 11, 8, 11));

        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.isEnabled()) {
                    field.setBorder(focusBorder);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(font(Font.PLAIN, 13));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(BG_CARD);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 36));
    }

    public static void styleCheckBox(JCheckBox chk) {
        chk.setFont(font(Font.PLAIN, 13));
        chk.setForeground(TEXT_PRIMARY);
        chk.setOpaque(false);
        chk.setFocusPainted(false);
        chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static ModernButton buatTombolPrimary(String teks) {
        return new ModernButton(teks, PRIMARY, PRIMARY_HOVER, Color.WHITE, null);
    }

    public static ModernButton buatTombolSuccess(String teks) {
        return new ModernButton(teks, SUCCESS, SUCCESS_HOVER, Color.WHITE, null);
    }

    public static ModernButton buatTombolDanger(String teks) {
        return new ModernButton(teks, DANGER, DANGER_HOVER, Color.WHITE, null);
    }

    public static ModernButton buatTombolDangerSoft(String teks) {
        return new ModernButton(teks, DANGER_SOFT, DANGER_SOFT_HOVER, DANGER, new Color(242, 206, 200));
    }

    public static ModernButton buatTombolAksenSoft(String teks) {
        return new ModernButton(teks, AMBER_SOFT, AMBER_SOFT_HOVER, new Color(148, 92, 24), new Color(235, 210, 174));
    }

    public static ModernButton buatTombolNetral(String teks) {
        return new ModernButton(teks, NEUTRAL_BTN, NEUTRAL_HOVER, TEXT_PRIMARY, BORDER_LIGHT);
    }

    public static void styleTable(JTable table) {
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.setRowHeight(38);
        table.setGridColor(BORDER_LIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    setBackground(SELECTION_BG);
                    setForeground(PRIMARY_HOVER);
                } else {
                    setBackground(BG_CARD);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setFont(font(Font.BOLD, 11));
                setBackground(BG_SUBTLE);
                setForeground(TEXT_SECONDARY);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                        new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
    }

    public static JScrollPane buatScrollPane(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(BG_CARD);
        return scroll;
    }

    public static void styleSplitPane(JSplitPane splitPane) {
        splitPane.setBorder(null);
        splitPane.setDividerSize(12);
        splitPane.setBackground(BG_MAIN);
        splitPane.setContinuousLayout(true);
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(BG_MAIN);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color borderColor;
        private Color accentBarColor;

        public RoundedPanel(int radius) {
            this(radius, BG_CARD, BORDER_LIGHT);
        }

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setAccentBarColor(Color accentBarColor) {
            this.accentBarColor = accentBarColor;
            repaint();
        }

        public void setCardColors(Color bgColor, Color borderColor) {
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float w = getWidth() - 1f;
            float h = getHeight() - 1f;
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w, h, radius, radius);

            g2.setColor(bgColor);
            g2.fill(shape);

            if (borderColor != null) {
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(borderColor);
                g2.draw(shape);
            }

            if (accentBarColor != null) {
                g2.setColor(accentBarColor);
                g2.fill(new RoundRectangle2D.Float(16f, 14f, 24f, 3f, 3f, 3f));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class ModernButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final Color borderColor;
        private boolean hovered;

        public ModernButton(String text, Color normalBg, Color hoverBg, Color textColor, Color borderColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;

            setFont(font(Font.BOLD, 13));
            setForeground(textColor);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float w = getWidth() - 1f;
            float h = getHeight() - 1f;
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, w, h, 8f, 8f);

            Color fill = !isEnabled() ? NEUTRAL_BTN : (hovered ? hoverBg : normalBg);
            g2.setColor(fill);
            g2.fill(shape);

            if (borderColor != null) {
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(borderColor);
                g2.draw(shape);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}