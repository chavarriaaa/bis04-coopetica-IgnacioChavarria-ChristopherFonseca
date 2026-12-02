package logica;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import modelo.Asociado;
import modelo.Sucursal;

public class GestorReportes {

    private final Cooperativa cooperativa;

    /**
     * Crea un gestor de reportes asociado a una cooperativa.
     *
     * @param cooperativa instancia de la cooperativa a consultar
     */
    public GestorReportes(Cooperativa cooperativa) {
        this.cooperativa = cooperativa;
    }

    /**
     * Genera un reporte general con el nombre de la cooperativa y el total de
     * sucursales y asociados registrados.
     *
     * @return texto con el reporte general
     */
    public String generarReporteGeneral() {
        StringBuilder sb = new StringBuilder();
        String nombreCoop = (cooperativa != null) ? cooperativa.getNombre() : "CoopeTica R.L.";
        sb.append("=== REPORTE GENERAL - ").append(nombreCoop).append(" ===\n");
        sb.append("Sucursales registradas: ").append(obtenerListaSucursales().size()).append("\n");
        sb.append("Asociados registrados: ").append(obtenerListaAsociados().size()).append("\n");
        return sb.toString();
    }

    /**
     * Genera un reporte en texto con la lista de sucursales registradas.
     *
     * @return texto con el reporte de sucursales
     */
    public String generarReporteSucursales() {
        ArrayList<Sucursal> lista = obtenerListaSucursales();
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE SUCURSALES ===\n");
        if (lista.isEmpty()) {
            sb.append("No hay sucursales registradas.\n");
            return sb.toString();
        }
        for (Sucursal s : lista) {
            sb.append("- ").append(s.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Genera un reporte en texto con la lista de asociados registrados.
     *
     * @return texto con el reporte de asociados
     */
    public String generarReporteAsociados() {
        ArrayList<Asociado> lista = obtenerListaAsociados();
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE ASOCIADOS ===\n");
        if (lista.isEmpty()) {
            sb.append("No hay asociados registrados.\n");
            return sb.toString();
        }
        for (Asociado a : lista) {
            sb.append("- ").append(a.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Abre un cuadro de diálogo para guardar el contenido de un reporte en un
     * archivo de texto ({@code .txt}).
     *
     * @param padre componente padre para centrar los diálogos
     * @param contenidoReporte texto del reporte que se va a guardar
     * @param nombreSugerido nombre sugerido para el archivo a exportar
     * @return {@code true} si el reporte se guardó correctamente; {@code false} en caso contrario
     */
    public boolean exportarReporteConChooser(Component padre, String contenidoReporte, String nombreSugerido) {
        if (contenidoReporte == null || contenidoReporte.isBlank()) {
            JOptionPane.showMessageDialog(
                    padre,
                    "No hay contenido para exportar.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte");
        if (nombreSugerido != null && !nombreSugerido.isBlank()) {
            chooser.setSelectedFile(new File(nombreSugerido));
        }

        int seleccion = chooser.showSaveDialog(padre);
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return false;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getAbsolutePath() + ".txt");
        }

        if (archivo.exists()) {
            int confirmar = JOptionPane.showConfirmDialog(
                    padre,
                    "El archivo ya existe. ¿Desea sobrescribirlo?",
                    "Confirmar sobrescritura",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirmar != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        try (PrintWriter out = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
            out.print(contenidoReporte);
            JOptionPane.showMessageDialog(
                    padre,
                    "Reporte guardado en:\n" + archivo.getAbsolutePath(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    padre,
                    "Error al guardar el reporte: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    private ArrayList<Sucursal> obtenerListaSucursales() {
        if (cooperativa == null) {
            return new ArrayList<>();
        }
        return cooperativa.listarSucursales();
    }

    private ArrayList<Asociado> obtenerListaAsociados() {
        if (cooperativa == null) {
            return new ArrayList<>();
        }
        return cooperativa.listarAsociados();
    }
}