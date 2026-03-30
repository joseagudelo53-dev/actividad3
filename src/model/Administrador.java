package model;

import java.util.ArrayList;
import java.util.List;

public class Administrador {
    private List<Departamento> departamentos;
    private List<Empleado> todosEmpleados;

    public Administrador() {
        this.departamentos = new ArrayList<>();
        this.todosEmpleados = new ArrayList<>();
    }

    // --- Gestión de Empleados ---
    public void agregarEmpleado(Empleado e) {
        todosEmpleados.add(e);
    }

    public void eliminarEmpleado(Empleado e) {
        // Remove from all departments
        for (Departamento d : departamentos) {
            d.eliminarEmpleado(e);
        }
        todosEmpleados.remove(e);
    }

    public List<Empleado> getTodosEmpleados() {
        return new ArrayList<>(todosEmpleados);
    }

    public Empleado buscarEmpleadoPorId(int id) {
        for (Empleado e : todosEmpleados) {
            if (e.getIdEmpleado() == id) return e;
        }
        return null;
    }

    // --- Gestión de Departamentos ---
    public void gestionarDepartamentos(Departamento d) {
        departamentos.add(d);
    }

    public void eliminarDepartamento(Departamento d) {
        departamentos.remove(d);
    }

    public List<Departamento> getDepartamentos() {
        return new ArrayList<>(departamentos);
    }

    public void asignarEmpleadoADepartamento(Empleado e, Departamento d) {
        // Remove from other departments first
        for (Departamento dep : departamentos) {
            dep.eliminarEmpleado(e);
        }
        d.agregarEmpleado(e);
    }

    public Departamento getDepartamentoDeEmpleado(Empleado e) {
        for (Departamento d : departamentos) {
            if (d.getEmpleados().contains(e)) return d;
        }
        return null;
    }

    // --- Generación de Reportes ---
    public Reporte generarReporte(Empleado e) {
        Reporte r = new Reporte("");
        r.generarReporte(e);
        return r;
    }

    public Reporte generarReporte(Departamento d) {
        Reporte r = new Reporte("");
        r.generarReporte(d);
        return r;
    }

    public void gestionarEmpleado(Empleado e) {
        // placeholder to match UML
    }
}
