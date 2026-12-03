package presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import modelo.Asociado;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;

/**
 * Ventana para abrir, consultar, depositar y retirar en cuentas de asociados.
 */
public class VentanaCuentas extends JFrame {

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = new JTextField(14);
    private final JTextField txtNumeroCuenta = new JTextField(14);
    private final JComboBox<String> cmbTipoCuenta = new JComboBox<>(new String[]{"AHORRO", "CORRIENTE"});
    private final JTextField txtMonto = new JTextField(12);
    private final JLabel lblParametro1 = new JLabel();
    private final JTextField txtParametro1 = new JTextField(12);
    private final JLabel lblParametro2 = new JLabel();
    private final JTextField txtParametro2 = new JTextField(12);
    private final JTextArea txtResultado = new JTextArea(10, 42);

    /**
     * Crea la ventana de gestión de cuentas vinculada a la cooperativa.
     *
     * @param cooperativa instancia de la cooperativa (no puede ser nula)
     * @throws IllegalArgumentException si {@code cooperativa} es nula
     */
    public VentanaCuentas(Cooperativa cooperativa) {
        super("CoopeTica R.L. - Gestión de Cuentas");
        if (cooperativa == null) {
            throw new IllegalArgumentException("La cooperativa es obligatoria.");
        }
        this.cooperativa = cooperativa;
        initComponentes();
    }

    private void initComponentes() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel panelCampos = new JPanel(new GridLayout(6, 2, 6, 6));
        panelCampos.add(new JLabel("Cédula del asociado:"));
        panelCampos.add(txtCedula);
        panelCampos.add(new JLabel("Número de cuenta:"));
        panelCampos.add(txtNumeroCuenta);
        panelCampos.add(new JLabel("Tipo de cuenta (al abrir):"));
        panelCampos.add(cmbTipoCuenta);
        panelCampos.add(new JLabel("Monto (saldo inicial / depósito / retiro):"));
        panelCampos.add(txtMonto);
        panelCampos.add(lblParametro1);
        panelCampos.add(txtParametro1);
        panelCampos.add(lblParametro2);
        panelCampos.add(txtParametro2);
        cmbTipoCuenta.addActionListener(e -> actualizarEtiquetas());
        actualizarEtiquetas();

