package presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import logica.Cooperativa;
import logica.InteresCompuesto;
import logica.InteresSimple;
import logica.PoliticaInteres;
import modelo.Asociado;
import modelo.Cuota;
import modelo.Prestamo;

/**
 * Ventana para asignar préstamos, generar cuotas, pagar cuotas y anular.
 */
public class VentanaPrestamos extends JFrame {

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = new JTextField(14);
    private final JTextField txtNumeroPrestamo = new JTextField(10);
    private final JTextField txtMonto = new JTextField(12);
    private final JTextField txtTasa = new JTextField(10);
    private final JComboBox<String> cmbPolitica
            = new JComboBox<>(new String[]{"Interés simple", "Interés compuesto"});
    private final JTextField txtPlazo = new JTextField(8);
    private final JTextField txtNumeroCuota = new JTextField(8);
    private final JTextArea txtResultado = new JTextArea(11, 46);

    /**
     * Crea la ventana de gestión de préstamos vinculada a la cooperativa.
     *
     * @param cooperativa instancia de la cooperativa (no puede ser nula)
     * @throws IllegalArgumentException si {@code cooperativa} es nula
     */
    public VentanaPrestamos(Cooperativa cooperativa) {
        super("CoopeTica R.L. - Gestión de Préstamos");
        if (cooperativa == null) {
            throw new IllegalArgumentException("La cooperativa es obligatoria.");
        }
        this.cooperativa = cooperativa;
        initComponentes();
    }

    private void initComponentes() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel panelCampos = new JPanel(new GridLayout(7, 2, 6, 6));
        panelCampos.add(new JLabel("Cédula del asociado:"));
        panelCampos.add(txtCedula);
        panelCampos.add(new JLabel("Número de préstamo:"));
        panelCampos.add(txtNumeroPrestamo);
        panelCampos.add(new JLabel("Monto:"));
        panelCampos.add(txtMonto);
        panelCampos.add(new JLabel("Tasa de interés anual en % (ej. 10):"));
        panelCampos.add(txtTasa);
        panelCampos.add(new JLabel("Tipo de interés:"));
        panelCampos.add(cmbPolitica);
        panelCampos.add(new JLabel("Plazo en meses:"));
        panelCampos.add(txtPlazo);
        panelCampos.add(new JLabel("Número de cuota (pagar):"));
        panelCampos.add(txtNumeroCuota);

