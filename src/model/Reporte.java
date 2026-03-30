package model;

import java.util.Date;
import java.text.SimpleDateFormat;

public class Reporte {
    private String contenido;
    private Date fechaGeneracion;

    public Reporte(String contenido) {
        this.contenido = contenido;
        this.fechaGeneracion = new Date();
    }

    public String getContenido() { return contenido; }
    public Date getFechaGeneracion() { return fechaGeneracion; }

    public String generarReporte(Departamento d) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("         REPORTE DE DEPARTAMENTO\n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("Departamento: ").append(d.getNombreDepartamento()).append("\n");
        sb.append("Fecha: ").append(sdf.format(new Date())).append("\n");
        sb.append("Total Empleados: ").append(d.getCantidadEmpleados()).append("\n");
        sb.append("───────────────────────────────────────────────\n");
        int perm = 0, temp = 0;
        double totalSalarios = 0;
        for (Empleado e : d.getEmpleados()) {
            sb.append(e.consultarInformacion()).append("\n");
            if (e instanceof EmpleadoPermanente) perm++;
            else temp++;
            totalSalarios += e.getSalario();
        }
        sb.append("───────────────────────────────────────────────\n");
        sb.append("Permanentes: ").append(perm).append(" | Temporales: ").append(temp).append("\n");
        sb.append(String.format("Nómina Total: $%.2f\n", totalSalarios));
        sb.append("═══════════════════════════════════════════════\n");
        this.contenido = sb.toString();
        return this.contenido;
    }

    public String generarReporte(Empleado e) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("         REPORTE INDIVIDUAL DE EMPLEADO\n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("Fecha: ").append(sdf.format(new Date())).append("\n");
        sb.append("───────────────────────────────────────────────\n");
        sb.append(e.consultarInformacion()).append("\n");
        sb.append("Tipo: ").append(e.getTipoEmpleado()).append("\n");
        sb.append("Evaluación: ").append(e.consultarDesempeno()).append("\n");
        sb.append("═══════════════════════════════════════════════\n");
        this.contenido = sb.toString();
        return this.contenido;
    }
}
