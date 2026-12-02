package modelo;

/**
 * Representa una cuenta corriente asociada a un {@link Asociado}, con límite de
 * sobregiro y comisión por sobregiro.
 */
public class CuentaCorriente extends Cuenta {

    private final double limiteSobregiro;
    private final double comisionSobregiro;
    private boolean comisionAplicadaEnSobregiro;

    /**
     * Crea una cuenta corriente con límite y comisión de sobregiro.
     *
     *
     * @param numeroCuenta identificador único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo inicial de la cuenta
     * @param limiteSobregiro monto máximo permitido de sobregiro (finito y no negativo)
     * @param comisionSobregiro comisión aplicada por sobregiro (finita y no negativa)
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double saldoInicial,
            double limiteSobregiro, double comisionSobregiro) {
        super(numeroCuenta, titular, saldoInicial);
        if (!Double.isFinite(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro debe ser un número finito y no negativo.");
        }
        if (!Double.isFinite(comisionSobregiro) || comisionSobregiro < 0) {
            throw new IllegalArgumentException("La comisión por sobregiro debe ser un número finito y no negativa.");
        }
        this.limiteSobregiro = limiteSobregiro;
        this.comisionSobregiro = comisionSobregiro;
        this.comisionAplicadaEnSobregiro = comisionAplicadaEnSobregiro;
        setSaldo(saldo);
    }

    public boolean isComisionAplicadaEnSobregiro() {
        return comisionAplicadaEnSobregiro;
    }

    /**
     * Reconstruye una cuenta corriente con un estado específico de comisión
     * aplicada en sobregiro.
     *
     * @param numeroCuenta identificador único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldo saldo actual de la cuenta
     * @param limiteSobregiro monto máximo permitido de sobregiro (no
     * negativo)
     * @param comisionSobregiro comisión aplicada cuando el saldo está en
     * sobregiro (no negativa)
     * @param comisionAplicadaEnSobregiro indica si ya se cobró la comisión por
     * sobregiro
     * @throws IllegalArgumentException si algún parámetro es inválido
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double saldo,
            double limiteSobregiro, double comisionSobregiro,
            boolean comisionAplicadaEnSobregiro) {
        super(numeroCuenta, titular, 0.0);
        validarParametrosSobregiro(limiteSobregiro, comisionSobregiro);
        if (Double.isNaN(saldo) || Double.isInfinite(saldo) || saldo < -limiteSobregiro) {
            throw new IllegalArgumentException("El saldo no es válido o excede el límite de sobregiro.");
        }
        this.limiteSobregiro = limiteSobregiro;
        this.comisionSobregiro = comisionSobregiro;
        this.comisionAplicadaEnSobregiro = comisionAplicadaEnSobregiro;
        setSaldo(saldo);
    }

    private void validarParametrosSobregiro(double limiteSobregiro, double comisionSobregiro) {
        if (Double.isNaN(limiteSobregiro) || Double.isInfinite(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro no es válido o es negativo.");
        }
        if (Double.isNaN(comisionSobregiro) || Double.isInfinite(comisionSobregiro) || comisionSobregiro < 0) {
            throw new IllegalArgumentException("La comisión por sobregiro no es válida o es negativa.");
        }
    }

    /**
     * Crea una cuenta corriente cargando un estado previo (por ejemplo, desde persistencia).
     *
     * @param numeroCuenta identificador único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldo saldo actual de la cuenta
     * @param limiteSobregiro monto máximo permitido de sobregiro (finito y no negativo)
     * @param comisionSobregiro comisión por sobregiro (finita y no negativa)
     * @param comisionAplicadaEnSobregiro indica si ya se aplicó la comisión en el sobregiro actual
     * @throws IllegalArgumentException si algún parámetro es inválido o el saldo excede el límite permitido
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double saldo,
                           double limiteSobregiro, double comisionSobregiro,
                           boolean comisionAplicadaEnSobregiro) {
        super(numeroCuenta, titular, 0.0);
        if (!Double.isFinite(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro debe ser finito y no negativo.");
        }
        if (!Double.isFinite(comisionSobregiro) || comisionSobregiro < 0) {
            throw new IllegalArgumentException("La comisión por sobregiro debe ser finita y no negativa.");
        }
        if (!Double.isFinite(saldo) || saldo < -limiteSobregiro) {
            throw new IllegalArgumentException("El saldo no es válido o excede el límite de sobregiro.");
        }
        this.limiteSobregiro = limiteSobregiro;
        this.comisionSobregiro = comisionSobregiro;
        this.comisionAplicadaEnSobregiro = comisionAplicadaEnSobregiro;
        setSaldo(saldo);
    }

    /**
     * Obtiene el límite de sobregiro configurado.
     *
     * @return límite de sobregiro
     */
    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    /**
     * Obtiene la comisión por sobregiro configurada.
     *
     * @return comisión por sobregiro
     */
    public double getComisionSobregiro() {
        return comisionSobregiro;
    }

    /**
     * Indica si ya se aplicó la comisión por sobregiro en el ciclo actual.
     *
     * @return {@code true} si ya se aplicó la comisión
     */
    public boolean isComisionAplicadaEnSobregiro() {
        return comisionAplicadaEnSobregiro;
    }

    @Override
    protected double saldoMinimoPermitido() {
        return -limiteSobregiro;
    }

    @Override
    public void retirar(double monto) {
        validarMontoPositivo(monto, "retirar");
        double nuevoSaldo = getSaldo() - monto;
        if (nuevoSaldo < saldoMinimoPermitido()) {
            throw new IllegalArgumentException("Saldo insuficiente considerando el límite de sobregiro.");
        }
        setSaldo(nuevoSaldo);
        if (nuevoSaldo >= 0) {
            comisionAplicadaEnSobregiro = false;
        }
    }

    @Override
    public void depositar(double monto) {
        super.depositar(monto);
        if (getSaldo() >= 0) {
            comisionAplicadaEnSobregiro = false;
        }
    }

    @Override
    public void cobrarComisiones() {
        if (getSaldo() < 0 && !comisionAplicadaEnSobregiro && comisionSobregiro > 0) {
            double saldoConComision = getSaldo() - comisionSobregiro;
            if (saldoConComision < saldoMinimoPermitido()) {
                setSaldo(saldoMinimoPermitido());
            } else {
                setSaldo(saldoConComision);
            }
            comisionAplicadaEnSobregiro = true;
        }
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " [CORRIENTE | Límite sobregiro: %.2f | Comisión: %.2f]",
                limiteSobregiro, comisionSobregiro);
    }
}
