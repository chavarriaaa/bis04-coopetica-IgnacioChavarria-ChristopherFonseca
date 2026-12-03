package modelo;

import java.time.LocalDate;
import logica.InteresCompuesto;
import logica.InteresSimple;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de la clase Prestamo y de la integración de las políticas de interés.
 */
public class PrestamoTest {

    private static final LocalDate PRIMER_VENCIMIENTO = LocalDate.of(2026, 12, 1);

    @Test
    public void elInteresSimpleCalculaLaCuotaConLaPoliticaSimple() {
        Prestamo p = new Prestamo(1, 1_000_000, 12, 12, 1_000_000, new InteresSimple());
        p.generarCuotas(PRIMER_VENCIMIENTO);
        // 1.000.000 + 12 % anual durante 12 meses = 1.120.000 en 12 cuotas
        assertEquals(12, p.getCuotas().size());
        assertEquals(93_333.33, p.getCuotas().get(0).getMonto(), 0.01);
    }

    @Test
    public void elInteresCompuestoCobraMasQueElSimple() {
        Prestamo simple = new Prestamo(1, 1_000_000, 12, 12, 1_000_000, new InteresSimple());
        Prestamo compuesto = new Prestamo(2, 1_000_000, 12, 12, 1_000_000, new InteresCompuesto());
        simple.generarCuotas(PRIMER_VENCIMIENTO);
        compuesto.generarCuotas(PRIMER_VENCIMIENTO);
        assertTrue(compuesto.getCuotas().get(0).getMonto() > simple.getCuotas().get(0).getMonto());
        assertTrue(compuesto.getSaldoPendiente() > simple.getSaldoPendiente());
    }

    @Test
    public void sePuedeIntercambiarLaPoliticaAntesDeGenerarLasCuotas() {
        Prestamo p = new Prestamo(1, 1_000_000, 12, 12, 1_000_000);
        p.setPoliticaInteres(new InteresCompuesto());
        p.generarCuotas(PRIMER_VENCIMIENTO);
        assertEquals(93_902.09, p.getCuotas().get(0).getMonto(), 0.01);
    }

    @Test
    public void generarLasCuotasDosVecesFalla() {
        Prestamo p = new Prestamo(1, 100_000, 10, 6, 100_000);
        p.generarCuotas(PRIMER_VENCIMIENTO);
        assertThrows(IllegalStateException.class, () -> p.generarCuotas(PRIMER_VENCIMIENTO));
    }

    @Test
    public void pagarTodasLasCuotasDejaElPrestamoPagado() {
        Prestamo p = new Prestamo(1, 250_000, 8.5, 7, 250_000);
        p.generarCuotas(PRIMER_VENCIMIENTO);
        for (int i = 1; i <= 7; i++) {
            p.marcarCuotaPagada(i);
        }
        assertEquals(Prestamo.Estado.PAGADO, p.getEstado());
        assertEquals(0.0, p.getSaldoPendiente(), 0.001);
    }

    @Test
    public void pagarUnaCuotaInexistenteFalla() {
        Prestamo p = new Prestamo(1, 100_000, 10, 6, 100_000);
        p.generarCuotas(PRIMER_VENCIMIENTO);
        assertThrows(IllegalArgumentException.class, () -> p.marcarCuotaPagada(99));
    }

    @Test
    public void pagarSinHaberGeneradoLasCuotasFalla() {
        Prestamo p = new Prestamo(1, 100_000, 10, 6, 100_000);
        assertThrows(IllegalArgumentException.class, () -> p.marcarCuotaPagada(1));
    }

    @Test
    public void unPrestamoAnuladoNoSeCobra() {
        Prestamo p = new Prestamo(1, 100_000, 10, 6, 100_000);
        p.generarCuotas(PRIMER_VENCIMIENTO);
        p.anular();
        assertEquals(Prestamo.Estado.ANULADO, p.getEstado());
        assertThrows(IllegalStateException.class, () -> p.marcarCuotaPagada(1));
    }

    @Test
    public void unaTasaNoNumericaOUnaNegativaSeRechazan() {
        assertThrows(IllegalArgumentException.class,
                () -> new Prestamo(1, 100_000, -1, 6, 100_000));
        assertThrows(IllegalArgumentException.class,
                () -> new Prestamo(1, 100_000, Double.NaN, 6, 100_000));
    }
}