        JButton btnCrear = new JButton("Crear y asignar");
        JButton btnGenerarCuotas = new JButton("Generar cuotas");
        JButton btnPagarCuota = new JButton("Pagar cuota");
        JButton btnAnular = new JButton("Anular");
        JButton btnConsultar = new JButton("Consultar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        panelBotones.add(btnCrear);
        panelBotones.add(btnGenerarCuotas);
        panelBotones.add(btnPagarCuota);
        panelBotones.add(btnAnular);
        panelBotones.add(btnConsultar);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.add(panelCampos, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(panelNorte, BorderLayout.NORTH);
        add(newScrollPane(), BorderLayout.CENTER);

        btnCrear.addActionListener(e -> crearYAsignarPrestamo());
        btnGenerarCuotas.addActionListener(e -> generarCuotasPrestamo());
        btnPagarCuota.addActionListener(e -> pagarCuotaPrestamo());
        btnAnular.addActionListener(e -> anularPrestamo());
        btnConsultar.addActionListener(e -> consultarPrestamos());

        pack();
        setLocationRelativeTo(null);
    }

    private JScrollPane newScrollPane() {
        return new JScrollPane(txtResultado);
    }

    private void crearYAsignarPrestamo() {
        try {
            String cedula = txtCedula.getText().trim();
            int numero = leerEntero(txtNumeroPrestamo.getText(), "número de préstamo");
            double monto = leerDouble(txtMonto.getText(), "monto");
            double tasa = leerDouble(txtTasa.getText(), "tasa de interés");
            if (tasa < 0 || tasa > 100) {
                throw new IllegalArgumentException(
                        "La tasa es un porcentaje anual entre 0 y 100 (por ejemplo, 10 para 10 %).");
            }
            int plazo = leerEntero(txtPlazo.getText(), "plazo en meses");

            Prestamo prestamo = new Prestamo(numero, monto, tasa, plazo, monto, politicaSeleccionada());
            cooperativa.asignarPrestamo(cedula, prestamo);
            prestamo.generarCuotas(LocalDate.now().plusMonths(1));
            txtResultado.setText("Préstamo asignado y cuotas generadas:\n" + describir(prestamo));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void generarCuotasPrestamo() {
        try {
            Prestamo prestamo = buscarPrestamoAsociado();
            prestamo.generarCuotas(LocalDate.now().plusMonths(1));
            txtResultado.setText("Cuotas generadas:\n" + describir(prestamo));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void pagarCuotaPrestamo() {
        try {
            Prestamo prestamo = buscarPrestamoAsociado();
            int numCuota = leerEntero(txtNumeroCuota.getText(), "número de cuota");
            if (prestamo.getCuotas().isEmpty()) {
                throw new IllegalArgumentException(
                        "Este préstamo todavía no tiene cuotas. Presione \"Generar cuotas\".");
            }
            if (numCuota < 1 || numCuota > prestamo.getCuotas().size()) {
                throw new IllegalArgumentException("El préstamo #" + prestamo.getNumero()
                        + " tiene cuotas de la 1 a la " + prestamo.getCuotas().size() + ".");
            }
            prestamo.marcarCuotaPagada(numCuota);
            txtResultado.setText("Cuota #" + numCuota + " pagada.\n" + describir(prestamo));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void anularPrestamo() {
        try {
            Prestamo prestamo = buscarPrestamoAsociado();
            prestamo.anular();
            txtResultado.setText("Préstamo anulado:\n" + describir(prestamo));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void consultarPrestamos() {
        try {
            Asociado asociado = buscarAsociadoObligatorio();
            txtResultado.setText(describirTodos(asociado));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Asociado buscarAsociadoObligatorio() {
        String cedula = txtCedula.getText().trim();
        Asociado asociado = cooperativa.buscarAsociado(cedula);
        if (asociado == null) {
            throw new IllegalArgumentException("No existe un asociado con esa cédula.");
        }
        return asociado;
    }

    private Prestamo buscarPrestamoAsociado() {
        Asociado asociado = buscarAsociadoObligatorio();
        int numero = leerEntero(txtNumeroPrestamo.getText(), "número de préstamo");
        for (Prestamo p : asociado.getPrestamos()) {
            if (p.getNumero() == numero) {
                return p;
            }
        }
        throw new IllegalArgumentException("No se encontró el préstamo #" + numero + ".");
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresá un entero válido para " + campo + ".");
        }
    }

    private double leerDouble(String texto, String campo) {
        try {
            double valor = Double.parseDouble(texto.trim());
            if (!Double.isFinite(valor)) {
                throw new IllegalArgumentException("Ingresá un número válido para " + campo + ".");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresá un número válido para " + campo + ".");
        }
    }

    private PoliticaInteres politicaSeleccionada() {
        return cmbPolitica.getSelectedIndex() == 1 ? new InteresCompuesto() : new InteresSimple();
    }

    private String describir(Prestamo p) {
        StringBuilder sb = new StringBuilder();
        String tipo = p.getPoliticaInteres() instanceof InteresCompuesto ? "compuesto" : "simple";
        sb.append("Préstamo #").append(p.getNumero()).append(" (").append(p.getEstado()).append(")\n");
        sb.append("  Monto: ").append(dinero(p.getMonto())).append('\n');
        sb.append("  Interés ").append(tipo).append(": ")
                .append(String.format("%.2f", p.getTasaInteres())).append(" % anual, ")
                .append(p.getPlazoMeses()).append(" meses\n");
        if (p.getCuotas().isEmpty()) {
            sb.append("  Cuotas: todavía no se han generado\n");
            return sb.toString();
        }
        double total = 0;
        int pagadas = 0;
        for (Cuota c : p.getCuotas()) {
            total += c.getMonto();
            if (c.isPagada()) {
                pagadas++;
            }
        }
        sb.append("  Total a pagar: ").append(dinero(total))
                .append(" (intereses: ").append(dinero(total - p.getMonto())).append(")\n");
        sb.append("  Saldo pendiente: ").append(dinero(p.getSaldoPendiente())).append('\n');
        sb.append("  Cuotas: ").append(pagadas).append(" de ").append(p.getCuotas().size())
                .append(" pagadas\n");
        for (Cuota c : p.getCuotas()) {
            sb.append("    #").append(c.getNumero()).append("  vence ").append(c.getFechaVencimiento())
                    .append("  ").append(dinero(c.getMonto())).append("  ")
                    .append(c.isPagada() ? "Pagada" : "Pendiente").append('\n');
        }
        return sb.toString();
    }

    private String describirTodos(Asociado asociado) {
        StringBuilder sb = new StringBuilder("Préstamos de " + asociado.getNombre() + ":\n");
        if (asociado.getPrestamos().isEmpty()) {
            return sb.append("  (no tiene préstamos)\n").toString();
        }
        for (Prestamo p : asociado.getPrestamos()) {
            sb.append('\n').append(describir(p));
        }
        return sb.toString();
    }

    private String dinero(double monto) {
        return String.format("%,.2f", monto);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
