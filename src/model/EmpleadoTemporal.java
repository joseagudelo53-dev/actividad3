package model;

import java.util.Date;
import java.text.SimpleDateFormat;

public class EmpleadoTemporal extends Empleado {
    private Date fechaIngreso;
    private Date fechaFin;

    public EmpleadoTemporal(String nombre, String cargo, double salario, Date fechaIngreso, Date fechaFin) {
        super(nombre, cargo, salario);
        this.fechaIngreso = fechaIngreso;
        this.fechaFin = fechaFin;
    }

    public Date getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(Date fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }

    @Override
    public String consultarDesempeno() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return String.format("Empleado Temporal | Ingreso: %s | Fin: %s | Desempeño: %s",
                sdf.format(fechaIngreso), sdf.format(fechaFin), getDesempeno());
    }

    @Override
    public String getTipoEmpleado() { return "Temporal"; }

    public String getFechaIngresoStr() {
        return new SimpleDateFormat("dd/MM/yyyy").format(fechaIngreso);
    }

    public String getFechaFinStr() {
        return new SimpleDateFormat("dd/MM/yyyy").format(fechaFin);
    }
}
