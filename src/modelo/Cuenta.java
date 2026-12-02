package modelo;

import java.util.Objects;

/**
 * Representa una cuenta bancaria abstracta asociada a un {@link Asociado}.
 */
public abstract class Cuenta {

    private final String numeroCuenta;
    private final Asociado titular;
    private double saldo;

    /**
     * Crea una cuenta con número, titular y saldo inicial validados.
     *
     * @param numeroCuenta identificador único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo inicial de la cuenta (finito y no negativo)
     * @throws IllegalArgumentException si los datos son inválidos o el saldo es negativo
     */
    public Cuenta(String numeroCuenta, Asociado titular, double saldoInicial) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException("El número de cuenta es obligatorio.");
        }
        if (titular == null) {
            throw new IllegalArgumentException("El titular de la cuenta es obligatorio.");
        }
        if (!Double.isFinite(saldoInicial) || saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial debe ser un número finito y no negativo.");
        }
        this.numeroCuenta = numeroCuenta.trim();
        this.titular = titular;
        this.saldo = saldoInicial;
    }

    /**
     * Obtiene el número de cuenta.
     *
     * @return número de cuenta
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /**
     * Obtiene el asociado titular de la cuenta.
     *
     * @return asociado titular
     */
    public Asociado getTitular() {
        return titular;
    }

    /**
     * Consulta el saldo actual de la cuenta.
     *
     * @return saldo disponible
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Saldo mínimo permitido al retirar en esta cuenta (0 por defecto).
     *
     * @return saldo mínimo permitido
     */
    protected double saldoMinimoPermitido() {
        return 0.0;
    }

    /**
     * Actualiza el saldo interno desde las subclases.
     *
     * @param nuevoSaldo nuevo saldo a asignar
     */
    protected void setSaldo(double nuevoSaldo) {
        if (!Double.isFinite(nuevoSaldo)) {
            throw new IllegalArgumentException("El saldo debe ser un número finito.");
        }
        this.saldo = nuevoSaldo;
    }

    /**
     * Deposita un monto positivo en la cuenta.
     *
     * @param monto monto a depositar (finito y mayor que cero)
     * @throws IllegalArgumentException si el monto es inválido o menor o igual a cero
     */
    public void depositar(double monto) {
        validarMontoPositivo(monto, "depositar");
        this.saldo += monto;
    }

    /**
     * Retira un monto de la cuenta si respeta el saldo mínimo permitido.
     *
     * @param monto monto a retirar (finito y mayor que cero)
     * @throws IllegalArgumentException si el monto no es positivo o supera el límite permitido
     */
    public void retirar(double monto) {
        validarMontoPositivo(monto, "retirar");
        double nuevoSaldo = this.saldo - monto;
        if (nuevoSaldo < saldoMinimoPermitido()) {
            throw new IllegalArgumentException("Saldo insuficiente para el retiro.");
        }
        this.saldo = nuevoSaldo;
    }

    /**
     * Aplica las comisiones correspondientes según el tipo de cuenta.
     */
    public abstract void cobrarComisiones();

    /**
     * Valida que un monto sea finito y estrictamente mayor que cero.
     *
     * @param monto monto a validar
     * @param operacion nombre de la operación
     * @throws IllegalArgumentException si el monto es inválido o menor o igual a cero
     */
    protected void validarMontoPositivo(double monto, String operacion) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto para " + operacion + " debe ser finito y mayor que cero.");
        }
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "numeroCuenta='" + numeroCuenta + '\'' +
                ", titular=" + titular.getCedula() +
                ", saldo=" + saldo +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cuenta cuenta)) return false;
        return Objects.equals(numeroCuenta, cuenta.numeroCuenta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroCuenta);
    }
}