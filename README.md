# CompuWork - Sistema de Gestión de Recursos Humanos

## Requisitos
- Java JDK 8 o superior
- Sistema operativo: Windows, macOS o Linux

## Cómo compilar y ejecutar

### Opción 1: Script automático (Linux/macOS)
```bash
chmod +x compilar_y_ejecutar.sh
./compilar_y_ejecutar.sh
```

### Opción 2: Manual
```bash
mkdir -p out
javac -d out -sourcepath src $(find src -name "*.java")
java -cp out ui.CompuWorkApp
```

### Opción 3: Windows (CMD)
```cmd
mkdir out
javac -d out -sourcepath src src\model\*.java src\ui\*.java
java -cp out ui.CompuWorkApp
```

## Estructura del Proyecto
```
CompuWork/
├── src/
│   ├── model/
│   │   ├── Empleado.java          (Clase abstracta base)
│   │   ├── EmpleadoPermanente.java (Hereda de Empleado)
│   │   ├── EmpleadoTemporal.java   (Hereda de Empleado)
│   │   ├── Departamento.java       (Gestión de dptos)
│   │   ├── Reporte.java            (Generación de reportes)
│   │   └── Administrador.java      (Controlador principal)
│   └── ui/
│       ├── CompuWorkApp.java        (Ventana principal + estilos)
│       ├── DashboardPanel.java      (Panel de inicio)
│       ├── EmpleadosPanel.java      (CRUD empleados)
│       ├── DepartamentosPanel.java  (Gestión de dptos)
│       ├── ReportesPanel.java       (Generación de reportes)
│       └── Refreshable.java         (Interface de refresco)
└── compilar_y_ejecutar.sh

## Funcionalidades
- ✅ Dashboard con métricas en tiempo real
- ✅ Crear, editar y eliminar empleados (permanentes y temporales)
- ✅ Buscar empleados por nombre o cargo
- ✅ Asignar empleados a departamentos
- ✅ Gestión completa de departamentos (crear/editar/eliminar)
- ✅ Ver empleados por departamento
- ✅ Generar reportes individuales y por departamento
- ✅ Filtro de desempeño visual con colores
- ✅ Interfaz oscura moderna y responsiva
```
