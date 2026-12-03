package datos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import logica.Cooperativa;
import logica.InteresCompuesto;
import logica.InteresSimple;
import logica.PoliticaInteres;
import modelo.Asociado;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Cuota;
import modelo.Prestamo;
import modelo.Sucursal;

/**
 * Guarda y carga la información de la cooperativa en archivos de texto. Es un
 * Singleton: existe una única instancia en todo el programa.
 *
 * <p>
 * Formato de los archivos (una línea por registro, campos separados por
 * ';'):</p>
 * <ul>
 * <li>{@code sucursales.txt}: codigo;nombre</li>
 * <li>{@code asociados.txt}:
 * cedula;nombre;numeroAsociado;codigoSucursal;saldoAportes</li>
 * <li>{@code cuentas.txt}, ahorro:
 * AHORRO;numeroCuenta;cedula;saldo;tasaInteresAnual;comisionMensual</li>
 * <li>{@code cuentas.txt}, corriente:
 * CORRIENTE;numeroCuenta;cedula;saldo;limiteSobregiro;comisionSobregiro;comisionAplicada</li>
 * <li>{@code prestamos.txt}:
 * numero;cedula;monto;tasaInteres;plazoMeses;saldoPendiente;estado;politica
 * (SIMPLE o COMPUESTO)</li>
 * <li>{@code cuotas.txt}:
 * cedula;numeroPrestamo;numeroCuota;monto;fechaVencimiento;pagada</li>
 * </ul>
 * <p>
 * Las fechas usan el formato aaaa-mm-dd. El orden de carga es sucursales,
 * asociados, cuentas, cuotas y préstamos, porque cada dato depende del
 * anterior.</p>
 */
public class GestorPersistencia {

    private static final String SEPARADOR = ";";
    private static final String NOMBRE_COOPERATIVA = "CoopeTica R.L.";
    private static final String ARCHIVO_SUCURSALES = "sucursales.txt";
    private static final String ARCHIVO_ASOCIADOS = "asociados.txt";
    private static final String ARCHIVO_CUENTAS = "cuentas.txt";
    private static final String ARCHIVO_PRESTAMOS = "prestamos.txt";
    private static final String ARCHIVO_CUOTAS = "cuotas.txt";
    private static final String TIPO_AHORRO = "AHORRO";
    private static final String TIPO_CORRIENTE = "CORRIENTE";
    private static final String POLITICA_SIMPLE = "SIMPLE";
    private static final String POLITICA_COMPUESTO = "COMPUESTO";

    private static GestorPersistencia instancia;

    private File carpeta;

    /**
     * Procesa una línea ya separada en campos.
     */
    @FunctionalInterface
    private interface ProcesadorLinea {

        void procesar(String[] campos, int numeroLinea) throws IOException;
    }

    private GestorPersistencia() {
        this.carpeta = new File("datos");
    }

