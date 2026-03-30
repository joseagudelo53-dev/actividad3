#!/bin/bash
# Script para compilar y ejecutar CompuWork
mkdir -p out
echo "Compilando CompuWork..."
javac -d out -sourcepath src $(find src -name "*.java")
if [ $? -eq 0 ]; then
    echo "Compilación exitosa. Ejecutando..."
    java -cp out ui.CompuWorkApp
else
    echo "Error de compilación. Verifique que Java JDK esté instalado."
fi
