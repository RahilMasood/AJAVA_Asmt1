import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

// ─── Product Class ────────────────────────────────────────────────────────────
class Product {
    private int productId;
    private String name;
    private String category;
    private double price;

    public Product(int productId, String name, String category, double price) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public int getProductId()   { return productId; }
    public String getName()     { return name; }
    public String getCategory() { return category; }
    public double getPrice()    { return price; }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category='%s', price=%.2f}",
                productId, name, category, price);
    }
}

// ─── Comparators ─────────────────────────────────────────────────────────────
class PriceComparator implements Comparator<Product> {
    @Override
    public int compare(Product a, Product b) {
        return Double.compare(a.getPrice(), b.getPrice());
    }
}

class NameComparator implements Comparator<Product> {
    @Override
    public int compare(Product a, Product b) {
        return a.getName().compareToIgnoreCase(b.getName());
    }
}

// ─── Main Application ─────────────────────────────────────────────────────────
public class ProductCatalog extends JFrame {

    // Color Palette — deep navy industrial theme
    private static final Color BG_DARK      = new Color(10, 14, 26);
    private static final Color BG_PANEL     = new Color(18, 24, 42);
    private static final Color BG_CARD      = new Color(24, 32, 56);
    private static final Color ACCENT_CYAN  = new Color(0, 210, 220);
    private static final Color ACCENT_GOLD  = new Color(255, 190, 50);
    private static final Color TEXT_PRIMARY = new Color(220, 230, 255);
    private static final Color TEXT_MUTED   = new Color(120, 140, 180);
    private static final Color ROW_ALT      = new Color(22, 30, 52);
    private static final Color ROW_EVEN     = new Color(18, 24, 42);
    private static final Color BORDER_COLOR = new Color(40, 55, 90);
    private static final Color ELEC_TAG     = new Color(0, 180, 190);
    private static final Color SEL_ROW      = new Color(0, 80, 100);

    // Data store
    private final List<Product> allProducts = new ArrayList<>();
    private List<Product> displayedProducts = new ArrayList<>();

    // UI components
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusLabel;
    private JComboBox<String> sortCombo;
    private JComboBox<String> filterCombo;
    private JLabel totalLabel;

    public ProductCatalog() {
        super("🛍  Product Catalog — E-Commerce Suite");
        initData();
        buildUI();
        applyFiltersAndSort();
        setVisible(true);
    }

    // ── Seed Data ──────────────────────────────────────────────────────────────
    private void initData() {
        allProducts.add(new Product(101, "Samsung 4K QLED TV",       "Electronics",   89999));
        allProducts.add(new Product(102, "Apple iPhone 15 Pro",       "Electronics",  134999));
        allProducts.add(new Product(103, "Sony WH-1000XM5 Headphones","Electronics",   29999));
        allProducts.add(new Product(104, "Dell XPS 15 Laptop",        "Electronics",  149999));
        allProducts.add(new Product(105, "Bose SoundLink Speaker",     "Electronics",   18499));
        allProducts.add(new Product(106, "Canon EOS R50 Camera",      "Electronics",   74999));
        allProducts.add(new Product(107, "Nike Air Max 270",          "Footwear",      12999));
        allProducts.add(new Product(108, "Adidas Ultraboost 22",      "Footwear",      15499));
        allProducts.add(new Product(109, "The Alchemist (Book)",      "Books",           399));
        allProducts.add(new Product(110, "Atomic Habits (Book)",      "Books",           549));
        allProducts.add(new Product(111, "Levi's 511 Slim Jeans",     "Clothing",       4999));
        allProducts.add(new Product(112, "Ralph Lauren Polo Shirt",   "Clothing",       3499));
        allProducts.add(new Product(113, "Dyson V15 Vacuum",          "Electronics",   59999));
        allProducts.add(new Product(114, "iPad Air (5th Gen)",        "Electronics",   74900));
        allProducts.add(new Product(115, "Bluetooth Mechanical Keyboard","Electronics", 8999));
        allProducts.add(new Product(116, "Fossil Gen 6 Smartwatch",   "Electronics",   22999));
        allProducts.add(new Product(117, "Instant Pot Duo 7-in-1",   "Kitchen",        9499));
        allProducts.add(new Product(118, "Philips Air Fryer",         "Kitchen",        7999));
        allProducts.add(new Product(119, "IKEA Poäng Armchair",       "Furniture",     12999));
        allProducts.add(new Product(120, "Whey Protein 5lb",          "Health",         3999));
    }

