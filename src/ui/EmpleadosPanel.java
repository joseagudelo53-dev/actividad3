package ui;

import model.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class EmpleadosPanel extends JPanel implements Refreshable {
    private Administrador admin;
    private CompuWorkApp app;
    private DefaultTableModel tableModel;
    private JTable tabla;

    public EmpleadosPanel(Administrador admin, CompuWorkApp app) {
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

        JLabel titulo = new JLabel("Gestión de Empleados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(CompuWorkApp.TEXT_PRIMARY);

        JButton btnAgregar = CompuWorkApp.crearBoton("+ Nuevo Empleado", CompuWorkApp.ACCENT);
        btnAgregar.addActionListener(e -> mostrarDialogoAgregar());

        header.add(titulo, BorderLayout.WEST);
        header.add(btnAgregar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CompuWorkApp.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(CompuWorkApp.BG_DARK);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        JTextField searchField = CompuWorkApp.crearCampo("Buscar empleado...");
        searchPanel.add(searchField, BorderLayout.CENTER);
        content.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Nombre", "Cargo", "Tipo", "Salario", "Desempeño", "Departamento"};
        tableModel = new DefaultTableModel(cols, 0);
        tabla = CompuWorkApp.crearTabla(cols, tableModel);

        // Custom renderer for Desempeño column
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String val = v != null ? v.toString() : "";
                switch (val) {
                    case "Excelente": lbl.setForeground(CompuWorkApp.SUCCESS); break;
                    case "Muy Bueno": lbl.setForeground(CompuWorkApp.ACCENT); break;
                    case "Bueno": lbl.setForeground(CompuWorkApp.ACCENT2); break;
                    case "Regular": lbl.setForeground(CompuWorkApp.WARNING); break;
                    case "Deficiente": lbl.setForeground(CompuWorkApp.DANGER); break;
                    default: lbl.setForeground(CompuWorkApp.TEXT_SECONDARY);
                }
                lbl.setBackground(sel ? new Color(56, 189, 248, 30) : CompuWorkApp.BG_CARD);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        });

        cargarDatos();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBackground(CompuWorkApp.BG_CARD);
        scroll.getViewport().setBackground(CompuWorkApp.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(CompuWorkApp.BORDER_COLOR));

        content.add(scroll, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(CompuWorkApp.BG_DARK);
        actions.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnEditar = CompuWorkApp.crearBoton("✏ Editar", CompuWorkApp.ACCENT2);
        JButton btnEliminar = CompuWorkApp.crearBoton("🗑 Eliminar", CompuWorkApp.DANGER);
        JButton btnAsignar = CompuWorkApp.crearBoton("🏢 Asignar Dept.", new Color(20, 184, 166));
        JButton btnReporte = CompuWorkApp.crearBoton("📊 Reporte", new Color(168, 85, 247));

        btnEditar.addActionListener(e -> editarEmpleado());
        btnEliminar.addActionListener(e -> eliminarEmpleado());
        btnAsignar.addActionListener(e -> asignarDepartamento());
        btnReporte.addActionListener(e -> verReporte());

        actions.add(btnAsignar);
        actions.add(btnReporte);
        actions.add(btnEditar);
        actions.add(btnEliminar);
        content.add(actions, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        // Search filter
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filtrarTabla(searchField.getText().trim());
            }
        });
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        for (Empleado emp : admin.getTodosEmpleados()) {
            Departamento dep = admin.getDepartamentoDeEmpleado(emp);
            tableModel.addRow(new Object[]{
                emp.getIdEmpleado(),
                emp.getNombre(),
                emp.getCargo(),
                emp.getTipoEmpleado(),
                String.format("$%,.0f", emp.getSalario()),
                emp.getDesempeno(),
                dep != null ? dep.getNombreDepartamento() : "Sin asignar"
            });
        }
    }

    private void filtrarTabla(String texto) {
        tableModel.setRowCount(0);
        for (Empleado emp : admin.getTodosEmpleados()) {
            if (emp.getNombre().toLowerCase().contains(texto.toLowerCase()) ||
                emp.getCargo().toLowerCase().contains(texto.toLowerCase())) {
                Departamento dep = admin.getDepartamentoDeEmpleado(emp);
                tableModel.addRow(new Object[]{
                    emp.getIdEmpleado(), emp.getNombre(), emp.getCargo(),
                    emp.getTipoEmpleado(), String.format("$%,.0f", emp.getSalario()),
                    emp.getDesempeno(), dep != null ? dep.getNombreDepartamento() : "Sin asignar"
                });
            }
        }
    }

    private Empleado getEmpleadoSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un empleado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return admin.buscarEmpleadoPorId(id);
    }

    private void mostrarDialogoAgregar() {
        JDialog dlg = crearDialogoBase("Nuevo Empleado", 480, 420);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CompuWorkApp.BG_CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 8, 6, 8);

        JTextField fNombre = CompuWorkApp.crearCampo("Nombre completo");
        JTextField fCargo = CompuWorkApp.crearCampo("Cargo / Posición");
        JTextField fSalario = CompuWorkApp.crearCampo("Salario (ej: 3500000)");
        String[] desOpts = {"Sin evaluar", "Excelente", "Muy Bueno", "Bueno", "Regular", "Deficiente"};
        JComboBox<String> cbDesempeno = CompuWorkApp.crearCombo(desOpts);
        String[] tipoOpts = {"Permanente", "Temporal"};
        JComboBox<String> cbTipo = CompuWorkApp.crearCombo(tipoOpts);

        // Extra fields panel (switches based on type)
        JPanel extraPanel = new JPanel(new GridBagLayout());
        extraPanel.setBackground(CompuWorkApp.BG_CARD);

        JTextField fContrato = CompuWorkApp.crearCampo("Tipo de contrato");
        JTextField fFechaFin = CompuWorkApp.crearCampo("Fecha fin (dd/MM/yyyy)");

        Runnable updateExtra = () -> {
            extraPanel.removeAll();
            GridBagConstraints ec = new GridBagConstraints();
            ec.fill = GridBagConstraints.HORIZONTAL; ec.insets = new Insets(4, 0, 4, 0); ec.gridx = 0; ec.weightx = 1;
            if (cbTipo.getSelectedIndex() == 0) {
                extraPanel.add(CompuWorkApp.crearLabel("Tipo Contrato"), ec);
                ec.gridy = 1; extraPanel.add(fContrato, ec);
            } else {
                extraPanel.add(CompuWorkApp.crearLabel("Fecha Fin Contrato"), ec);
                ec.gridy = 1; extraPanel.add(fFechaFin, ec);
            }
            extraPanel.revalidate(); extraPanel.repaint();
        };
        updateExtra.run();
        cbTipo.addActionListener(e -> updateExtra.run());

        agrFormRow(form, gc, "Nombre", fNombre, 0);
        agrFormRow(form, gc, "Cargo", fCargo, 1);
        agrFormRow(form, gc, "Salario", fSalario, 2);
        agrFormRow(form, gc, "Tipo Empleado", cbTipo, 3);
        agrFormRow(form, gc, "Desempeño", cbDesempeno, 4);
        gc.gridy = 5; gc.gridx = 0; gc.gridwidth = 2;
        form.add(extraPanel, gc);

        JButton btnGuardar = CompuWorkApp.crearBoton("Guardar Empleado", CompuWorkApp.SUCCESS);
        gc.gridy = 6; form.add(btnGuardar, gc);

        dlg.add(form, BorderLayout.CENTER);

        btnGuardar.addActionListener(ev -> {
            try {
                String nombre = fNombre.getText().trim();
                String cargo = fCargo.getText().trim();
                double salario = Double.parseDouble(fSalario.getText().trim());
                String desempeno = (String) cbDesempeno.getSelectedItem();

                if (nombre.isEmpty() || cargo.isEmpty()) throw new Exception("Campos requeridos vacíos");

                Empleado nuevoEmp;
                if (cbTipo.getSelectedIndex() == 0) {
                    nuevoEmp = new model.EmpleadoPermanente(nombre, cargo, salario, fContrato.getText().trim());
                } else {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                    Date fechaFin = sdf.parse(fFechaFin.getText().trim());
                    nuevoEmp = new model.EmpleadoTemporal(nombre, cargo, salario, new Date(), fechaFin);
                }
                nuevoEmp.setDesempeno(desempeno);
                admin.agregarEmpleado(nuevoEmp);
                cargarDatos();
                dlg.dispose();
                showSuccess("Empleado agregado exitosamente.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Salario inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dlg.setVisible(true);
    }

    private void editarEmpleado() {
        Empleado emp = getEmpleadoSeleccionado();
        if (emp == null) return;

        JDialog dlg = crearDialogoBase("Editar Empleado: " + emp.getNombre(), 440, 320);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CompuWorkApp.BG_CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 8, 6, 8);

        JTextField fNombre = CompuWorkApp.crearCampo("");
        fNombre.setText(emp.getNombre());
        JTextField fCargo = CompuWorkApp.crearCampo("");
        fCargo.setText(emp.getCargo());
        JTextField fSalario = CompuWorkApp.crearCampo("");
        fSalario.setText(String.valueOf(emp.getSalario()));
        String[] desOpts = {"Sin evaluar", "Excelente", "Muy Bueno", "Bueno", "Regular", "Deficiente"};
        JComboBox<String> cbDes = CompuWorkApp.crearCombo(desOpts);
        cbDes.setSelectedItem(emp.getDesempeno());

        agrFormRow(form, gc, "Nombre", fNombre, 0);
        agrFormRow(form, gc, "Cargo", fCargo, 1);
        agrFormRow(form, gc, "Salario", fSalario, 2);
        agrFormRow(form, gc, "Desempeño", cbDes, 3);

        JButton btnGuardar = CompuWorkApp.crearBoton("Guardar Cambios", CompuWorkApp.ACCENT);
        gc.gridy = 4; gc.gridx = 0; gc.gridwidth = 2;
        form.add(btnGuardar, gc);

        dlg.add(form, BorderLayout.CENTER);
        btnGuardar.addActionListener(ev -> {
            try {
                emp.setNombre(fNombre.getText().trim());
                emp.setCargo(fCargo.getText().trim());
                emp.setSalario(Double.parseDouble(fSalario.getText().trim()));
                emp.setDesempeno((String) cbDes.getSelectedItem());
                cargarDatos();
                dlg.dispose();
                showSuccess("Empleado actualizado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Salario inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        dlg.setVisible(true);
    }

    private void eliminarEmpleado() {
        Empleado emp = getEmpleadoSeleccionado();
        if (emp == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar a " + emp.getNombre() + "?", "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            admin.eliminarEmpleado(emp);
            cargarDatos();
            showSuccess("Empleado eliminado.");
        }
    }

    private void asignarDepartamento() {
        Empleado emp = getEmpleadoSeleccionado();
        if (emp == null) return;

        java.util.List<Departamento> depts = admin.getDepartamentos();
        if (depts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay departamentos creados.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] nombres = depts.stream().map(Departamento::getNombreDepartamento).toArray(String[]::new);
        String sel = (String) JOptionPane.showInputDialog(this,
            "Seleccionar departamento para " + emp.getNombre(),
            "Asignar Departamento", JOptionPane.QUESTION_MESSAGE, null, nombres, nombres[0]);
        if (sel != null) {
            for (Departamento d : depts) {
                if (d.getNombreDepartamento().equals(sel)) {
                    admin.asignarEmpleadoADepartamento(emp, d);
                    break;
                }
            }
            cargarDatos();
            showSuccess(emp.getNombre() + " asignado a " + sel + ".");
        }
    }

    private void verReporte() {
        Empleado emp = getEmpleadoSeleccionado();
        if (emp == null) return;
        Reporte r = admin.generarReporte(emp);
        JTextArea ta = new JTextArea(r.getContenido());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(CompuWorkApp.BG_DARK);
        ta.setForeground(CompuWorkApp.TEXT_PRIMARY);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(520, 280));
        JOptionPane.showMessageDialog(this, sp, "Reporte - " + emp.getNombre(), JOptionPane.PLAIN_MESSAGE);
    }

    private JDialog crearDialogoBase(String titulo, int w, int h) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), titulo, true);
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(CompuWorkApp.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JLabel header = new JLabel("  " + titulo);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setForeground(CompuWorkApp.TEXT_PRIMARY);
        header.setBackground(CompuWorkApp.BG_DARK);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        dlg.add(header, BorderLayout.NORTH);

        return dlg;
    }

    private void agrFormRow(JPanel form, GridBagConstraints gc, String label, JComponent comp, int row) {
        gc.gridy = row; gc.gridx = 0; gc.gridwidth = 1; gc.weightx = 0.3;
        form.add(CompuWorkApp.crearLabel(label), gc);
        gc.gridx = 1; gc.weightx = 0.7;
        form.add(comp, gc);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refresh() {
        cargarDatos();
    }
}
