package datos;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import logica.Cooperativa;
import logica.InteresSimple;
import logica.InteresCompuesto;
import modelo.Asociado;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Prestamo;
import modelo.Sucursal;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de la clase GestorPersistencia. Usan una carpeta temporal para no
 * modificar los datos reales.
 */
public class GestorPersistenciaTest {

    @Rule
    public TemporaryFolder temporal = new TemporaryFolder();

    private GestorPersistencia gestor;

    @Before
    public void prepararCarpeta() {
        gestor = GestorPersistencia.getInstancia();
        gestor.usarCarpeta(temporal.getRoot().getPath());
    }

    @After
    public void restaurarCarpeta() {
        gestor.usarCarpeta("datos");
    }

    private Cooperativa crearConAsociado() {
        Cooperativa c = new Cooperativa("CoopeTica R.L.");
        c.registrarSucursal(new Sucursal("S01", "Centro"));
        c.registrarAsociado(new Asociado("1-1111-1111", "Ana Mora", "A001", c.buscarSucursal("S01")));
        return c;
    }

    private void escribirArchivo(String nombre, String contenido) throws IOException {
        Files.writeString(new File(temporal.getRoot(), nombre).toPath(), contenido);
    }

    @Test
    public void guardarYCargarConservaLosDatos() throws IOException {
        Cooperativa c = crearConAsociado();
        c.depositarAporte("1-1111-1111", 2500);

        gestor.guardarTodo(c);
        Cooperativa cargada = gestor.cargarTodo();

        assertEquals(1, cargada.listarSucursales().size());
        assertEquals("Ana Mora", cargada.buscarAsociado("1-1111-1111").getNombre());
        assertEquals(2500, cargada.buscarAsociado("1-1111-1111").getSaldoAportes(), 0.001);
    }

    @Test
    public void cargarSinArchivosCreaLosArchivosYDevuelveCooperativaVacia() throws IOException {
        Cooperativa cargada = gestor.cargarTodo();
        assertTrue(cargada.listarSucursales().isEmpty());
        for (String nombre : new String[]{"sucursales.txt", "asociados.txt", "cuentas.txt",
            "prestamos.txt", "cuotas.txt"}) {
            assertTrue(nombre, new File(temporal.getRoot(), nombre).exists());
        }
    }