    // ── UI Construction ────────────────────────────────────────────────────────
    private void buildUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setBackground(BG_DARK);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(root);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ── Header ─────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_CYAN),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)));

        // Left: title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);

        JLabel icon = new JLabel("◈");
        icon.setFont(new Font("Serif", Font.BOLD, 30));
        icon.setForeground(ACCENT_CYAN);
        icon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("PRODUCT CATALOG");
        title.setFont(new Font("Monospaced", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("E-Commerce Management System");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitle.setForeground(TEXT_MUTED);

        textStack.add(title);
        textStack.add(subtitle);
        titlePanel.add(icon);
        titlePanel.add(textStack);

        // Right: stats pills
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        statsPanel.setOpaque(false);
        statsPanel.add(makePill("TOTAL PRODUCTS", String.valueOf(allProducts.size()), ACCENT_CYAN));
        long elecCount = allProducts.stream().filter(p -> p.getCategory().equals("Electronics")).count();
        statsPanel.add(makePill("ELECTRONICS", String.valueOf(elecCount), ACCENT_GOLD));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel makePill(String label, String value, Color accent) {
        JPanel pill = new JPanel(new BorderLayout(6, 0));
        pill.setBackground(BG_CARD);
        pill.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Monospaced", Font.PLAIN, 9));
        lbl.setForeground(TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Monospaced", Font.BOLD, 16));
        val.setForeground(accent);

        pill.add(lbl, BorderLayout.NORTH);
        pill.add(val, BorderLayout.CENTER);
        return pill;
    }

    // ── Center ─────────────────────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(BG_DARK);

        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        return center;
    }

    // ── Toolbar ────────────────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14));
        bar.setBackground(BG_DARK);

        // Filter
        bar.add(makeLabel("FILTER BY CATEGORY"));
        String[] categories = {"All Categories", "Electronics", "Footwear", "Clothing", "Books", "Kitchen", "Furniture", "Health"};
        filterCombo = makeCombo(categories);
        filterCombo.addActionListener(e -> applyFiltersAndSort());
        bar.add(filterCombo);

        bar.add(makeSeparator());

        // Sort
        bar.add(makeLabel("SORT BY"));
        String[] sorts = {"Default", "Price: Low → High", "Price: High → Low", "Name: A → Z", "Name: Z → A"};
        sortCombo = makeCombo(sorts);
        sortCombo.addActionListener(e -> applyFiltersAndSort());
        bar.add(sortCombo);

        bar.add(makeSeparator());

        // Quick filter button
        JButton elecBtn = makeButton("⚡  Show Electronics Only", ACCENT_GOLD);
        elecBtn.addActionListener(e -> {
            filterCombo.setSelectedItem("Electronics");
            applyFiltersAndSort();
        });
        bar.add(elecBtn);

        JButton resetBtn = makeButton("↺  Reset", TEXT_MUTED);
        resetBtn.addActionListener(e -> {
            filterCombo.setSelectedIndex(0);
            sortCombo.setSelectedIndex(0);
            applyFiltersAndSort();
        });
        bar.add(resetBtn);

        return bar;
    }

    // ── Table ──────────────────────────────────────────────────────────────────
    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Product Name", "Category", "Price (₹)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setBackground(ROW_EVEN);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SEL_ROW);
        table.setSelectionForeground(ACCENT_CYAN);
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader th = table.getTableHeader();
        th.setBackground(BG_CARD);
        th.setForeground(ACCENT_CYAN);
        th.setFont(new Font("Monospaced", Font.BOLD, 11));
        th.setPreferredSize(new Dimension(0, 38));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_CYAN));
        th.setReorderingAllowed(false);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(400);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        // Custom renderer for alternating rows + category badge
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

                if (sel) {
                    setBackground(SEL_ROW);
                    setForeground(ACCENT_CYAN);
                } else {
                    setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                }

                // Column-specific formatting
                if (col == 0) {
                    setForeground(sel ? ACCENT_CYAN : TEXT_MUTED);
                    setFont(new Font("Monospaced", Font.BOLD, 11));
                    setHorizontalAlignment(CENTER);
                } else if (col == 1) {
                    setFont(new Font("SansSerif", Font.BOLD, 13));
                    setHorizontalAlignment(LEFT);
                } else if (col == 2) {
                    String cat = val != null ? val.toString() : "";
                    setForeground(cat.equals("Electronics") ? ELEC_TAG :
                                  (sel ? ACCENT_CYAN : TEXT_MUTED));
                    setFont(new Font("Monospaced", Font.BOLD, 11));
                    setHorizontalAlignment(CENTER);
                } else if (col == 3) {
                    setFont(new Font("Monospaced", Font.BOLD, 14));
                    setForeground(sel ? ACCENT_CYAN : ACCENT_GOLD);
                    setHorizontalAlignment(RIGHT);
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER_COLOR));
        scroll.getVerticalScrollBar().setBackground(BG_PANEL);
        return scroll;
    }

    // ── Footer ─────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_PANEL);
        footer.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statusLabel.setForeground(TEXT_MUTED);

        totalLabel = new JLabel();
        totalLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        totalLabel.setForeground(ACCENT_CYAN);

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(totalLabel, BorderLayout.EAST);
        return footer;
    }

    // ── Logic: Filter + Sort ──────────────────────────────────────────────────
    private void applyFiltersAndSort() {
        String category = (String) filterCombo.getSelectedItem();
        String sort     = (String) sortCombo.getSelectedItem();

        // Filter
        if ("All Categories".equals(category)) {
            displayedProducts = new ArrayList<>(allProducts);
        } else {
            displayedProducts = allProducts.stream()
                    .filter(p -> p.getCategory().equals(category))
                    .collect(Collectors.toList());
        }

        // Sort
        switch (sort) {
            case "Price: Low → High"  -> displayedProducts.sort(new PriceComparator());
            case "Price: High → Low"  -> displayedProducts.sort(new PriceComparator().reversed());
            case "Name: A → Z"        -> displayedProducts.sort(new NameComparator());
            case "Name: Z → A"        -> displayedProducts.sort(new NameComparator().reversed());
        }

        refreshTable(category, sort);
    }

    private void refreshTable(String category, String sort) {
        tableModel.setRowCount(0);
        for (Product p : displayedProducts) {
            tableModel.addRow(new Object[]{
                    "#" + p.getProductId(),
                    p.getName(),
                    p.getCategory(),
                    String.format("₹%,.0f", p.getPrice())
            });
        }

        // Update status & total
        String catLabel = "All Categories".equals(category) ? "all categories" : category;
        statusLabel.setText(String.format("Showing %d product(s) from %s  |  Sorted: %s",
                displayedProducts.size(), catLabel, sort));

        double total = displayedProducts.stream().mapToDouble(Product::getPrice).sum();
        totalLabel.setText(String.format("Catalog Value:  ₹%,.0f", total));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        cb.setPreferredSize(new Dimension(200, 30));

        // Style the popup list
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object val,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, val, index, sel, focus);
                setBackground(sel ? SEL_ROW : BG_CARD);
                setForeground(sel ? ACCENT_CYAN : TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return this;
            }
        });
        return cb;
    }

    private JButton makeButton(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setBackground(BG_CARD);
        btn.setForeground(accent);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(accent);
                btn.setForeground(BG_DARK);
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(BG_CARD);
                btn.setForeground(accent);
            }
        });
        return btn;
    }

    private JSeparator makeSeparator() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 30));
        sep.setForeground(BORDER_COLOR);
        return sep;
    }

    // ── Entry Point ────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("ComboBox.background",    new Color(24, 32, 56));
            UIManager.put("ComboBox.foreground",    new Color(220, 230, 255));
            UIManager.put("ComboBox.selectionBackground", new Color(0, 80, 100));
            UIManager.put("ComboBox.selectionForeground", new Color(0, 210, 220));
            UIManager.put("ScrollBar.background",   new Color(18, 24, 42));
            UIManager.put("ScrollBar.thumb",        new Color(40, 55, 90));
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(ProductCatalog::new);
    }
}