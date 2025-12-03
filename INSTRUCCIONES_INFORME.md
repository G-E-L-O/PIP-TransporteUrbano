# 📄 Instrucciones para Compilar el Informe LaTeX

## Requisitos

Para compilar el informe `informe_proyecto.tex`, necesitas tener instalado:

1. **LaTeX Distribution**:
   - **Windows**: [MiKTeX](https://miktex.org/download) o [TeX Live](https://www.tug.org/texlive/)
   - **macOS**: [MacTeX](https://www.tug.org/mactex/)
   - **Linux**: `sudo apt-get install texlive-full` (Ubuntu/Debian)

2. **Editor LaTeX** (opcional pero recomendado):
   - [TeXstudio](https://www.texstudio.org/)
   - [Overleaf](https://www.overleaf.com/) (online)
   - [TeXworks](https://www.tug.org/texworks/)

## Compilación

### Método 1: Script Automático (Recomendado)

**Windows:**
```bash
# Ejecutar el script batch
compilar_informe.bat
```

**Linux/macOS:**
```bash
# Dar permisos de ejecución
chmod +x compilar_informe.sh

# Ejecutar el script
./compilar_informe.sh
```

### Método 2: Desde la Terminal Manual

**Windows (PowerShell o CMD):**
```bash
# Navegar al directorio del proyecto
cd D:\PIP-TransporteUrbano

# Compilar el documento (2 veces para referencias cruzadas)
pdflatex informe_proyecto.tex
pdflatex informe_proyecto.tex
```

**Linux/macOS:**
```bash
# Navegar al directorio del proyecto
cd /ruta/al/proyecto

# Compilar el documento
pdflatex informe_proyecto.tex
pdflatex informe_proyecto.tex
```

### Método 3: Desde VS Code con Extensión LaTeX

Si tienes la extensión **LaTeX Workshop** en VS Code:

1. Abre `informe_proyecto.tex`
2. Presiona `Ctrl+Alt+B` (Windows/Linux) o `Cmd+Option+B` (macOS)
3. O click derecho → "Build LaTeX project"
4. El PDF se generará automáticamente

**Comando directo en VS Code:**
- `Ctrl+Shift+P` → "LaTeX Workshop: Build with recipe" → "pdflatex"

### Método 2: Usando TeXstudio

1. Abre `informe_proyecto.tex` en TeXstudio
2. Click en el botón "Build & View" (F5)
3. El PDF se generará automáticamente

### Método 3: Usando Overleaf (Online)

1. Ve a [Overleaf](https://www.overleaf.com/)
2. Crea un nuevo proyecto
3. Sube el archivo `informe_proyecto.tex`
4. Sube las imágenes a la carpeta `imagenes/`
5. Click en "Recompile"

## Imágenes Requeridas

El documento hace referencia a tres imágenes que debes crear/agregar:

### 1. `imagenes/genspark_uso.png`
- Captura de pantalla de Genspark AI siendo utilizado
- Muestra la interfaz con búsquedas relacionadas al proyecto
- Tamaño recomendado: 1200x800 px

### 2. `imagenes/gamma_presentacion.png`
- Captura de pantalla de una presentación creada con Gamma AI
- Muestra slides del proyecto PIP Transport
- Tamaño recomendado: 1200x800 px

### 3. `imagenes/heygen_video.png`
- Captura de pantalla de un video creado con HeyGen
- Muestra el avatar AI explicando funcionalidades
- Tamaño recomendado: 1200x800 px

### Crear la Carpeta de Imágenes

```bash
# Crear la carpeta
mkdir imagenes

# Coloca tus imágenes en esta carpeta con los nombres exactos:
# - genspark_uso.png
# - gamma_presentacion.png
# - heygen_video.png
```

## Personalización

### Cambiar Información

Puedes editar las siguientes secciones en el archivo `.tex`:

- **Título y autor**: Líneas 58-63
- **Fecha**: Se actualiza automáticamente con `\today`
- **Contenido**: Todas las secciones son editables

### Agregar Más Imágenes

Para agregar más imágenes, usa:

```latex
\begin{figure}[H]
\centering
\includegraphics[width=0.8\textwidth]{imagenes/tu_imagen.png}
\caption{Descripción de la imagen}
\label{fig:etiqueta}
\end{figure}
```

## Solución de Problemas

### Error: "File not found" para imágenes

- Verifica que la carpeta `imagenes/` existe
- Verifica que los nombres de archivo coinciden exactamente
- Usa rutas relativas, no absolutas

### Error: Paquetes faltantes

Si falta algún paquete LaTeX:

```bash
# MiKTeX: Se instalan automáticamente
# TeX Live: 
sudo tlmgr install nombre_paquete
```

### Error de compilación

1. Revisa los logs de error en la consola
2. Verifica que todos los paquetes estén instalados
3. Asegúrate de compilar 2-3 veces para referencias cruzadas

## Estructura del Documento

El informe incluye:

1. **Resumen Ejecutivo**
2. **Problema Real Identificado** (con análisis PESTEC)
3. **Solución Innovadora**
4. **¿Por Qué Ahora?** (tendencias, IA, sostenibilidad)
5. **Cliente Objetivo**
6. **Ventaja Competitiva Única**
7. **Impacto** (económico, social, ambiental)
8. **Herramientas de IA Utilizadas** (Genspark, Gamma, HeyGen)
9. **Conclusiones**
10. **Referencias**
11. **Apéndices**

## Formato de Salida

El documento se compila a PDF con:

- Formato A4
- Márgenes profesionales
- Encabezado y pie de página
- Numeración automática
- Tabla de contenidos
- Lista de figuras
- Referencias cruzadas

## Notas Importantes

- El documento está en español
- Usa codificación UTF-8
- Requiere compilación múltiple para referencias cruzadas
- Las imágenes deben estar en formato PNG o JPG
- El documento está listo para impresión profesional

---

**¿Problemas?** Revisa los logs de compilación para mensajes de error específicos.