    @Test
    public void saldoInvalidoEnElArchivoLanzaExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;abc\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }

    @Test
    public void nombreConPuntoYComaNoSeGuarda() {
        Cooperativa c = new Cooperativa("CoopeTica R.L.");
        c.registrarSucursal(new Sucursal("S01", "Centro;Norte"));
        assertThrows(IllegalArgumentException.class, () -> gestor.guardarTodo(c));
    }

    @Test
    public void guardarYCargarConservaLasCuentasIncluyendoElSobregiro() throws IOException {
        Cooperativa c = crearConAsociado();
        Asociado a = c.buscarAsociado("1-1111-1111");
        c.registrarCuenta("1-1111-1111", new CuentaAhorro("AH-1", a, 5000, 0.04, 100));
        CuentaCorriente corriente = new CuentaCorriente("CC-1", a, 100, 500, 10);
        c.registrarCuenta("1-1111-1111", corriente);
        corriente.retirar(300);
        corriente.cobrarComisiones();

        gestor.guardarTodo(c);
        Cooperativa cargada = gestor.cargarTodo();

        Asociado cargado = cargada.buscarAsociado("1-1111-1111");
        assertEquals(2, cargado.getCuentas().size());
        CuentaAhorro ahorro = null;
        CuentaCorriente cc = null;
        for (Cuenta cuenta : cargado.getCuentas()) {
            if (cuenta instanceof CuentaAhorro) {
                ahorro = (CuentaAhorro) cuenta;
            } else {
                cc = (CuentaCorriente) cuenta;
            }
        }
        assertEquals(5000, ahorro.getSaldo(), 0.001);
        assertEquals(0.04, ahorro.getTasaInteresAnual(), 0.0001);
        assertEquals(-210, cc.getSaldo(), 0.001);
        assertEquals(500, cc.getLimiteSobregiro(), 0.001);
        assertTrue(cc.isComisionAplicadaEnSobregiro());
    }

    @Test
    public void guardarYCargarConservaElPrestamoYSusCuotas() throws IOException {
        Cooperativa c = crearConAsociado();
        Prestamo p = new Prestamo(1, 120000, 0.12, 6, 120000);
        c.asignarPrestamo("1-1111-1111", p);
        p.generarCuotas(LocalDate.of(2026, 12, 1));
        p.marcarCuotaPagada(1);
        p.marcarCuotaPagada(2);

        gestor.guardarTodo(c);
        Cooperativa cargada = gestor.cargarTodo();

        Prestamo leido = cargada.buscarAsociado("1-1111-1111").getPrestamos().get(0);
        assertEquals(Prestamo.Estado.ACTIVO, leido.getEstado());
        assertEquals(p.getSaldoPendiente(), leido.getSaldoPendiente(), 0.001);
        assertEquals(6, leido.getCuotas().size());
        assertTrue(leido.getCuotas().get(1).isPagada());
        assertFalse(leido.getCuotas().get(2).isPagada());
        assertEquals(LocalDate.of(2027, 1, 1), leido.getCuotas().get(1).getFechaVencimiento());
        assertTrue(cargada.buscarAsociado("1-1111-1111").tienePrestamoActivo());
    }

    @Test
    public void unPrestamoAnuladoNoImpideCargarUnoActivo() throws IOException {
        Cooperativa c = crearConAsociado();
        Prestamo anulado = new Prestamo(1, 50000, 0.1, 5, 50000);
        c.asignarPrestamo("1-1111-1111", anulado);
        anulado.anular();
        c.asignarPrestamo("1-1111-1111", new Prestamo(2, 80000, 0.1, 8, 80000));

        gestor.guardarTodo(c);
        Cooperativa cargada = gestor.cargarTodo();

        assertEquals(2, cargada.buscarAsociado("1-1111-1111").getPrestamos().size());
        assertTrue(cargada.buscarAsociado("1-1111-1111").tienePrestamoActivo());
    }

    @Test
    public void dosPrestamosActivosEnElArchivoLanzanExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;0.0\n");
        escribirArchivo("prestamos.txt",
                "1;1-1111-1111;1000.0;0.1;5;1000.0;ACTIVO\n2;1-1111-1111;2000.0;0.1;5;2000.0;ACTIVO\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }

    @Test
    public void tipoDeCuentaDesconocidoLanzaExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;0.0\n");
        escribirArchivo("cuentas.txt", "PLAZO;P-1;1-1111-1111;100.0;0.1;0.0\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }

    @Test
    public void cuotasDeUnPrestamoInexistenteLanzanExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;0.0\n");
        escribirArchivo("cuotas.txt", "1-1111-1111;9;1;100.0;2026-12-01;false\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }

    @Test
    public void unSaldoInfinitoEnElArchivoLanzaExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;Infinity\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }

    @Test
    public void guardarYCargarConservaLaPoliticaDeInteres() throws IOException {
        Cooperativa c = crearConAsociado();
        c.asignarPrestamo("1-1111-1111", new Prestamo(1, 120000, 12, 6, 120000, new InteresCompuesto()));

        gestor.guardarTodo(c);
        Cooperativa cargada = gestor.cargarTodo();

        Prestamo leido = cargada.buscarAsociado("1-1111-1111").getPrestamos().get(0);
        assertTrue(leido.getPoliticaInteres() instanceof InteresCompuesto);
        assertEquals(12, leido.getTasaInteres(), 0.001);
    }

    @Test
    public void unPrestamoSinPoliticaEnElArchivoSeCargaConInteresSimple() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;0.0\n");
        escribirArchivo("prestamos.txt", "1;1-1111-1111;1000.0;10.0;5;1000.0;ACTIVO\n");

        Cooperativa cargada = gestor.cargarTodo();

        Prestamo leido = cargada.buscarAsociado("1-1111-1111").getPrestamos().get(0);
        assertTrue(leido.getPoliticaInteres() instanceof InteresSimple);
    }

    @Test
    public void unaPoliticaDesconocidaEnElArchivoLanzaExcepcion() throws IOException {
        escribirArchivo("sucursales.txt", "S01;Centro\n");
        escribirArchivo("asociados.txt", "1-1111-1111;Ana Mora;A001;S01;0.0\n");
        escribirArchivo("prestamos.txt", "1;1-1111-1111;1000.0;10.0;5;1000.0;ACTIVO;FRANCES\n");
        assertThrows(IOException.class, () -> gestor.cargarTodo());
    }
}
