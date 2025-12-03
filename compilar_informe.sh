#!/bin/bash

echo "Compilando informe_proyecto.tex..."
echo ""

# Primera compilación
pdflatex -interaction=nonstopmode informe_proyecto.tex

# Segunda compilación para referencias cruzadas
pdflatex -interaction=nonstopmode informe_proyecto.tex

echo ""
echo "Compilación completada!"
echo "El PDF se encuentra en: informe_proyecto.pdf"

