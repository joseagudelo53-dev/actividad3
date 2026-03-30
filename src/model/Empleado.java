package model;

import java.util.Date;

public abstract class Empleado {
    private int idEmpleado;
    private String nombre;
    private String cargo;
    private double salario;
    private String desempeno;
    private static int contadorId = 1;

    public Empleado(String nombre, String cargo, double salario) {
        this.idEmpleado = contadorId++;
        this.nombre = nombre;
        this.cargo = cargo;
        this.salario = salario;
        this.desempeno = "Sin evaluar";
    }

    public int getIdEmpleado() { return idEmpleado; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }
    public String getDesempeno() { return desempeno; }
    public void setDesempeno(String desempeno) { this.desempeno = desempeno; }

    public String consultarInformacion() {
        return String.format("ID: %d | Nombre: %s | Cargo: %s | Salario: $%.2f | Desempeño: %s",
                idEmpleado, nombre, cargo, salario, desempeno);
    }

    public abstract String consultarDesempeno();

    public abstract String getTipoEmpleado();

    @Override
    public String toString() {
        return String.format("[%d] %s - %s", idEmpleado, nombre, cargo);
    }
}
