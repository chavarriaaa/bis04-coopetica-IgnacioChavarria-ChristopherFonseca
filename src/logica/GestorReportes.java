package logica;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import modelo.Asociado;
import modelo.Cuota;
import modelo.Prestamo;
import modelo.Sucursal;

/**
 * Genera los reportes de la cooperativa como texto y los guarda en archivos.
 * No contiene ningún componente gráfico: la selección del archivo de destino
 * le corresponde a la capa de presentación.
 */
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
     * Genera un reporte con los asociados agrupados por sucursal, con su saldo
     * de aportes, el subtotal de cada sucursal y el total general.
     *
     * @return texto con el reporte de asociados por sucursal
     */
    public String generarReporteAsociadosPorSucursal() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ASOCIADOS POR SUCURSAL (SALDO DE APORTES) ===\n");
        ArrayList<Sucursal> sucursales = obtenerListaSucursales();
        if (sucursales.isEmpty()) {
            sb.append("No hay sucursales registradas.\n");
            return sb.toString();
        }
        ArrayList<Asociado> asociados = obtenerListaAsociados();
        double totalGeneral = 0;
        for (Sucursal s : sucursales) {
            sb.append("\nSucursal ").append(s.toString()).append("\n");
            double subtotal = 0;
            int cantidad = 0;
            for (Asociado a : asociados) {
                if (a.getSucursal().getCodigo().equals(s.getCodigo())) {
                    sb.append("  ").append(a.getCedula()).append("  ").append(a.getNombre())
                            .append("  ").append(dinero(a.getSaldoAportes())).append("\n");
                    subtotal += a.getSaldoAportes();
                    cantidad++;
                }
            }
            if (cantidad == 0) {
                sb.append("  (sin asociados)\n");
            }
            sb.append("  Subtotal: ").append(dinero(subtotal))
                    .append(" (").append(cantidad).append(" asociados)\n");
            totalGeneral += subtotal;
        }
        sb.append("\nTOTAL GENERAL DE APORTES: ").append(dinero(totalGeneral)).append("\n");
        return sb.toString();
    }

    /**
     * Genera un reporte con el estado de los préstamos activos: monto, tipo de
     * interés, cuotas pagadas y saldo pendiente de cada uno.
     *
     * @return texto con el reporte de préstamos activos
     */
    public String generarReportePrestamosActivos() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO DE LOS PRÉSTAMOS ACTIVOS ===\n");
        int cantidad = 0;
        double saldoTotal = 0;
        for (Asociado a : obtenerListaAsociados()) {
            for (Prestamo p : a.getPrestamos()) {
                if (!p.estaActivo()) {
                    continue;
                }
                int pagadas = 0;
                for (Cuota c : p.getCuotas()) {
                    if (c.isPagada()) {
                        pagadas++;
                    }
                }
                String tipo = (p.getPoliticaInteres() instanceof InteresCompuesto) ? "compuesto" : "simple";
                sb.append("\nPréstamo #").append(p.getNumero()).append(" - ").append(a.getNombre())
                        .append(" (").append(a.getCedula()).append(")\n");
                sb.append("  Monto: ").append(dinero(p.getMonto()))
                        .append(" | Interés ").append(tipo).append(" ")
                        .append(String.format("%.2f", p.getTasaInteres())).append(" % anual | ")
                        .append(p.getPlazoMeses()).append(" meses\n");
                sb.append("  Cuotas pagadas: ").append(pagadas).append(" de ")
                        .append(p.getCuotas().size()).append("\n");
                sb.append("  Saldo pendiente: ").append(dinero(p.getSaldoPendiente())).append("\n");
                cantidad++;
                saldoTotal += p.getSaldoPendiente();
            }
        }
        if (cantidad == 0) {
            sb.append("No hay préstamos activos.\n");
            return sb.toString();
        }
        sb.append("\nTOTAL: ").append(cantidad).append(" préstamos activos | saldo pendiente: ")
                .append(dinero(saldoTotal)).append("\n");
        return sb.toString();
    }

    /**
     * Guarda el contenido de un reporte en un archivo de texto (UTF-8).
     * Si el archivo ya existe, se reemplaza su contenido.
     *
     * @param destino archivo donde se guarda el reporte; no puede ser nulo
     * @param contenido texto del reporte; no puede ser nulo ni estar vacío
     * @throws IOException si ocurre un error al escribir el archivo
     * @throws IllegalArgumentException si el destino es nulo o el contenido está vacío
     */
    public void guardarReporte(File destino, String contenido) throws IOException {
        if (destino == null) {
            throw new IllegalArgumentException("El archivo de destino es obligatorio.");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("No hay contenido para guardar.");
        }
        try (BufferedWriter escritor =
                new BufferedWriter(new FileWriter(destino, StandardCharsets.UTF_8))) {
            escritor.write(contenido);
        }
    }

    private String dinero(double monto) {
        return String.format("%,.2f", monto);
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