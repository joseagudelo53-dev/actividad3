package model;

public class EmpleadoPermanente extends Empleado {
    private String tipoContrato;

    public EmpleadoPermanente(String nombre, String cargo, double salario, String tipoContrato) {
        super(nombre, cargo, salario);
        this.tipoContrato = tipoContrato;
    }

    public String getTipoContrato() { return tipoContrato; }
    public void setTipoContrato(String tipoContrato) { this.tipoContrato = tipoContrato; }

    @Override
    public String consultarDesempeno() {
        return String.format("Empleado Permanente | Contrato: %s | Desempeño: %s", tipoContrato, getDesempeno());
    }

    @Override
    public String getTipoEmpleado() { return "Permanente"; }
}
