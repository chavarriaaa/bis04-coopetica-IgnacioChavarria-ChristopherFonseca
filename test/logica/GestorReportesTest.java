package logica;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import modelo.Asociado;
import modelo.Prestamo;
import modelo.Sucursal;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de la clase GestorReportes. No abren ventanas: el guardado se prueba
 * con una carpeta temporal.
 */
public class GestorReportesTest {

    @Rule
    public TemporaryFolder temporal = new TemporaryFolder();

    private Cooperativa cooperativa;
    private GestorReportes reportes;

    @Before
    public void preparar() {
        cooperativa = new Cooperativa("CoopeTica R.L.");
        cooperativa.registrarSucursal(new Sucursal("S01", "Centro"));
        cooperativa.registrarSucursal(new Sucursal("S02", "Heredia"));
        cooperativa.registrarSucursal(new Sucursal("S03", "Alajuela"));
        cooperativa.registrarAsociado(new Asociado("1-1111-1111", "Ana Mora", "A001",
                cooperativa.buscarSucursal("S01")));
        cooperativa.registrarAsociado(new Asociado("2-2222-2222", "Luis Rojas", "A002",
                cooperativa.buscarSucursal("S02")));
        cooperativa.registrarAsociado(new Asociado("3-3333-3333", "Marta Quesada", "A003",
                cooperativa.buscarSucursal("S01")));
        cooperativa.depositarAporte("1-1111-1111", 1000);
        cooperativa.depositarAporte("2-2222-2222", 2500);
        cooperativa.depositarAporte("3-3333-3333", 500);
        reportes = new GestorReportes(cooperativa);
    }

    @Test
    public void elReporteGeneralCuentaSucursalesYAsociados() {
        String texto = reportes.generarReporteGeneral();
        assertTrue(texto.contains("Sucursales registradas: 3"));
        assertTrue(texto.contains("Asociados registrados: 3"));
    }

    @Test
    public void elReportePorSucursalAgrupaYSumaLosAportes() {
        String texto = reportes.generarReporteAsociadosPorSucursal();
        assertTrue(texto.contains("Sucursal S01 - Centro"));
        assertTrue(texto.contains("Subtotal: " + String.format("%,.2f", 1500.0) + " (2 asociados)"));
        assertTrue(texto.contains("Subtotal: " + String.format("%,.2f", 2500.0) + " (1 asociados)"));
        assertTrue(texto.contains("(sin asociados)"));
        assertTrue(texto.contains("TOTAL GENERAL DE APORTES: " + String.format("%,.2f", 4000.0)));
    }

    @Test
    public void elReporteDePrestamosSoloIncluyeLosActivos() {
        Prestamo activo = new Prestamo(1, 100000, 10, 4, 100000);
        cooperativa.asignarPrestamo("1-1111-1111", activo);
        activo.generarCuotas(LocalDate.of(2026, 12, 1));
        activo.marcarCuotaPagada(1);
        Prestamo anulado = new Prestamo(1, 50000, 10, 4, 50000);
        cooperativa.asignarPrestamo("2-2222-2222", anulado);
        anulado.anular();

        String texto = reportes.generarReportePrestamosActivos();

        assertTrue(texto.contains("Préstamo #1 - Ana Mora"));
        assertTrue(texto.contains("Cuotas pagadas: 1 de 4"));
        assertFalse(texto.contains("Luis Rojas"));
        assertTrue(texto.contains("TOTAL: 1 préstamos activos"));
    }

    @Test
    public void sinPrestamosActivosElReporteLoAvisa() {
        assertTrue(reportes.generarReportePrestamosActivos().contains("No hay préstamos activos."));
    }

    @Test
    public void guardarReporteEscribeElContenidoEnUtf8() throws IOException {
        File destino = new File(temporal.getRoot(), "reporte.txt");
        String contenido = reportes.generarReporteAsociadosPorSucursal();

        reportes.guardarReporte(destino, contenido);

        assertEquals(contenido, Files.readString(destino.toPath(), StandardCharsets.UTF_8));
    }

    @Test
    public void guardarReporteRechazaUnContenidoVacioOUnDestinoNulo() {
        File destino = new File(temporal.getRoot(), "reporte.txt");
        assertThrows(IllegalArgumentException.class, () -> reportes.guardarReporte(destino, "  "));
        assertThrows(IllegalArgumentException.class, () -> reportes.guardarReporte(null, "texto"));
    }

    @Test
    public void guardarEnUnaCarpetaQueNoExisteLanzaIOException() {
        File destino = new File(temporal.getRoot(), "no_existe/reporte.txt");
        assertThrows(IOException.class, () -> reportes.guardarReporte(destino, "texto"));
    }
}