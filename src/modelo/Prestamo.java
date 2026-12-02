package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import logica.InteresSimple;
import logica.PoliticaInteres;

/**
 * Representa un préstamo otorgado dentro de CoopeTica junto con su plan de
 * cuotas y el control de su estado y saldo pendiente.
 */
public class Prestamo {

    /**
     * Estados posibles de un préstamo dentro del ciclo de vida de la
     * cooperativa.
     */
    public enum Estado {
        /** Préstamo vigente y disponible para gestión o pago de cuotas. */
        ACTIVO,
        /** Préstamo liquidado cuyo saldo pendiente llegó a cero. */
        PAGADO,
        /** Préstamo cancelado sin cuotas pagadas ni saldo vigente. */
        ANULADO
    }

    private int numero;
    private double monto;
    private double tasaInteres;
    private int plazoMeses;
    private double saldoPendiente;
    private Estado estado;
    private PoliticaInteres politicaInteres;
    private List<Cuota> cuotas;
    private PoliticaInteres politicaInteres;

    /**
     * Crea un préstamo vacío en estado {@link Estado#ACTIVO}, con política de
     * interés simple por defecto y sin cuotas generadas.
     */
    public Prestamo() {
        this.estado = Estado.ACTIVO;
        this.politicaInteres = new InteresSimple();
        this.cuotas = new ArrayList<>();
        this.politicaInteres = new InteresSimple();
    }

    /**
     * Crea un préstamo inicializando sus datos principales en estado
     * {@link Estado#ACTIVO} y política de interés simple por defecto.
     *
     * @param numero número identificador del préstamo (debe ser mayor que cero)
     * @param monto monto original del préstamo (finito y mayor que cero)
     * @param tasaInteres tasa de interés anual en porcentaje (finita y no negativa)
     * @param plazoMeses cantidad de cuotas mensuales del préstamo (mayor que cero)
     * @param saldoPendiente saldo pendiente inicial (finito y no negativo)
     */
    public Prestamo(int numero, double monto, double tasaInteres, int plazoMeses, double saldoPendiente) {
        this(numero, monto, tasaInteres, plazoMeses, saldoPendiente, new InteresSimple());
    }

