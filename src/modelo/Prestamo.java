package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un préstamo otorgado dentro de CoopeTica junto con su plan de cuotas.
 */
public class Prestamo {

    public enum Estado {
        ACTIVO,
        PAGADO,
        ANULADO
    }

    private int numero;
    private double monto;
    private double tasaInteres;
    private int plazoMeses;
    private double saldoPendiente;
    private Estado estado;
    private List<Cuota> cuotas;

    public Prestamo() {
        this.estado = Estado.ACTIVO;
        this.cuotas = new ArrayList<>();
    }

    public Prestamo(int numero, double monto, double tasaInteres, int plazoMeses, double saldoPendiente) {
        setNumero(numero);
        setMonto(monto);
        setTasaInteres(tasaInteres);
        setPlazoMeses(plazoMeses);
        setSaldoPendiente(saldoPendiente);
        this.estado = Estado.ACTIVO;
        this.cuotas = new ArrayList<>();
    }

    public void generarCuotas(LocalDate fechaPrimeraCuota) {
        if (this.estado != Estado.ACTIVO) {
            throw new IllegalStateException("Solo se pueden generar cuotas en un préstamo ACTIVO.");
        }
        if (fechaPrimeraCuota == null) {
            throw new IllegalArgumentException("La fecha de la primera cuota es obligatoria.");
        }
        if (!this.cuotas.isEmpty()) {
            throw new IllegalStateException("Las cuotas ya fueron generadas.");
        }

        double base = this.saldoPendiente > 0 ? this.saldoPendiente : this.monto;
        double total = base * (1.0 + this.tasaInteres);
        double montoCuota = Math.round((total / this.plazoMeses) * 100.0) / 100.0;

        for (int i = 1; i <= this.plazoMeses; i++) {
            LocalDate vence = fechaPrimeraCuota.plusMonths(i - 1L);
            this.cuotas.add(new Cuota(i, montoCuota, vence, false));
        }

        this.saldoPendiente = Math.round((montoCuota * this.plazoMeses) * 100.0) / 100.0;
    }

    public void marcarCuotaPagada(int numeroCuota) {
        if (this.estado != Estado.ACTIVO) {
            throw new IllegalStateException("El préstamo no está ACTIVO.");
        }

        for (Cuota cuota : this.cuotas) {
            if (cuota.getNumero() == numeroCuota) {
                cuota.marcarPagada();
                this.saldoPendiente = Math.max(0.0,
                        Math.round((this.saldoPendiente - cuota.getMonto()) * 100.0) / 100.0);

                if (this.saldoPendiente == 0.0) {
                    this.estado = Estado.PAGADO;
                }
                return;
            }
        }

        throw new IllegalArgumentException("No se encontró la cuota #" + numeroCuota + ".");
    }

    public void anular() {
        if (this.estado == Estado.PAGADO) {
            throw new IllegalStateException("No se puede anular un préstamo ya pagado.");
        }
        if (this.estado == Estado.ANULADO) {
            throw new IllegalStateException("El préstamo ya está anulado.");
        }
        for (Cuota cuota : this.cuotas) {
            if (cuota.isPagada()) {
                throw new IllegalStateException("No se puede anular un préstamo con cuotas pagadas.");
            }
        }
        this.estado = Estado.ANULADO;
        this.saldoPendiente = 0.0;
    }

    public boolean estaActivo() {
        return this.estado == Estado.ACTIVO;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de préstamo debe ser mayor que cero.");
        }
        this.numero = numero;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        this.monto = monto;
    }

    public double getTasaInteres() {
        return tasaInteres;
    }

    public void setTasaInteres(double tasaInteres) {
        if (tasaInteres < 0) {
            throw new IllegalArgumentException("La tasa de interés no puede ser negativa.");
        }
        this.tasaInteres = tasaInteres;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(int plazoMeses) {
        if (plazoMeses <= 0) {
            throw new IllegalArgumentException("El plazo en meses debe ser mayor que cero.");
        }
        this.plazoMeses = plazoMeses;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        if (saldoPendiente < 0) {
            throw new IllegalArgumentException("El saldo pendiente no puede ser negativo.");
        }
        this.saldoPendiente = saldoPendiente;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public List<Cuota> getCuotas() {
        return Collections.unmodifiableList(cuotas);
    }

    public void setCuotas(List<Cuota> cuotas) {
        if (cuotas == null) {
            throw new IllegalArgumentException("La lista de cuotas no puede ser nula.");
        }
        this.cuotas = new ArrayList<>(cuotas);
    }

    @Override
    public String toString() {
        return "Prestamo{"
                + "numero=" + numero
                + ", monto=" + monto
                + ", tasaInteres=" + tasaInteres
                + ", plazoMeses=" + plazoMeses
                + ", saldoPendiente=" + saldoPendiente
                + ", estado=" + estado
                + ", cuotas=" + cuotas
                + '}';
    }
}