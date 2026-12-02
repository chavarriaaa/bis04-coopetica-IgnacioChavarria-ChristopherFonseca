package modelo;

/**
 * Representa una cuenta corriente asociada a un {@link Asociado},
 * con límite de sobregiro y comisión por sobregiro.
 */
public class CuentaCorriente extends Cuenta {

    private final double limiteSobregiro;
    private final double comisionSobregiro;
    private boolean comisionAplicadaEnSobregiro;

    /**
     * Crea una cuenta corriente validando su límite y comisión de sobregiro.
     *
     * @param numeroCuenta identificador único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo inicial de la cuenta
     * @param limiteSobregiro monto máximo permitido de sobregiro (finito y no negativo)
     * @param comisionSobregiro comisión aplicada cuando el saldo está en sobregiro (finita y no negativa)
     * @throws IllegalArgumentException si algún parámetro es inválido o no es finito
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double saldoInicial,
                           double limiteSobregiro, double comisionSobregiro) {
        super(numeroCuenta, titular, saldoInicial);
        if (!Double.isFinite(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro debe ser finito y no negativo.");
        }
        if (!Double.isFinite(comisionSobregiro) || comisionSobregiro < 0) {
            throw new IllegalArgumentException("La comisión por sobregiro debe ser finita y no negativa.");
        }
        this.limiteSobregiro = limiteSobregiro;
        this.comisionSobregiro = comisionSobregiro;
        this.comisionAplicadaEnSobregiro = false;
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
     * Obtiene el límite de sobregiro de la cuenta corriente.
     *
     * @return límite de sobregiro
     */
    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    /**
     * Obtiene la comisión por sobregiro de la cuenta corriente.
     *
     * @return comisión por sobregiro
     */
    public double getComisionSobregiro() {
        return comisionSobregiro;
    }

    /**
     * Indica si ya se cobró la comisión por el sobregiro actual.
     *
     * @return {@code true} si ya se aplicó la comisión, {@code false} en caso contrario
     */
    public boolean isComisionAplicadaEnSobregiro() {
        return comisionAplicadaEnSobregiro;
    }

    @Override
    protected double saldoMinimoPermitido() {
        return -limiteSobregiro;
    }

    /**
     * Retira un monto positivo permitiendo usar hasta el límite de sobregiro.
     *
     * @param monto monto a retirar
     * @throws IllegalArgumentException si el monto no es positivo o supera saldo + límite de sobregiro
     */
    @Override
    public void retirar(double monto) {
        validarMontoPositivo(monto, "retirar");
        double disponibleTotal = getSaldo() + limiteSobregiro;
        if (!Double.isFinite(disponibleTotal) || monto > disponibleTotal) {
            throw new IllegalArgumentException("El monto excede el saldo disponible y el límite de sobregiro.");
        }
        setSaldo(getSaldo() - monto);
        if (getSaldo() >= 0) {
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

    /**
     * Cobra la comisión por sobregiro si el saldo actual es menor que cero.
     */
    @Override
    public void cobrarComisiones() {
        if (getSaldo() < 0 && !comisionAplicadaEnSobregiro) {
            setSaldo(getSaldo() - comisionSobregiro);
            comisionAplicadaEnSobregiro = true;
        }
    }

    @Override
    public String toString() {
        return "CuentaCorriente{" +
                "numeroCuenta='" + getNumeroCuenta() + '\'' +
                ", titular=" + getTitular().getCedula() +
                ", saldo=" + getSaldo() +
                ", limiteSobregiro=" + limiteSobregiro +
                ", comisionSobregiro=" + comisionSobregiro +
                '}';
    }
}