    /**
     * Obtiene la única instancia del gestor.
     *
     * @return el gestor de persistencia
     */
    public static GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Cambia la carpeta donde se guardan los archivos. Se usa en las pruebas
     * para no tocar los datos reales.
     *
     * @param ruta ruta de la carpeta; no puede estar vacía
     * @throws IllegalArgumentException si la ruta está vacía
     */
    public void usarCarpeta(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException("La ruta es obligatoria.");
        }
        this.carpeta = new File(ruta);
    }

    /**
     * Verifica que existan la carpeta y los archivos de datos, y los crea si
     * faltan.
     *
     * @throws IOException si no se puede crear la carpeta o algún archivo
     */
    public void verificarArchivos() throws IOException {
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getPath());
        }
        crearSiNoExiste(new File(carpeta, ARCHIVO_SUCURSALES));
        crearSiNoExiste(new File(carpeta, ARCHIVO_ASOCIADOS));
        crearSiNoExiste(new File(carpeta, ARCHIVO_CUENTAS));
        crearSiNoExiste(new File(carpeta, ARCHIVO_PRESTAMOS));
        crearSiNoExiste(new File(carpeta, ARCHIVO_CUOTAS));
    }

    /**
     * Guarda sucursales, asociados, cuentas, préstamos y cuotas de la
     * cooperativa, reemplazando el contenido anterior de los archivos.
     *
     * @param c cooperativa a guardar; no puede ser nula
     * @throws IOException si ocurre un error al escribir los archivos
     * @throws IllegalArgumentException si la cooperativa es nula, si algún dato
     * contiene el carácter ';' o saltos de línea, o si hay una cuenta de un
     * tipo que no se puede guardar
     */
    public void guardarTodo(Cooperativa c) throws IOException {
        if (c == null) {
            throw new IllegalArgumentException("La cooperativa es obligatoria.");
        }
        // Primero se arma todo el contenido: si algún dato es inválido, falla
        // antes de tocar los archivos y no se pierden los datos anteriores.
        StringBuilder sucursales = new StringBuilder();
        for (Sucursal s : c.listarSucursales()) {
            sucursales.append(linea(s.getCodigo(), s.getNombre()));
        }
        StringBuilder asociados = new StringBuilder();
        StringBuilder cuentas = new StringBuilder();
        StringBuilder prestamos = new StringBuilder();
        StringBuilder cuotas = new StringBuilder();
        for (Asociado a : c.listarAsociados()) {
            asociados.append(linea(a.getCedula(), a.getNombre(), a.getNumeroAsociado(),
                    a.getSucursal().getCodigo(), String.valueOf(a.getSaldoAportes())));
            for (Cuenta cuenta : a.getCuentas()) {
                cuentas.append(lineaCuenta(a, cuenta));
            }
            for (Prestamo p : a.getPrestamos()) {
                prestamos.append(linea(String.valueOf(p.getNumero()), a.getCedula(),
                        String.valueOf(p.getMonto()), String.valueOf(p.getTasaInteres()),
                        String.valueOf(p.getPlazoMeses()), String.valueOf(p.getSaldoPendiente()),
                        p.getEstado().name(), nombrePolitica(p.getPoliticaInteres())));
                for (Cuota q : p.getCuotas()) {
                    cuotas.append(linea(a.getCedula(), String.valueOf(p.getNumero()),
                            String.valueOf(q.getNumero()), String.valueOf(q.getMonto()),
                            q.getFechaVencimiento().toString(), String.valueOf(q.isPagada())));
                }
            }
        }
        verificarArchivos();
        escribir(new File(carpeta, ARCHIVO_SUCURSALES), sucursales.toString());
        escribir(new File(carpeta, ARCHIVO_ASOCIADOS), asociados.toString());
        escribir(new File(carpeta, ARCHIVO_CUENTAS), cuentas.toString());
        escribir(new File(carpeta, ARCHIVO_PRESTAMOS), prestamos.toString());
        escribir(new File(carpeta, ARCHIVO_CUOTAS), cuotas.toString());
    }

    /**
     * Carga la cooperativa desde los archivos de datos. Si los archivos no
     * existen, los crea y devuelve una cooperativa vacía.
     *
     * @return la cooperativa con todos sus datos
     * @throws IOException si hay un error de lectura o alguna línea es
     * inválida; el mensaje indica el archivo y el número de línea
     */
    public Cooperativa cargarTodo() throws IOException {
        verificarArchivos();
        Cooperativa c = new Cooperativa(NOMBRE_COOPERATIVA);
        cargarSucursales(c);
        cargarAsociados(c);
        cargarCuentas(c);
        Map<String, List<Cuota>> cuotas = leerCuotas();
        cargarPrestamos(c, cuotas);
        if (!cuotas.isEmpty()) {
            String clave = cuotas.keySet().iterator().next();
            throw new IOException("Error en " + ARCHIVO_CUOTAS
                    + ": hay cuotas de un préstamo que no existe (asociado y número: "
                    + clave.replace(SEPARADOR, ", préstamo ") + ").");
        }
        return c;
    }

    private void cargarSucursales(Cooperativa c) throws IOException {
        leer(ARCHIVO_SUCURSALES, (campos, numero) -> {
            if (campos.length != 2) {
                throw errorEnLinea(ARCHIVO_SUCURSALES, numero, "se esperaban 2 campos", null);
            }
            try {
                c.registrarSucursal(new Sucursal(campos[0], campos[1]));
            } catch (IllegalArgumentException e) {
                throw errorEnLinea(ARCHIVO_SUCURSALES, numero, e.getMessage(), e);
            }
        });
    }

    private void cargarAsociados(Cooperativa c) throws IOException {
        leer(ARCHIVO_ASOCIADOS, (campos, numero) -> {
            if (campos.length != 5) {
                throw errorEnLinea(ARCHIVO_ASOCIADOS, numero, "se esperaban 5 campos", null);
            }
            Sucursal s = c.buscarSucursal(campos[3]);
            if (s == null) {
                throw errorEnLinea(ARCHIVO_ASOCIADOS, numero,
                        "la sucursal " + campos[3] + " no existe", null);
            }
            try {
                double saldo = leerNumero(campos[4]);
                c.registrarAsociado(new Asociado(campos[0], campos[1], campos[2], s, saldo));
            } catch (NumberFormatException e) {
                throw errorEnLinea(ARCHIVO_ASOCIADOS, numero, "el saldo no es un número", e);
            } catch (IllegalArgumentException e) {
                throw errorEnLinea(ARCHIVO_ASOCIADOS, numero, e.getMessage(), e);
            }
        });
    }

    private void cargarCuentas(Cooperativa c) throws IOException {
        leer(ARCHIVO_CUENTAS, (campos, numero) -> {
            String tipo = campos[0];
            int esperados;
            if (TIPO_AHORRO.equals(tipo)) {
                esperados = 6;
            } else if (TIPO_CORRIENTE.equals(tipo)) {
                esperados = 7;
            } else {
                throw errorEnLinea(ARCHIVO_CUENTAS, numero, "tipo de cuenta desconocido: " + tipo, null);
            }
            if (campos.length != esperados) {
                throw errorEnLinea(ARCHIVO_CUENTAS, numero,
                        "se esperaban " + esperados + " campos para una cuenta " + tipo, null);
            }
            Asociado titular = c.buscarAsociado(campos[2]);
            if (titular == null) {
                throw errorEnLinea(ARCHIVO_CUENTAS, numero,
                        "el asociado " + campos[2] + " no existe", null);
            }
            try {
                double saldo = leerNumero(campos[3]);
                Cuenta cuenta;
                if (TIPO_AHORRO.equals(tipo)) {
                    cuenta = new CuentaAhorro(campos[1], titular, saldo,
                            leerNumero(campos[4]), leerNumero(campos[5]));
                } else {
                    cuenta = new CuentaCorriente(campos[1], titular, saldo,
                            leerNumero(campos[4]), leerNumero(campos[5]), leerBooleano(campos[6]));
                }
                c.registrarCuenta(campos[2], cuenta);
            } catch (NumberFormatException e) {
                throw errorEnLinea(ARCHIVO_CUENTAS, numero, "un dato numérico o lógico no es válido", e);
            } catch (IllegalArgumentException e) {
                throw errorEnLinea(ARCHIVO_CUENTAS, numero, e.getMessage(), e);
            }
        });
    }

    private Map<String, List<Cuota>> leerCuotas() throws IOException {
        Map<String, List<Cuota>> porPrestamo = new HashMap<>();
        leer(ARCHIVO_CUOTAS, (campos, numero) -> {
            if (campos.length != 6) {
                throw errorEnLinea(ARCHIVO_CUOTAS, numero, "se esperaban 6 campos", null);
            }
            try {
                Cuota cuota = new Cuota(Integer.parseInt(campos[2]), leerNumero(campos[3]),
                        LocalDate.parse(campos[4]), leerBooleano(campos[5]));
                String clave = campos[0] + SEPARADOR + Integer.parseInt(campos[1]);
                porPrestamo.computeIfAbsent(clave, k -> new ArrayList<>()).add(cuota);
            } catch (NumberFormatException | DateTimeParseException e) {
                throw errorEnLinea(ARCHIVO_CUOTAS, numero, "un número o la fecha no es válido", e);
            } catch (IllegalArgumentException e) {
                throw errorEnLinea(ARCHIVO_CUOTAS, numero, e.getMessage(), e);
            }
        });
        return porPrestamo;
    }

    private void cargarPrestamos(Cooperativa c, Map<String, List<Cuota>> cuotas) throws IOException {
        leer(ARCHIVO_PRESTAMOS, (campos, numero) -> {
            if (campos.length != 7 && campos.length != 8) {
                throw errorEnLinea(ARCHIVO_PRESTAMOS, numero, "se esperaban 7 u 8 campos", null);
            }
            if (c.buscarAsociado(campos[1]) == null) {
                throw errorEnLinea(ARCHIVO_PRESTAMOS, numero,
                        "el asociado " + campos[1] + " no existe", null);
            }
            try {
                int numeroPrestamo = Integer.parseInt(campos[0]);
                Prestamo prestamo = new Prestamo(numeroPrestamo, leerNumero(campos[2]),
                        leerNumero(campos[3]), Integer.parseInt(campos[4]), leerNumero(campos[5]));
                if (campos.length == 8) {
                    prestamo.setPoliticaInteres(leerPolitica(campos[7]));
                }
                prestamo.setEstado(Prestamo.Estado.valueOf(campos[6]));
                List<Cuota> suyas = cuotas.remove(campos[1] + SEPARADOR + numeroPrestamo);
                if (suyas != null) {
                    prestamo.setCuotas(suyas);
                }
                c.asignarPrestamo(campos[1], prestamo);
            } catch (NumberFormatException e) {
                throw errorEnLinea(ARCHIVO_PRESTAMOS, numero, "un dato numérico no es válido", e);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw errorEnLinea(ARCHIVO_PRESTAMOS, numero, e.getMessage(), e);
            }
        });
    }

    private void leer(String nombreArchivo, ProcesadorLinea procesador) throws IOException {
        File archivo = new File(carpeta, nombreArchivo);
        try (BufferedReader lector
                = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            int numero = 0;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.isBlank()) {
                    continue;
                }
                procesador.procesar(linea.split(SEPARADOR, -1), numero);
            }
        }
    }

    private void escribir(File archivo, String contenido) throws IOException {
        try (BufferedWriter escritor
                = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            escritor.write(contenido);
        }
    }

    private void crearSiNoExiste(File archivo) throws IOException {
        if (!archivo.exists() && !archivo.createNewFile()) {
            throw new IOException("No se pudo crear el archivo " + archivo.getPath());
        }
    }

    private String lineaCuenta(Asociado titular, Cuenta cuenta) {
        if (cuenta instanceof CuentaAhorro) {
            CuentaAhorro ahorro = (CuentaAhorro) cuenta;
            return linea(TIPO_AHORRO, ahorro.getNumeroCuenta(), titular.getCedula(),
                    String.valueOf(ahorro.getSaldo()), String.valueOf(ahorro.getTasaInteresAnual()),
                    String.valueOf(ahorro.getComisionMensual()));
        }
        if (cuenta instanceof CuentaCorriente) {
            CuentaCorriente corriente = (CuentaCorriente) cuenta;
            return linea(TIPO_CORRIENTE, corriente.getNumeroCuenta(), titular.getCedula(),
                    String.valueOf(corriente.getSaldo()), String.valueOf(corriente.getLimiteSobregiro()),
                    String.valueOf(corriente.getComisionSobregiro()),
                    String.valueOf(corriente.isComisionAplicadaEnSobregiro()));
        }
        throw new IllegalArgumentException("No se puede guardar una cuenta de tipo "
                + cuenta.getClass().getSimpleName() + ".");
    }

    private String linea(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(texto(campos[i]));
        }
        return sb.append(System.lineSeparator()).toString();
    }

    private String texto(String valor) {
        if (valor.contains(SEPARADOR) || valor.contains("\n") || valor.contains("\r")) {
            throw new IllegalArgumentException(
                    "Los datos no pueden contener el carácter ';' ni saltos de línea.");
        }
        return valor;
    }

    private double leerNumero(String texto) {
        double valor = Double.parseDouble(texto);
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new NumberFormatException("El número no es finito: " + texto);
        }
        return valor;
    }

    private boolean leerBooleano(String texto) {
        if ("true".equals(texto)) {
            return true;
        }
        if ("false".equals(texto)) {
            return false;
        }
        throw new NumberFormatException("Se esperaba true o false: " + texto);
    }

    private String nombrePolitica(PoliticaInteres politica) {
        if (politica instanceof InteresCompuesto) {
            return POLITICA_COMPUESTO;
        }
        if (politica instanceof InteresSimple) {
            return POLITICA_SIMPLE;
        }
        throw new IllegalArgumentException("No se puede guardar una política de interés de tipo "
                + politica.getClass().getSimpleName() + ".");
    }

    private PoliticaInteres leerPolitica(String nombre) {
        if (POLITICA_SIMPLE.equals(nombre)) {
            return new InteresSimple();
        }
        if (POLITICA_COMPUESTO.equals(nombre)) {
            return new InteresCompuesto();
        }
        throw new IllegalArgumentException("política de interés desconocida: " + nombre);
    }

    private IOException errorEnLinea(String archivo, int numero, String detalle, Exception causa) {
        return new IOException("Error en " + archivo + ", línea " + numero + ": " + detalle, causa);
    }
}
