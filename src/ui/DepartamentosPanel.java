package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class DepartamentosPanel extends JPanel implements Refreshable {
    private Administrador admin;
    private CompuWorkApp app;
    private JPanel cardsContainer;
    private JTable tablaEmpleados;
    private DefaultTableModel modeloEmpleados;
    private Departamento deptSeleccionado;

    public DepartamentosPanel(Administrador admin, CompuWorkApp app) {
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

        JLabel titulo = new JLabel("Departamentos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JButton btnNuevo = CompuWorkApp.crearBoton("+ Nuevo Departamento", CompuWorkApp.ACCENT);
        btnNuevo.addActionListener(e -> crearDepartamento());

        header.add(titulo, BorderLayout.WEST);
        header.add(btnNuevo, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Split pane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(320);
        split.setBackground(CompuWorkApp.BG_DARK);
        split.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));
        split.setDividerSize(8);

        // Left: department cards
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(CompuWorkApp.BG_DARK);

        JLabel leftTitle = new JLabel("Departamentos (" + admin.getDepartamentos().size() + ")");
        leftTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        leftTitle.setForeground(CompuWorkApp.TEXT_SECONDARY);
        leftTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        leftPanel.add(leftTitle, BorderLayout.NORTH);

        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBackground(CompuWorkApp.BG_DARK);
        JScrollPane leftScroll = new JScrollPane(cardsContainer);
        leftScroll.setBackground(CompuWorkApp.BG_DARK);
        leftScroll.getViewport().setBackground(CompuWorkApp.BG_DARK);
        leftScroll.setBorder(null);
        leftPanel.add(leftScroll, BorderLayout.CENTER);

        // Right: employees in dept
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(CompuWorkApp.BG_DARK);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

        JLabel rightTitle = new JLabel("Empleados del Departamento");
        rightTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rightTitle.setForeground(CompuWorkApp.TEXT_PRIMARY);
        rightTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        rightPanel.add(rightTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Cargo", "Tipo", "Desempeño"};
        modeloEmpleados = new DefaultTableModel(cols, 0);
        tablaEmpleados = CompuWorkApp.crearTabla(cols, modeloEmpleados);
        JScrollPane rightScroll = new JScrollPane(tablaEmpleados);
        rightScroll.getViewport().setBackground(CompuWorkApp.BG_CARD);
        rightScroll.setBorder(BorderFactory.createLineBorder(CompuWorkApp.BORDER_COLOR));
        rightPanel.add(rightScroll, BorderLayout.CENTER);

        split.setLeftComponent(leftPanel);
        split.setRightComponent(rightPanel);
        add(split, BorderLayout.CENTER);

        cargarDepartamentos();
    }

    private void cargarDepartamentos() {
        cardsContainer.removeAll();
        for (Departamento d : admin.getDepartamentos()) {
            cardsContainer.add(crearTarjetaDept(d));
            cardsContainer.add(Box.createVerticalStrut(8));
        }
        if (admin.getDepartamentos().isEmpty()) {
            JLabel empty = new JLabel("No hay departamentos creados.");
            empty.setForeground(CompuWorkApp.TEXT_SECONDARY);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cardsContainer.add(empty);
        }
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JPanel crearTarjetaDept(Departamento d) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(deptSeleccionado == d ? CompuWorkApp.ACCENT : CompuWorkApp.BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        card.setBackground(deptSeleccionado == d ? new Color(56, 189, 248, 20) : CompuWorkApp.BG_CARD);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel nameLabel = new JLabel("🏢  " + d.getNombreDepartamento());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JLabel countLabel = new JLabel(d.getCantidadEmpleados() + " empleados");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(CompuWorkApp.TEXT_SECONDARY);

        // Actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actionsPanel.setOpaque(false);
        JButton btnEdit = crearMiniBtn("✏", CompuWorkApp.ACCENT2);
        JButton btnDel = crearMiniBtn("🗑", CompuWorkApp.DANGER);

        btnEdit.addActionListener(e -> editarDepartamento(d));
        btnDel.addActionListener(e -> eliminarDepartamento(d));

        actionsPanel.add(btnEdit);
        actionsPanel.add(btnDel);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(nameLabel, BorderLayout.CENTER);
        top.add(actionsPanel, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                deptSeleccionado = d;
                cargarDepartamentos();
                mostrarEmpleadosDept(d);
            }
        });

        return card;
    }

    private JButton crearMiniBtn(String icon, Color color) {
        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        btn.setForeground(color);
        btn.setBackground(new Color(0, 0, 0, 0));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(2, 6, 2, 6));
        return btn;
    }

    private void mostrarEmpleadosDept(Departamento d) {
        modeloEmpleados.setRowCount(0);
        for (Empleado e : d.getEmpleados()) {
            modeloEmpleados.addRow(new Object[]{
                e.getIdEmpleado(), e.getNombre(), e.getCargo(),
                e.getTipoEmpleado(), e.getDesempeno()
            });
        }
    }

    private void crearDepartamento() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del departamento:", "Nuevo Departamento", JOptionPane.PLAIN_MESSAGE);
        if (nombre != null && !nombre.trim().isEmpty()) {
            Departamento d = new Departamento(nombre.trim());
            admin.gestionarDepartamentos(d);
            cargarDepartamentos();
        }
    }

    private void editarDepartamento(Departamento d) {
        String nuevo = (String) JOptionPane.showInputDialog(this, "Nuevo nombre:", "Editar Departamento",
            JOptionPane.PLAIN_MESSAGE, null, null, d.getNombreDepartamento());
        if (nuevo != null && !nuevo.trim().isEmpty()) {
            d.setNombreDepartamento(nuevo.trim());
            cargarDepartamentos();
        }
    }

    private void eliminarDepartamento(Departamento d) {
        if (!d.getEmpleados().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El departamento tiene empleados asignados. Reasígnelos primero.",
                "No se puede eliminar", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar el departamento '" + d.getNombreDepartamento() + "'?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            admin.eliminarDepartamento(d);
            if (deptSeleccionado == d) {
                deptSeleccionado = null;
                modeloEmpleados.setRowCount(0);
            }
            cargarDepartamentos();
        }
    }

    @Override
    public void refresh() {
        cargarDepartamentos();
        if (deptSeleccionado != null) mostrarEmpleadosDept(deptSeleccionado);
    }
}
