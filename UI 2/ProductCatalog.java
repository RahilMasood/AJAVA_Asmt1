import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

// ── Product Class ─────────────────────────────────────────────────────────────
class Product {
    private int productId;
    private String name;
    private String category;
    private double price;

    public Product(int productId, String name, String category, double price) {
        this.productId = productId;
        this.name      = name;
        this.category  = category;
        this.price     = price;
    }

    public int    getProductId() { return productId; }
    public String getName()      { return name;      }
    public String getCategory()  { return category;  }
    public double getPrice()     { return price;     }
}

// ── Comparators ───────────────────────────────────────────────────────────────
class PriceComparator implements Comparator<Product> {
    public int compare(Product a, Product b) {
        return Double.compare(a.getPrice(), b.getPrice());
    }
}

class NameComparator implements Comparator<Product> {
    public int compare(Product a, Product b) {
        return a.getName().compareToIgnoreCase(b.getName());
    }
}

// ── Main Application ──────────────────────────────────────────────────────────
public class ProductCatalog extends JFrame {

    // Clean pastel color palette
    private static final Color WHITE      = new Color(255, 255, 255);
    private static final Color BG         = new Color(245, 246, 250);
    private static final Color CARD       = new Color(255, 255, 255);
    private static final Color ACCENT     = new Color(99,  102, 241);
    private static final Color ACCENT_LT  = new Color(238, 242, 255);
    private static final Color TEXT_DARK  = new Color(30,  30,  50);
    private static final Color TEXT_GRAY  = new Color(130, 130, 155);
    private static final Color BORDER     = new Color(225, 225, 235);
    private static final Color ROW_ALT    = new Color(250, 250, 255);
    private static final Color SEL        = new Color(238, 242, 255);
    private static final Color GREEN      = new Color(34,  120, 80);

    private final List<Product> products = new ArrayList<>();
    private DefaultTableModel   tableModel;
    private JTable              table;
    private JComboBox<String>   filterBox;
    private JComboBox<String>   sortBox;
    private JLabel              countLabel;

    public ProductCatalog() {
        super("Product Catalog");
        seedData();
        buildUI();
        refresh();
        setVisible(true);
    }

    // ── Data ──────────────────────────────────────────────────────────────────
    private void seedData() {
        products.add(new Product(101, "Samsung 4K TV",           "Electronics",  89999));
        products.add(new Product(102, "Apple iPhone 15 Pro",     "Electronics", 134999));
        products.add(new Product(103, "Sony Headphones WH-1000", "Electronics",  29999));
        products.add(new Product(104, "Dell XPS 15 Laptop",      "Electronics", 149999));
        products.add(new Product(105, "Bose SoundLink Speaker",  "Electronics",  18499));
        products.add(new Product(106, "Canon EOS R50 Camera",    "Electronics",  74999));
        products.add(new Product(107, "Dyson V15 Vacuum",        "Electronics",  59999));
        products.add(new Product(108, "iPad Air 5th Gen",        "Electronics",  74900));
        products.add(new Product(109, "Nike Air Max 270",        "Footwear",     12999));
        products.add(new Product(110, "Adidas Ultraboost 22",    "Footwear",     15499));
        products.add(new Product(111, "The Alchemist",           "Books",          399));
        products.add(new Product(112, "Atomic Habits",           "Books",          549));
        products.add(new Product(113, "Levi's 511 Slim Jeans",   "Clothing",      4999));
        products.add(new Product(114, "Ralph Lauren Polo",       "Clothing",      3499));
        products.add(new Product(115, "Instant Pot Duo 7-in-1",  "Kitchen",       9499));
        products.add(new Product(116, "Philips Air Fryer",       "Kitchen",       7999));
    }

