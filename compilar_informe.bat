@echo off
echo Compilando informe_proyecto.tex...
echo.

REM Primera compilacion
pdflatex -interaction=nonstopmode informe_proyecto.tex

REM Segunda compilacion para referencias cruzadas
pdflatex -interaction=nonstopmode informe_proyecto.tex

echo.
echo Compilacion completada!
echo El PDF se encuentra en: informe_proyecto.pdf
pause

