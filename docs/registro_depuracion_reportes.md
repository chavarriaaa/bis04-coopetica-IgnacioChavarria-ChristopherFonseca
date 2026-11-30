## Registro de Depuración — Módulo de Reportes (`feature/reportes`)

- **Componente:** `src/logica/GestorReportes.java` y rama `feature/reportes`.
- **1. Integración con `Cooperativa`:** Se ajustó la generación de reportes para usar los métodos existentes (`listarSucursales()` y `listarAsociados()`) y se comprobó que el proyecto compila sin errores en NetBeans. Estado: Resuelto.
- **2. Exportación a archivo:** Se implementó `exportarReporteConChooser` con `JFileChooser` y se verificó su compilación correcta en `feature/reportes`. Estado: Resuelto.
- **3. Control de versiones y Pull Request:** Se removió `.DS_Store` de `main`, se mantuvieron los cambios aislados en `feature/reportes` y se subieron ambos commits al PR #23 hacia `main` para revisión. Estado: Resuelto.