    // ── Build UI ──────────────────────────────────────────────────────────────
    private void buildUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 580);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildTable(),  BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        // Title block
        JLabel title = new JLabel("Product Catalog");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("E-Commerce Management System");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_GRAY);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        controls.add(label("Filter:"));
        filterBox = combo(new String[]{"All", "Electronics", "Footwear", "Clothing", "Books", "Kitchen"});
        filterBox.addActionListener(e -> refresh());
        controls.add(filterBox);

        controls.add(Box.createHorizontalStrut(4));
        controls.add(label("Sort:"));
        sortBox = combo(new String[]{"Default", "Price Low to High", "Price High to Low", "Name A to Z", "Name Z to A"});
        sortBox.addActionListener(e -> refresh());
        controls.add(sortBox);

        controls.add(Box.createHorizontalStrut(8));
        JButton elecBtn = accentButton("Electronics Only");
        elecBtn.addActionListener(e -> {
            filterBox.setSelectedItem("Electronics");
            refresh();
        });
        controls.add(elecBtn);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(controls,   BorderLayout.EAST);
        return header;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Product Name", "Category", "Price (Rs.)"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(CARD);
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(SEL);
        table.setSelectionForeground(ACCENT);
        table.setFocusable(false);
        table.setFillsViewportHeight(true);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(380);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        // Header styling
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("SansSerif", Font.BOLD, 12));
        th.setBackground(new Color(250, 250, 255));
        th.setForeground(TEXT_GRAY);
        th.setPreferredSize(new Dimension(0, 38));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        th.setReorderingAllowed(false);

        // Cell renderer
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

                if (sel) {
                    setBackground(SEL);
                    setForeground(ACCENT);
                } else {
                    setBackground(row % 2 == 0 ? CARD : ROW_ALT);
                    setForeground(TEXT_DARK);
                }

                // Per-column formatting
                if (col == 0) {
                    setForeground(sel ? ACCENT : TEXT_GRAY);
                    setFont(new Font("Monospaced", Font.PLAIN, 12));
                    setHorizontalAlignment(CENTER);
                } else if (col == 1) {
                    setFont(new Font("SansSerif", Font.PLAIN, 13));
                    setHorizontalAlignment(LEFT);
                } else if (col == 2) {
                    setFont(new Font("SansSerif", Font.PLAIN, 12));
                    setForeground(sel ? ACCENT : TEXT_GRAY);
                    setHorizontalAlignment(CENTER);
                } else if (col == 3) {
                    setFont(new Font("SansSerif", Font.BOLD, 13));
                    setForeground(sel ? ACCENT : GREEN);
                    setHorizontalAlignment(RIGHT);
                }
                return this;
            }
        };

        for (int i = 0; i < 4; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        scroll.getViewport().setBackground(CARD);
        return scroll;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        countLabel = new JLabel();
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        countLabel.setForeground(TEXT_GRAY);

        footer.add(countLabel, BorderLayout.WEST);
        return footer;
    }

    // ── Refresh (filter + sort) ────────────────────────────────────────────────
    private void refresh() {
        String category = (String) filterBox.getSelectedItem();
        String sort     = (String) sortBox.getSelectedItem();

        // Filter
        List<Product> list = "All".equals(category)
            ? new ArrayList<>(products)
            : products.stream()
                .filter(p -> p.getCategory().equals(category))
                .collect(Collectors.toList());

        // Sort
        switch (sort) {
            case "Price Low to High"  -> list.sort(new PriceComparator());
            case "Price High to Low"  -> list.sort(new PriceComparator().reversed());
            case "Name A to Z"        -> list.sort(new NameComparator());
            case "Name Z to A"        -> list.sort(new NameComparator().reversed());
        }

        // Populate table
        tableModel.setRowCount(0);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                p.getProductId(),
                p.getName(),
                p.getCategory(),
                String.format("Rs. %,.0f", p.getPrice())
            });
        }

        // Update status
        String catText = "All".equals(category) ? "all categories" : category;
        countLabel.setText(list.size() + " product(s) — " + catText + " — sorted by " + sort);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(TEXT_GRAY);
        return l;
    }

    private JComboBox<String> combo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBackground(WHITE);
        cb.setForeground(TEXT_DARK);
        cb.setPreferredSize(new Dimension(170, 32));
        cb.setFocusable(false);
        return cb;
    }

    private JButton accentButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(ACCENT_LT);
        btn.setForeground(ACCENT);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(199, 210, 254)),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(224, 231, 255)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(ACCENT_LT); }
        });
        return btn;
    }

    // ── Entry Point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(ProductCatalog::new);
    }
}