package logica;

import java.util.ArrayList;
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