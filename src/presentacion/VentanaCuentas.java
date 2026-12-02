package presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 6, 6));
        panelCampos.add(new JLabel("Cédula del asociado:"));
        panelCampos.add(txtCedula);
        panelCampos.add(new JLabel("Número de cuenta:"));
        panelCampos.add(txtNumeroCuenta);
        panelCampos.add(new JLabel("Tipo de cuenta (al abrir):"));
        panelCampos.add(cmbTipoCuenta);
        panelCampos.add(new JLabel("Monto (saldo inicial / depósito / retiro):"));
        panelCampos.add(txtMonto);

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

            Cuenta nueva = "CORRIENTE".equals(tipo)
                    ? new CuentaCorriente(numero, asociado, saldoInicial, 0.0, 0.0)
                    : new CuentaAhorro(numero, asociado, saldoInicial, 0.0, 0.0);

            cooperativa.registrarCuenta(cedula, nueva);
            txtResultado.setText("Cuenta abierta con éxito:\n" + nueva);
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
                txtResultado.setText("Cuentas de " + asociado.getNombre() + ":\n" + asociado.getCuentas());
                return;
            }

            Cuenta cuenta = buscarCuentaEnAsociado(asociado, numero);
            txtResultado.setText(cuenta.toString());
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
                txtResultado.setText("Depósito realizado.\nSaldo actual: " + cuenta.getSaldo());
            } else {
                cuenta.retirar(monto);
                txtResultado.setText("Retiro realizado.\nSaldo actual: " + cuenta.getSaldo());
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

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}