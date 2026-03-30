package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class CompuWorkApp extends JFrame {

    private Administrador admin;
    private JPanel mainPanel;
    private CardLayout cardLayout;

    // Colors
    static final Color BG_DARK = new Color(15, 23, 42);
    static final Color BG_CARD = new Color(30, 41, 59);
    static final Color BG_SIDEBAR = new Color(20, 30, 48);
    static final Color ACCENT = new Color(56, 189, 248);
    static final Color ACCENT2 = new Color(99, 102, 241);
    static final Color SUCCESS = new Color(34, 197, 94);
    static final Color DANGER = new Color(239, 68, 68);
    static final Color WARNING = new Color(251, 191, 36);
    static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    static final Color BORDER_COLOR = new Color(51, 65, 85);

    public CompuWorkApp() {
        admin = new Administrador();
        cargarDatosDemostracion();
        initUI();
    }

    private void cargarDatosDemostracion() {
        // Departamentos
        Departamento ti = new Departamento("Tecnología");
        Departamento rrhh = new Departamento("Recursos Humanos");
        Departamento ventas = new Departamento("Ventas");
        admin.gestionarDepartamentos(ti);
        admin.gestionarDepartamentos(rrhh);
        admin.gestionarDepartamentos(ventas);

        // Empleados
        EmpleadoPermanente e1 = new EmpleadoPermanente("Ana García", "Desarrolladora Senior", 4500000, "Indefinido");
        e1.setDesempeno("Excelente");
        EmpleadoPermanente e2 = new EmpleadoPermanente("Carlos López", "Gerente de RRHH", 5200000, "Indefinido");
        e2.setDesempeno("Muy Bueno");
        EmpleadoTemporal e3 = new EmpleadoTemporal("Luis Martínez", "Analista", 3000000,
                new Date(), new Date(System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000));
        e3.setDesempeno("Bueno");
        EmpleadoPermanente e4 = new EmpleadoPermanente("María Torres", "Diseñadora UI", 3800000, "Indefinido");
        e4.setDesempeno("Excelente");
        EmpleadoTemporal e5 = new EmpleadoTemporal("Pedro Ramírez", "Vendedor", 2800000,
                new Date(), new Date(System.currentTimeMillis() + 60L * 24 * 60 * 60 * 1000));
        e5.setDesempeno("Regular");

        admin.agregarEmpleado(e1);
        admin.agregarEmpleado(e2);
        admin.agregarEmpleado(e3);
        admin.agregarEmpleado(e4);
        admin.agregarEmpleado(e5);

        admin.asignarEmpleadoADepartamento(e1, ti);
        admin.asignarEmpleadoADepartamento(e4, ti);
        admin.asignarEmpleadoADepartamento(e2, rrhh);
        admin.asignarEmpleadoADepartamento(e3, rrhh);
        admin.asignarEmpleadoADepartamento(e5, ventas);
    }

    private void initUI() {
        setTitle("CompuWork - Sistema de Gestión de Recursos Humanos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = crearSidebar();
        add(sidebar, BorderLayout.WEST);

        // Main content
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG_DARK);

        mainPanel.add(new DashboardPanel(admin, this), "dashboard");
        mainPanel.add(new EmpleadosPanel(admin, this), "empleados");
        mainPanel.add(new DepartamentosPanel(admin, this), "departamentos");
        mainPanel.add(new ReportesPanel(admin, this), "reportes");

        add(mainPanel, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "dashboard");

        setVisible(true);
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        // Logo area
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        logoPanel.setBackground(BG_SIDEBAR);
        logoPanel.setMaximumSize(new Dimension(220, 80));

        JLabel logoIcon = new JLabel("⚙");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        logoIcon.setForeground(ACCENT);

        JPanel logoText = new JPanel();
        logoText.setLayout(new BoxLayout(logoText, BoxLayout.Y_AXIS));
        logoText.setBackground(BG_SIDEBAR);
        JLabel title1 = new JLabel("CompuWork");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title1.setForeground(TEXT_PRIMARY);
        JLabel title2 = new JLabel("RRHH Sistema");
        title2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        title2.setForeground(TEXT_SECONDARY);
        logoText.add(title1);
        logoText.add(title2);

        logoPanel.add(logoIcon);
        logoPanel.add(logoText);
        sidebar.add(logoPanel);

        // Divider
        sidebar.add(crearDivider());
        sidebar.add(Box.createVerticalStrut(8));

        // Nav items
        JLabel navLabel = new JLabel("  NAVEGACIÓN");
        navLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navLabel.setForeground(TEXT_SECONDARY);
        navLabel.setMaximumSize(new Dimension(220, 30));
        sidebar.add(navLabel);
        sidebar.add(Box.createVerticalStrut(4));

        String[][] navItems = {
            {"🏠", "Dashboard", "dashboard"},
            {"👤", "Empleados", "empleados"},
            {"🏢", "Departamentos", "departamentos"},
            {"📊", "Reportes", "reportes"}
        };

        ButtonGroup navGroup = new ButtonGroup();
        JToggleButton[] navBtns = new JToggleButton[navItems.length];

        for (int i = 0; i < navItems.length; i++) {
            final String[] item = navItems[i];
            JToggleButton btn = crearNavButton(item[0], item[1]);
            navGroup.add(btn);
            navBtns[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(2));
            btn.addActionListener(e -> {
                cardLayout.show(mainPanel, item[2]);
                refrescarPanel(item[2]);
            });
        }
        navBtns[0].setSelected(true);

        sidebar.add(Box.createVerticalGlue());

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        footerPanel.setBackground(BG_SIDEBAR);
        footerPanel.setMaximumSize(new Dimension(220, 50));
        JLabel version = new JLabel("v1.0.0 © 2026 CompuWork");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(TEXT_SECONDARY);
        footerPanel.add(version);
        sidebar.add(footerPanel);

        return sidebar;
    }

    private void refrescarPanel(String panelName) {
        Component[] comps = mainPanel.getComponents();
        for (Component c : comps) {
            if (c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
    }

    private JToggleButton crearNavButton(String icon, String label) {
        JToggleButton btn = new JToggleButton(icon + "  " + label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(new Color(56, 189, 248, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(0, 6, 3, getHeight() - 12, 3, 3);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(new Color(0, 0, 0, 0));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setMaximumSize(new Dimension(220, 44));
        btn.setPreferredSize(new Dimension(220, 44));

        btn.addChangeListener(e -> {
            if (btn.isSelected()) {
                btn.setForeground(ACCENT);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                btn.setForeground(TEXT_SECONDARY);
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.isSelected()) btn.setForeground(TEXT_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.isSelected()) btn.setForeground(TEXT_SECONDARY);
            }
        });

        return btn;
    }

    private JSeparator crearDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setBackground(BORDER_COLOR);
        sep.setMaximumSize(new Dimension(220, 1));
        return sep;
    }

    // Static helpers for child panels
    static JPanel crearCard(String titulo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        if (titulo != null && !titulo.isEmpty()) {
            JLabel lbl = new JLabel(titulo);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(TEXT_PRIMARY);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    static JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    static JTable crearTabla(String[] columnas, DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla.setBackground(BG_CARD);
        tabla.setForeground(TEXT_PRIMARY);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(new Color(56, 189, 248, 40));
        tabla.setSelectionForeground(TEXT_PRIMARY);
        tabla.getTableHeader().setBackground(BG_DARK);
        tabla.getTableHeader().setForeground(TEXT_SECONDARY);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabla.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        tabla.setGridColor(BORDER_COLOR);
        return tabla;
    }

    static JTextField crearCampo(String placeholder) {
        JTextField tf = new JTextField();
        tf.setBackground(BG_DARK);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    static JComboBox<String> crearCombo(String[] opciones) {
        JComboBox<String> cb = new JComboBox<>(opciones);
        cb.setBackground(BG_DARK);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ((JComponent) cb.getRenderer()).setOpaque(true);
        return cb;
    }

    static JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(CompuWorkApp::new);
    }
}
