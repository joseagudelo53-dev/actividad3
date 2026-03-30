package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReportesPanel extends JPanel implements Refreshable {
    private Administrador admin;
    private CompuWorkApp app;
    private JTextArea reporteArea;
    private JComboBox<String> cbTipo;
    private JComboBox<String> cbSeleccion;

    public ReportesPanel(Administrador admin, CompuWorkApp app) {
        this.admin = admin;
        this.app = app;
        setBackground(CompuWorkApp.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CompuWorkApp.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(28, 28, 16, 28));

        JLabel titulo = new JLabel("Reportes de Desempeño");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JLabel subtitulo = new JLabel("Genere reportes individuales o por departamento");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(CompuWorkApp.TEXT_SECONDARY);

        JPanel ht = new JPanel();
        ht.setLayout(new BoxLayout(ht, BoxLayout.Y_AXIS));
        ht.setBackground(CompuWorkApp.BG_DARK);
        ht.add(titulo);
        ht.add(subtitulo);
        header.add(ht, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Content split
        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setBackground(CompuWorkApp.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));

        // Left controls
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBackground(CompuWorkApp.BG_CARD);
        controls.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CompuWorkApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 16, 20, 16)
        ));
        controls.setPreferredSize(new Dimension(260, 0));

        JLabel ctrlTitle = new JLabel("Opciones de Reporte");
        ctrlTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        ctrlTitle.setForeground(CompuWorkApp.TEXT_PRIMARY);
        ctrlTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        controls.add(ctrlTitle);
        controls.add(Box.createVerticalStrut(16));

        JLabel lTipo = CompuWorkApp.crearLabel("Tipo de Reporte");
        lTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(lTipo);
        controls.add(Box.createVerticalStrut(4));

        String[] tipos = {"Por Empleado", "Por Departamento"};
        cbTipo = CompuWorkApp.crearCombo(tipos);
        cbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(cbTipo);
        controls.add(Box.createVerticalStrut(14));

        JLabel lSel = CompuWorkApp.crearLabel("Seleccionar");
        lSel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(lSel);
        controls.add(Box.createVerticalStrut(4));

        cbSeleccion = CompuWorkApp.crearCombo(new String[]{});
        cbSeleccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbSeleccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(cbSeleccion);
        controls.add(Box.createVerticalStrut(20));

        JButton btnGenerar = CompuWorkApp.crearBoton("📊 Generar Reporte", CompuWorkApp.ACCENT);
        btnGenerar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGenerar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        controls.add(btnGenerar);
        controls.add(Box.createVerticalStrut(8));

        JButton btnLimpiar = CompuWorkApp.crearBoton("🗑 Limpiar", new Color(71, 85, 105));
        btnLimpiar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLimpiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        controls.add(btnLimpiar);
        controls.add(Box.createVerticalStrut(20));

        // Stats quick view
        JSeparator sep = new JSeparator();
        sep.setForeground(CompuWorkApp.BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(sep);
        controls.add(Box.createVerticalStrut(14));

        JLabel statsTitle = new JLabel("Resumen General");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsTitle.setForeground(CompuWorkApp.TEXT_SECONDARY);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(statsTitle);
        controls.add(Box.createVerticalStrut(10));

        JPanel statsGrid = crearResumenRapido();
        statsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(statsGrid);

        controls.add(Box.createVerticalGlue());

        // Right report area
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBackground(CompuWorkApp.BG_CARD);
        reportPanel.setBorder(BorderFactory.createLineBorder(CompuWorkApp.BORDER_COLOR, 1));

        JPanel reportHeader = new JPanel(new BorderLayout());
        reportHeader.setBackground(CompuWorkApp.BG_DARK);
        reportHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel reportTitle = new JLabel("📄  Vista del Reporte");
        reportTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reportTitle.setForeground(CompuWorkApp.TEXT_PRIMARY);
        reportHeader.add(reportTitle, BorderLayout.WEST);
        reportPanel.add(reportHeader, BorderLayout.NORTH);

        reporteArea = new JTextArea("Seleccione el tipo de reporte y haga clic en 'Generar Reporte'.");
        reporteArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reporteArea.setBackground(CompuWorkApp.BG_CARD);
        reporteArea.setForeground(CompuWorkApp.TEXT_PRIMARY);
        reporteArea.setEditable(false);
        reporteArea.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        reporteArea.setLineWrap(true);
        reporteArea.setWrapStyleWord(true);
        reporteArea.setCaretColor(CompuWorkApp.ACCENT);

        JScrollPane scrollReporte = new JScrollPane(reporteArea);
        scrollReporte.setBorder(null);
        scrollReporte.getViewport().setBackground(CompuWorkApp.BG_CARD);
        reportPanel.add(scrollReporte, BorderLayout.CENTER);

        content.add(controls, BorderLayout.WEST);
        content.add(reportPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        // Listeners
        actualizarSeleccion();
        cbTipo.addActionListener(e -> actualizarSeleccion());
        btnGenerar.addActionListener(e -> generarReporte());
        btnLimpiar.addActionListener(e -> reporteArea.setText("Reporte limpiado. Seleccione un nuevo reporte."));
    }

    private void actualizarSeleccion() {
        cbSeleccion.removeAllItems();
        if (cbTipo.getSelectedIndex() == 0) {
            for (Empleado e : admin.getTodosEmpleados()) {
                cbSeleccion.addItem(e.getNombre() + " [ID:" + e.getIdEmpleado() + "]");
            }
        } else {
            for (Departamento d : admin.getDepartamentos()) {
                cbSeleccion.addItem(d.getNombreDepartamento());
            }
        }
    }

    private void generarReporte() {
        int idx = cbSeleccion.getSelectedIndex();
        if (idx < 0) {
            reporteArea.setText("No hay elementos disponibles para generar el reporte.");
            return;
        }
        Reporte r = new Reporte("");
        if (cbTipo.getSelectedIndex() == 0) {
            Empleado emp = admin.getTodosEmpleados().get(idx);
            reporteArea.setText(r.generarReporte(emp));
        } else {
            Departamento dept = admin.getDepartamentos().get(idx);
            reporteArea.setText(r.generarReporte(dept));
        }
    }

    private JPanel crearResumenRapido() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.setBackground(CompuWorkApp.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("Excelente", 0L);
        counts.put("Muy Bueno", 0L);
        counts.put("Bueno", 0L);
        counts.put("Regular", 0L);
        counts.put("Deficiente", 0L);

        for (Empleado e : admin.getTodosEmpleados()) {
            counts.merge(e.getDesempeno(), 1L, Long::sum);
        }

        Color[] colors = {CompuWorkApp.SUCCESS, CompuWorkApp.ACCENT, CompuWorkApp.ACCENT2, CompuWorkApp.WARNING, CompuWorkApp.DANGER};
        String[] keys = {"Excelente", "Muy Bueno", "Bueno", "Regular", "Deficiente"};
        for (int i = 0; i < keys.length; i++) {
            String k = keys[i];
            long count = counts.getOrDefault(k, 0L);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(CompuWorkApp.BG_CARD);

            JLabel dot = new JLabel("●");
            dot.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dot.setForeground(colors[i]);

            JLabel label = new JLabel(k);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setForeground(CompuWorkApp.TEXT_SECONDARY);

            JLabel cnt = new JLabel(String.valueOf(count));
            cnt.setFont(new Font("Segoe UI", Font.BOLD, 12));
            cnt.setForeground(CompuWorkApp.TEXT_PRIMARY);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            left.setBackground(CompuWorkApp.BG_CARD);
            left.add(dot);
            left.add(label);

            row.add(left, BorderLayout.CENTER);
            row.add(cnt, BorderLayout.EAST);
            panel.add(row);
        }
        return panel;
    }

    @Override
    public void refresh() {
        actualizarSeleccion();
    }
}
