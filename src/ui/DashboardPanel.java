package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

public class DashboardPanel extends JPanel implements Refreshable {
    private Administrador admin;
    private CompuWorkApp app;
    private JPanel statsPanel;
    private JPanel actividadPanel;

    public DashboardPanel(Administrador admin, CompuWorkApp app) {
        this.admin = admin;
        this.app = app;
        setBackground(CompuWorkApp.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        removeAll();

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CompuWorkApp.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(28, 28, 16, 28));

        JLabel titulo = new JLabel("Dashboard");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JLabel subtitulo = new JLabel("Resumen general del sistema CompuWork");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(CompuWorkApp.TEXT_SECONDARY);

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setBackground(CompuWorkApp.BG_DARK);
        headerText.add(titulo);
        headerText.add(subtitulo);
        header.add(headerText, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CompuWorkApp.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));

        // Stats cards
        statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setBackground(CompuWorkApp.BG_DARK);
        actualizarStats();
        content.add(statsPanel, BorderLayout.NORTH);

        // Lower panels
        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setBackground(CompuWorkApp.BG_DARK);
        lower.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        // Departamentos panel
        lower.add(crearPanelDepartamentos());
        lower.add(crearPanelDesempeno());
        content.add(lower, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void actualizarStats() {
        statsPanel.removeAll();
        int totalEmpleados = admin.getTodosEmpleados().size();
        int totalDepts = admin.getDepartamentos().size();
        long permanentes = admin.getTodosEmpleados().stream()
            .filter(e -> e instanceof model.EmpleadoPermanente).count();
        long temporales = admin.getTodosEmpleados().stream()
            .filter(e -> e instanceof model.EmpleadoTemporal).count();

        statsPanel.add(crearStatCard("👥", "Total Empleados", String.valueOf(totalEmpleados), CompuWorkApp.ACCENT));
        statsPanel.add(crearStatCard("🏢", "Departamentos", String.valueOf(totalDepts), CompuWorkApp.ACCENT2));
        statsPanel.add(crearStatCard("📋", "Permanentes", String.valueOf(permanentes), CompuWorkApp.SUCCESS));
        statsPanel.add(crearStatCard("⏰", "Temporales", String.valueOf(temporales), CompuWorkApp.WARNING));
    }

    private JPanel crearStatCard(String icon, String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                g2.setColor(color);
                g2.fillRect(0, 0, 4, getHeight());
                g2.dispose();
            }
        };
        card.setBackground(CompuWorkApp.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CompuWorkApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nameLabel.setForeground(CompuWorkApp.TEXT_SECONDARY);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.add(nameLabel);
        right.add(valueLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);

        return card;
    }

    private JPanel crearPanelDepartamentos() {
        JPanel card = CompuWorkApp.crearCard("🏢  Departamentos");
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(CompuWorkApp.BG_CARD);

        for (Departamento d : admin.getDepartamentos()) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CompuWorkApp.BG_CARD);
            row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

            JLabel nameLabel = new JLabel("  " + d.getNombreDepartamento());
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            nameLabel.setForeground(CompuWorkApp.TEXT_PRIMARY);

            JLabel countLabel = new JLabel(d.getCantidadEmpleados() + " emp.");
            countLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            countLabel.setForeground(CompuWorkApp.ACCENT);
            countLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CompuWorkApp.ACCENT, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
            ));

            // Progress bar
            int maxEmp = Math.max(1, admin.getTodosEmpleados().size());
            int pct = (d.getCantidadEmpleados() * 100) / maxEmp;
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(pct);
            bar.setStringPainted(false);
            bar.setForeground(CompuWorkApp.ACCENT);
            bar.setBackground(CompuWorkApp.BG_DARK);
            bar.setBorderPainted(false);
            bar.setPreferredSize(new Dimension(0, 4));

            JPanel rowContent = new JPanel(new BorderLayout());
            rowContent.setBackground(CompuWorkApp.BG_CARD);
            rowContent.add(nameLabel, BorderLayout.CENTER);
            rowContent.add(countLabel, BorderLayout.EAST);

            row.add(rowContent, BorderLayout.CENTER);
            row.add(bar, BorderLayout.SOUTH);
            listPanel.add(row);
            listPanel.add(crearLineDivider());
        }
        card.add(listPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearPanelDesempeno() {
        JPanel card = CompuWorkApp.crearCard("📈  Empleados Recientes");
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(CompuWorkApp.BG_CARD);

        java.util.List<Empleado> empleados = admin.getTodosEmpleados();
        int shown = Math.min(empleados.size(), 5);
        for (int i = 0; i < shown; i++) {
            Empleado e = empleados.get(i);
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setBackground(CompuWorkApp.BG_CARD);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

            // Avatar
            JLabel avatar = new JLabel(e.getNombre().substring(0, 1).toUpperCase()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CompuWorkApp.ACCENT2);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
            avatar.setHorizontalAlignment(SwingConstants.CENTER);
            avatar.setPreferredSize(new Dimension(36, 36));

            JLabel nameLabel = new JLabel(e.getNombre());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            nameLabel.setForeground(CompuWorkApp.TEXT_PRIMARY);

            JLabel cargoLabel = new JLabel(e.getCargo());
            cargoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            cargoLabel.setForeground(CompuWorkApp.TEXT_SECONDARY);

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setBackground(CompuWorkApp.BG_CARD);
            info.add(nameLabel);
            info.add(cargoLabel);

            Color desColor = getDesempenoColor(e.getDesempeno());
            JLabel des = new JLabel("● " + e.getDesempeno());
            des.setFont(new Font("Segoe UI", Font.BOLD, 11));
            des.setForeground(desColor);

            row.add(avatar, BorderLayout.WEST);
            row.add(info, BorderLayout.CENTER);
            row.add(des, BorderLayout.EAST);
            listPanel.add(row);
            if (i < shown - 1) listPanel.add(crearLineDivider());
        }
        card.add(listPanel, BorderLayout.CENTER);
        return card;
    }

    private Color getDesempenoColor(String des) {
        if (des == null) return CompuWorkApp.TEXT_SECONDARY;
        switch (des) {
            case "Excelente": return CompuWorkApp.SUCCESS;
            case "Muy Bueno": return CompuWorkApp.ACCENT;
            case "Bueno": return CompuWorkApp.ACCENT2;
            case "Regular": return CompuWorkApp.WARNING;
            case "Deficiente": return CompuWorkApp.DANGER;
            default: return CompuWorkApp.TEXT_SECONDARY;
        }
    }

    private JSeparator crearLineDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(CompuWorkApp.BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    @Override
    public void refresh() {
        buildUI();
    }
}
