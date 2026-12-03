package modelo;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de la clase CuentaCorriente y de su sobregiro.
 */
public class CuentaCorrienteTest {

    private Asociado crearAsociado() {
        return new Asociado("1-1111-1111", "Ana Mora", "A001", new Sucursal("S01", "Centro"));
    }

    @Test
    public void retirarDentroDelLimiteDejaElSaldoNegativo() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 10);
        cc.retirar(300);
        assertEquals(-200, cc.getSaldo(), 0.001);
    }

    @Test
    public void retirarMasDelLimiteDeSobregiroFalla() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 10);
        assertThrows(IllegalArgumentException.class, () -> cc.retirar(700));
        assertEquals(100, cc.getSaldo(), 0.001);
    }

    @Test
    public void laComisionSeCobraUnaSolaVezPorSobregiro() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 10);
        cc.retirar(300);
        cc.cobrarComisiones();
        cc.cobrarComisiones();
        assertEquals(-210, cc.getSaldo(), 0.001);
        assertTrue(cc.isComisionAplicadaEnSobregiro());
    }

    @Test
    public void laComisionNuncaLlevaElSaldoMasAllaDelLimite() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 50);
        cc.retirar(600);
        cc.cobrarComisiones();
        assertEquals(-500, cc.getSaldo(), 0.001);
    }

    @Test
    public void unDepositoQueSaldaElSobregiroReiniciaLaComision() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 10);
        cc.retirar(300);
        cc.cobrarComisiones();
        cc.depositar(500);
        assertFalse(cc.isComisionAplicadaEnSobregiro());
        assertEquals(290, cc.getSaldo(), 0.001);
    }

    @Test
    public void losMontosNoFinitosSeRechazan() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), 100, 500, 10);
        assertThrows(IllegalArgumentException.class, () -> cc.depositar(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> cc.depositar(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> cc.retirar(Double.NaN));
    }

    @Test
    public void elConstructorDeCargaAceptaUnSaldoNegativoDentroDelLimite() {
        CuentaCorriente cc = new CuentaCorriente("CC-1", crearAsociado(), -210, 500, 10, true);
        assertEquals(-210, cc.getSaldo(), 0.001);
        assertTrue(cc.isComisionAplicadaEnSobregiro());
        assertThrows(IllegalArgumentException.class,
                () -> new CuentaCorriente("CC-2", crearAsociado(), -900, 500, 10, false));
    }
}
