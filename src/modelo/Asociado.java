package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa un asociado de CoopeTica.
 *
 * La cédula y el número de asociado no cambian una vez creado el registro.
 */
public class Asociado {

    private final String cedula;
    private String nombre;
    private final String numeroAsociado;
    private final Sucursal sucursal;
    private double saldoAportes;
    private final List<Cuenta> cuentas;
    private final List<Prestamo> prestamos;

    /**
     * Crea un asociado nuevo con saldo de aportes en cero.
     *
     * @param cedula cédula del asociado; no puede estar vacía
     * @param nombre nombre completo; no puede estar vacío
     * @param numeroAsociado número de asociado; no puede estar vacío
     * @param sucursal sucursal a la que pertenece; no puede ser nula
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Asociado(String cedula, String nombre, String numeroAsociado, Sucursal sucursal) {
        this(cedula, nombre, numeroAsociado, sucursal, 0);
    }

    /**
     * Crea un asociado con un saldo de aportes inicial. Se usa al cargar
     * los datos guardados en archivo.
     *
     * @param cedula cédula del asociado; no puede estar vacía
     * @param nombre nombre completo; no puede estar vacío
     * @param numeroAsociado número de asociado; no puede estar vacío
     * @param sucursal sucursal a la que pertenece; no puede ser nula
     * @param saldoAportes saldo inicial; no puede ser negativo ni NaN/infinito
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Asociado(String cedula, String nombre, String numeroAsociado,
                    Sucursal sucursal, double saldoAportes) {
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cédula es obligatoria.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (numeroAsociado == null || numeroAsociado.isBlank()) {
            throw new IllegalArgumentException("El número de asociado es obligatorio.");
        }
        if (sucursal == null) {
            throw new IllegalArgumentException("La sucursal es obligatoria.");
        }
        if (!Double.isFinite(saldoAportes) || saldoAportes < 0) {
            throw new IllegalArgumentException("El saldo no es válido o no puede ser negativo.");
        }
        this.cedula = cedula.trim();
        this.nombre = nombre.trim();
        this.numeroAsociado = numeroAsociado.trim();
        this.sucursal = sucursal;
        this.saldoAportes = saldoAportes;
        this.cuentas = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    /**
     * Asocia una cuenta al asociado evitando duplicados.
     *
     * @param cuenta cuenta a agregar
     */
    public void agregarCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula.");
        }
        if (!cuentas.contains(cuenta)) {
            cuentas.add(cuenta);
        }
    }

    /**
     * Obtiene las cuentas asociadas a este asociado.
     *
     * @return lista no modificable de cuentas
     */
    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    /**
     * Registra un préstamo al asociado validando que no tenga otro préstamo ACTIVO.
     *
     * @param prestamo préstamo a agregar
     * @throws IllegalStateException si ya existe un préstamo ACTIVO
     */
    public void agregarPrestamo(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo.");
        }
        if (prestamo.estaActivo() && tienePrestamoActivo()) {
            throw new IllegalStateException("El asociado ya tiene un préstamo ACTIVO.");
        }
        if (!prestamos.contains(prestamo)) {
            prestamos.add(prestamo);
        }
    }

    /**
     * Indica si el asociado tiene algún préstamo en estado ACTIVO.
     *
     * @return {@code true} si tiene un préstamo activo
     */
    public boolean tienePrestamoActivo() {
        for (Prestamo p : prestamos) {
            if (p.estaActivo()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene los préstamos registrados del asociado.
     *
     * @return lista no modificable de préstamos
     */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }

    /**
     * Obtiene la cédula.
     *
     * @return la cédula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Obtiene el nombre.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre del asociado.
     *
     * @param nombre nuevo nombre; no puede estar vacío
     * @throws IllegalArgumentException si el nombre está vacío
     */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    /**
     * Obtiene el número de asociado.
     *
     * @return el número de asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Obtiene la sucursal del asociado.
     *
     * @return la sucursal
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Obtiene el saldo de aportes.
     *
     * @return el saldo de aportes
     */
    public double getSaldoAportes() {
        return saldoAportes;
    }

    /**
     * Deposita un aporte.
     *
     * @param monto monto a depositar; debe ser positivo y finito
     * @throws IllegalArgumentException si el monto es cero, negativo, NaN o infinito
     */
    public void depositarAporte(double monto) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser un número finito positivo.");
        }
        saldoAportes += monto;
    }

    /**
     * Retira un aporte.
     *
     * @param monto monto a retirar; debe ser positivo, finito y no mayor al saldo
     * @throws IllegalArgumentException si el monto es cero, negativo, NaN, infinito o
     * mayor al saldo de aportes
     */
    public void retirarAporte(double monto) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser un número finito positivo.");
        }
        if (monto > saldoAportes) {
            throw new IllegalArgumentException("El saldo de aportes es insuficiente.");
        }
        saldoAportes -= monto;
    }

    /**
     * Dos asociados son iguales si tienen la misma cédula.
     *
     * @param o objeto a comparar
     * @return true si es un asociado con la misma cédula
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Asociado)) {
            return false;
        }
        Asociado otro = (Asociado) o;
        return cedula.equals(otro.cedula);
    }

    /**
     * Calcula el código hash a partir de la cédula, de forma coherente
     * con {@code equals}.
     *
     * @return el código hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    /**
     * Devuelve una descripción del asociado.
     *
     * @return texto con cédula, nombre, número, sucursal y saldo
     */
    @Override
    public String toString() {
        return cedula + " - " + nombre + " (" + numeroAsociado + ") - "
                + sucursal.getNombre() + " - aportes: " + saldoAportes;
    }
}