    /**
     * Crea un préstamo inicializando sus datos principales y su política de
     * interés en estado {@link Estado#ACTIVO}.
     *
     * @param numero número identificador del préstamo (debe ser mayor que cero)
     * @param monto monto original del préstamo (finito y mayor que cero)
     * @param tasaInteres tasa de interés anual en porcentaje (finita y no negativa)
     * @param plazoMeses cantidad de cuotas mensuales del préstamo (mayor que cero)
     * @param saldoPendiente saldo pendiente inicial (finito y no negativo)
     * @param politicaInteres estrategia para calcular los intereses del préstamo
     */
    public Prestamo(int numero, double monto, double tasaInteres, int plazoMeses,
                    double saldoPendiente, PoliticaInteres politicaInteres) {
     * cálculo de interés en estado {@link Estado#ACTIVO}.
     *
     * @param numero número identificador del préstamo (debe ser mayor que cero)
     * @param monto monto original del préstamo (debe ser mayor que cero)
     * @param tasaInteres tasa de interés anual en porcentaje (no puede ser
     * negativa)
     * @param plazoMeses cantidad de cuotas mensuales del préstamo (mayor que
     * cero)
     * @param saldoPendiente saldo pendiente inicial (no puede ser negativo)
     * @param politicaInteres estrategia de cálculo de intereses (no nula)
     */
    public Prestamo(int numero, double monto, double tasaInteres, int plazoMeses, double saldoPendiente,
            PoliticaInteres politicaInteres) {
        setNumero(numero);
        setMonto(monto);
        setTasaInteres(tasaInteres);
        setPlazoMeses(plazoMeses);
        setSaldoPendiente(saldoPendiente);
        setPoliticaInteres(politicaInteres);
        this.estado = Estado.ACTIVO;
        this.cuotas = new ArrayList<>();
    }

    /**
     * Genera la lista de cuotas mensuales a partir de la fecha indicada y
     * actualiza el saldo pendiente total del préstamo usando la
     * {@link PoliticaInteres} configurada.
     *
     * @param fechaPrimeraCuota fecha de vencimiento de la primera cuota (no puede ser nula)
     * @throws IllegalStateException si el préstamo no está {@link Estado#ACTIVO}
     * o si las cuotas ya fueron generadas
     * @throws IllegalArgumentException si {@code fechaPrimeraCuota} es nula o el total no es válido
     */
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
        if (this.politicaInteres == null) {
            throw new IllegalArgumentException("La política de interés no puede ser nula.");
        }

        PoliticaInteres politica = this.politicaInteres != null ? this.politicaInteres : new InteresSimple();
        double base = this.saldoPendiente > 0 ? this.saldoPendiente : this.monto;
        double intereses = politica.calcularInteres(base, this.tasaInteres, this.plazoMeses);
        if (!Double.isFinite(intereses) || intereses < 0) {
            throw new IllegalArgumentException("Los intereses calculados del préstamo no son válidos.");
        }

        double total = base + intereses;
        if (!Double.isFinite(total) || total < 0) {
            throw new IllegalArgumentException("El total calculado del préstamo no es válido.");
        }

        double capitalBase = this.saldoPendiente > 0 ? this.saldoPendiente : this.monto;
        double interesTotal = this.politicaInteres.calcularInteres(capitalBase, this.tasaInteres, this.plazoMeses);
        double total = capitalBase + interesTotal;
        double montoCuota = Math.round((total / this.plazoMeses) * 100.0) / 100.0;

        for (int i = 1; i <= this.plazoMeses; i++) {
            LocalDate vence = fechaPrimeraCuota.plusMonths(i - 1L);
            this.cuotas.add(new Cuota(i, montoCuota, vence, false));
        }

        this.saldoPendiente = Math.round((montoCuota * this.plazoMeses) * 100.0) / 100.0;
    }

    /**
     * Marca una cuota específica como pagada, descuenta su monto del saldo
     * pendiente y cambia el estado a {@link Estado#PAGADO} si el saldo llega a cero.
     *
     * @param numeroCuota número de cuota a registrar como pagada
     * @throws IllegalStateException si el préstamo no está {@link Estado#ACTIVO}
     * @throws IllegalArgumentException si no existe una cuota con ese número
     */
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

    /**
     * Anula el préstamo dejando su saldo pendiente en cero y cambiando su estado
     * a {@link Estado#ANULADO}, siempre que no esté pagado, ya anulado o tenga
     * cuotas pagadas.
     *
     * @throws IllegalStateException si el préstamo está pagado, ya anulado o
     * posee cuotas pagadas
     */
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

    /**
     * Indica si el préstamo se encuentra actualmente en estado {@link Estado#ACTIVO}.
     *
     * @return {@code true} si está activo; {@code false} en caso contrario
     */
    public boolean estaActivo() {
        return this.estado == Estado.ACTIVO;
    }

    /**
     * Obtiene la política de interés asignada al préstamo.
     *
     * @return política de interés
     */
    public PoliticaInteres getPoliticaInteres() {
        return politicaInteres;
    }

    /**
     * Asigna la política de interés del préstamo.
     *
     * @param politicaInteres política de interés no nula
     * @throws IllegalArgumentException si {@code politicaInteres} es nula
     */
    public void setPoliticaInteres(PoliticaInteres politicaInteres) {
        if (politicaInteres == null) {
            throw new IllegalArgumentException("La política de interés es obligatoria.");
        }
        this.politicaInteres = politicaInteres;
    }

    /**
     * Obtiene el número identificador del préstamo.
     *
     * @return número del préstamo
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Asigna el número identificador del préstamo.
     *
     * @param numero número mayor que cero
     * @throws IllegalArgumentException si el número es menor o igual que cero
     */
    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de préstamo debe ser mayor que cero.");
        }
        this.numero = numero;
    }

    /**
     * Obtiene el monto original del préstamo.
     *
     * @return monto del préstamo
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Asigna el monto original del préstamo.
     *
     * @param monto monto finito y mayor que cero
     * @throws IllegalArgumentException si el monto no es finito o es menor o igual que cero
     */
    public void setMonto(double monto) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser un número finito mayor que cero.");
        }
        this.monto = monto;
    }

    /**
     * Obtiene la tasa de interés anual del préstamo.
     *
     * @return tasa de interés anual
     */
    public double getTasaInteres() {
        return tasaInteres;
    }

    /**
     * Asigna la tasa de interés anual del préstamo.
     *
     * @param tasaInteres tasa finita y mayor o igual que cero
     * @throws IllegalArgumentException si la tasa no es finita o es negativa
     */
    public void setTasaInteres(double tasaInteres) {
        if (!Double.isFinite(tasaInteres) || tasaInteres < 0) {
            throw new IllegalArgumentException("La tasa de interés debe ser un número finito no negativo.");
        }
        this.tasaInteres = tasaInteres;
    }

    /**
     * Obtiene el plazo del préstamo en meses.
     *
     * @return plazo en meses
     */
    public int getPlazoMeses() {
        return plazoMeses;
    }

    /**
     * Asigna el plazo del préstamo en meses.
     *
     * @param plazoMeses cantidad de meses mayor que cero
     * @throws IllegalArgumentException si el plazo es menor o igual que cero
     */
    public void setPlazoMeses(int plazoMeses) {
        if (plazoMeses <= 0) {
            throw new IllegalArgumentException("El plazo en meses debe ser mayor que cero.");
        }
        this.plazoMeses = plazoMeses;
    }

    /**
     * Obtiene el saldo pendiente actual del préstamo.
     *
     * @return saldo pendiente
     */
    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    /**
     * Asigna el saldo pendiente del préstamo.
     *
     * @param saldoPendiente saldo finito y mayor o igual que cero
     * @throws IllegalArgumentException si el saldo no es finito o es negativo
     */
    public void setSaldoPendiente(double saldoPendiente) {
        if (!Double.isFinite(saldoPendiente) || saldoPendiente < 0) {
            throw new IllegalArgumentException("El saldo pendiente debe ser un número finito no negativo.");
        }
        this.saldoPendiente = saldoPendiente;
    }

    /**
     * Obtiene el estado actual del préstamo.
     *
     * @return estado del préstamo
     */
    public Estado getEstado() {
        return estado;
    }

    /**
     * Asigna el estado del préstamo.
     *
     * @param estado estado no nulo
     * @throws IllegalArgumentException si el estado es nulo
     */
    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    /**
     * Devuelve una vista no modificable de las cuotas asociadas al préstamo.
     *
     * @return lista inmutable de cuotas
     */
    public List<Cuota> getCuotas() {
        return Collections.unmodifiableList(cuotas);
    }

    /**
     * Reemplaza la lista interna de cuotas del préstamo por una copia nueva.
     *
     * @param cuotas lista de cuotas no nula
     * @throws IllegalArgumentException si la lista es nula
     */
    public void setCuotas(List<Cuota> cuotas) {
        if (cuotas == null) {
            throw new IllegalArgumentException("La lista de cuotas no puede ser nula.");
        }
        this.cuotas = new ArrayList<>(cuotas);
    }

    /**
     * Devuelve una representación en texto con los datos principales, política
     * y cuotas del préstamo.
     *
     * @return cadena descriptiva del préstamo
     */
    @Override
    public String toString() {
        return "Prestamo{"
                + "numero=" + numero
                + ", monto=" + monto
                + ", tasaInteres=" + tasaInteres
                + ", plazoMeses=" + plazoMeses
                + ", saldoPendiente=" + saldoPendiente
                + ", estado=" + estado
                + ", politicaInteres=" + politicaInteres
                + ", cuotas=" + cuotas
                + '}';
    }
}