        JButton btnAbrir = new JButton("Abrir");
        JButton btnConsultar = new JButton("Consultar");
        JButton btnDepositar = new JButton("Depositar");
        JButton btnRetirar = new JButton("Retirar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        panelBotones.add(btnAbrir);
        panelBotones.add(btnConsultar);
        panelBotones.add(btnDepositar);
        panelBotones.add(btnRetirar);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.add(panelCampos, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(panelNorte, BorderLayout.NORTH);
        add(newScrollPane(), BorderLayout.CENTER);

        btnAbrir.addActionListener(e -> abrirCuenta());
        btnConsultar.addActionListener(e -> consultarCuenta());
        btnDepositar.addActionListener(e -> operarMonto(true));
        btnRetirar.addActionListener(e -> operarMonto(false));

        pack();
        setLocationRelativeTo(null);
    }

    private JScrollPane newScrollPane() {
        return new JScrollPane(txtResultado);
    }

    private void abrirCuenta() {
        try {
            String cedula = txtCedula.getText().trim();
            String numero = txtNumeroCuenta.getText().trim();
            double saldoInicial = leerMonto();
            Asociado asociado = buscarAsociadoObligatorio(cedula);
            String tipo = (String) cmbTipoCuenta.getSelectedItem();

            Cuenta nueva;
            if ("CORRIENTE".equals(tipo)) {
                double limite = leerOpcional(txtParametro1, "el límite de sobregiro");
                double comision = leerOpcional(txtParametro2, "la comisión por sobregiro");
                nueva = new CuentaCorriente(numero, asociado, saldoInicial, limite, comision);
            } else {
                double tasa = leerOpcional(txtParametro1, "la tasa de interés anual");
                if (tasa > 100) {
                    throw new IllegalArgumentException(
                            "La tasa es un porcentaje anual entre 0 y 100 (por ejemplo, 4 para 4 %).");
                }
                double comision = leerOpcional(txtParametro2, "la comisión mensual");
                nueva = new CuentaAhorro(numero, asociado, saldoInicial, tasa, comision);
            }

            cooperativa.registrarCuenta(cedula, nueva);
            txtResultado.setText("Cuenta abierta con éxito:\n" + describir(nueva));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void consultarCuenta() {
        try {
            String cedula = txtCedula.getText().trim();
            String numero = txtNumeroCuenta.getText().trim();
            Asociado asociado = buscarAsociadoObligatorio(cedula);

            if (numero.isEmpty()) {
                txtResultado.setText(describirTodas(asociado));
                return;
            }

            Cuenta cuenta = buscarCuentaEnAsociado(asociado, numero);
            txtResultado.setText(describir(cuenta));
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void operarMonto(boolean esDeposito) {
        try {
            String cedula = txtCedula.getText().trim();
            String numero = txtNumeroCuenta.getText().trim();
            double monto = leerMonto();
            Asociado asociado = buscarAsociadoObligatorio(cedula);
            Cuenta cuenta = buscarCuentaEnAsociado(asociado, numero);

            if (esDeposito) {
                cuenta.depositar(monto);
                txtResultado.setText("Depósito realizado.\nSaldo actual: " + dinero(cuenta.getSaldo()));
            } else {
                cuenta.retirar(monto);
                txtResultado.setText("Retiro realizado.\nSaldo actual: " + dinero(cuenta.getSaldo()));
            }
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Asociado buscarAsociadoObligatorio(String cedula) {
        Asociado asociado = cooperativa.buscarAsociado(cedula);
        if (asociado == null) {
            throw new IllegalArgumentException("No existe un asociado con esa cédula.");
        }
        return asociado;
    }

    private Cuenta buscarCuentaEnAsociado(Asociado asociado, String numero) {
        for (Cuenta c : asociado.getCuentas()) {
            if (c.getNumeroCuenta().equals(numero)) {
                return c;
            }
        }
        throw new IllegalArgumentException("No se encontró la cuenta #" + numero + ".");
    }

    private double leerMonto() {
        try {
            double valor = Double.parseDouble(txtMonto.getText().trim());
            if (!Double.isFinite(valor)) {
                throw new IllegalArgumentException("Ingresá un monto numérico válido.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresá un monto numérico válido.");
        }
    }

    private void actualizarEtiquetas() {
        if ("CORRIENTE".equals(cmbTipoCuenta.getSelectedItem())) {
            lblParametro1.setText("Límite de sobregiro (opcional):");
            lblParametro2.setText("Comisión por sobregiro (opcional):");
        } else {
            lblParametro1.setText("Tasa de interés anual en %, ej. 4 (opcional):");
            lblParametro2.setText("Comisión mensual (opcional):");
        }
    }

    private double leerOpcional(JTextField campo, String nombre) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return 0.0;
        }
        try {
            double valor = Double.parseDouble(texto);
            if (!Double.isFinite(valor)) {
                throw new IllegalArgumentException("Ingresá un número válido para " + nombre + ".");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresá un número válido para " + nombre + ".");
        }
    }

    private String describir(Cuenta c) {
        StringBuilder sb = new StringBuilder();
        if (c instanceof CuentaAhorro) {
            CuentaAhorro a = (CuentaAhorro) c;
            sb.append("Cuenta de ahorro ").append(a.getNumeroCuenta()).append('\n');
            sb.append("  Saldo: ").append(dinero(a.getSaldo())).append('\n');
            sb.append("  Tasa de interés anual: ").append(String.format("%.2f", a.getTasaInteresAnual()))
                    .append(" %\n");
            sb.append("  Comisión mensual: ").append(dinero(a.getComisionMensual())).append('\n');
        } else if (c instanceof CuentaCorriente) {
            CuentaCorriente cc = (CuentaCorriente) c;
            sb.append("Cuenta corriente ").append(cc.getNumeroCuenta()).append('\n');
            sb.append("  Saldo: ").append(dinero(cc.getSaldo())).append('\n');
            sb.append("  Límite de sobregiro: ").append(dinero(cc.getLimiteSobregiro())).append('\n');
            sb.append("  Comisión por sobregiro: ").append(dinero(cc.getComisionSobregiro())).append('\n');
        } else {
            sb.append("Cuenta ").append(c.getNumeroCuenta()).append('\n');
            sb.append("  Saldo: ").append(dinero(c.getSaldo())).append('\n');
        }
        return sb.toString();
    }

    private String describirTodas(Asociado asociado) {
        StringBuilder sb = new StringBuilder("Cuentas de " + asociado.getNombre() + ":\n");
        if (asociado.getCuentas().isEmpty()) {
            return sb.append("  (no tiene cuentas)\n").toString();
        }
        for (Cuenta c : asociado.getCuentas()) {
            sb.append('\n').append(describir(c));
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
