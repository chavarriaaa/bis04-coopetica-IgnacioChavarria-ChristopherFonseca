# bis04-coopetica-chavarria-fonseca

# Sistema de gestión de CoopeTica R.L.

**BIS04 · Programación II · Universidad Latina de Costa Rica**

## Integrantes
- José Ignacio Chavarría Delgado – cedula: 119830452 – GitHub: chavarriaaa
- Christopher Fonseca – cedula: 117870501– GitHub: chrisfons2000-eng

## Descripción del sistema
CoopeTica R.L. es una cooperativa de ahorro y crédito con varias sucursales. Este sistema de escritorio, hecho en Java con interfaz gráfica Swing, centraliza la información de sucursales, asociados, aportes, cuentas de ahorro y corriente, préstamos y cuotas. Guarda todo en archivos de texto para que la información no se pierda al cerrar el programa, y genera reportes que se pueden guardar en un archivo.

## Requisitos
- JDK 25
- Apache NetBeans 32

## Instrucciones de ejecución
1. Clonar el repositorio: `git clone https://github.com/chavarriaaa/bis04-coopetica-chavarria-fonseca.git`
2. Abrir NetBeans y elegir **File → Open Project**, seleccionando la carpeta clonada.
3. Verificar que el proyecto use JDK 25 (clic derecho en el proyecto → **Properties → Libraries**).
4. Ejecutar la clase principal (añadir los nombres exactos de cada clase mencionada) con **Run Project**.
5. Se abre la ventana principal del sistema.

## Estado del proyecto
| Módulo | Estado |
|---|---|
| Sucursales | listo para revisión final |
| Asociados |  listo para revisión final |
| Aportes | listo para revisión final |
| Cuentas | listo para revisión final |
| Préstamos | deben corregirse cosas |
| Cuotas | deben corregirse cosas |
| Persistencia | deben corregirse cosas |
| Reportes |listo para revisión final |
## Descripción del Sistema — CoopeTica R.L.

Sistema de gestión cooperativa desarrollado en Java dentro del curso de Programación II (`BIS04`), estructurado en paquetes de modelo, lógica, datos y presentación.

Permite administrar entidades del dominio cooperativo como sucursales, asociados, cuentas, aportes, cuotas y préstamos, junto con cálculos de interés y persistencia de datos. Dentro del paquete `logica`, el módulo de reportes (`GestorReportes`) centraliza la generación de resúmenes generales, de sucursales y de asociados, e incorpora exportación de reportes a archivo mediante `JFileChooser`.
