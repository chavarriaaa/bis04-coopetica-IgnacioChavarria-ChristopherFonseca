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

    public GestorReportes(Cooperativa cooperativa) {
        this.cooperativa = cooperativa;
    }

    public String generarReporteGeneral() {
        StringBuilder sb = new StringBuilder();
        String nombreCoop = (cooperativa != null) ? cooperativa.getNombre() : "CoopeTica R.L.";
        sb.append("=== REPORTE GENERAL - ").append(nombreCoop).append(" ===\n");
        sb.append("Sucursales registradas: ").append(obtenerListaSucursales().size()).append("\n");
        sb.append("Asociados registrados: ").append(obtenerListaAsociados().size()).append("\n");
        return sb.toString();
    }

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