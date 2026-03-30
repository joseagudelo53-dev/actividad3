package model;

import java.util.ArrayList;
import java.util.List;

public class Departamento {
    private String nombreDepartamento;
    private List<Empleado> empleados;
    private static int contadorDep = 1;
    private int idDepartamento;

    public Departamento(String nombreDepartamento) {
        this.idDepartamento = contadorDep++;
        this.nombreDepartamento = nombreDepartamento;
        this.empleados = new ArrayList<>();
    }

    public int getIdDepartamento() { return idDepartamento; }
    public String getNombreDepartamento() { return nombreDepartamento; }
    public void setNombreDepartamento(String nombre) { this.nombreDepartamento = nombre; }
    public List<Empleado> getEmpleados() { return empleados; }

    public void agregarEmpleado(Empleado e) {
        if (!empleados.contains(e)) {
            empleados.add(e);
        }
    }

    public void eliminarEmpleado(Empleado e) {
        empleados.remove(e);
    }

    public List<Empleado> listarEmpleados() {
        return new ArrayList<>(empleados);
    }

    public int getCantidadEmpleados() {
        return empleados.size();
    }

    @Override
    public String toString() {
        return nombreDepartamento + " (" + empleados.size() + " empleados)";
    }
}
