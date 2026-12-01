package presentacion;

import datos.GestorPersistencia;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logica.Cooperativa;

/**
 * Ventana principal del sistema de gestión de CoopeTica R.L.
 */
public class VentanaPrincipal extends JFrame {

    private final Cooperativa cooperativa;
    private final JLabel lblResumen = new JLabel("", SwingConstants.CENTER);

    /**
     * Crea la ventana principal.
     *
     * @param cooperativa cooperativa con la información cargada
     */
    public VentanaPrincipal(Cooperativa cooperativa) {
        super("CoopeTica R.L. - Sistema de gestión");
        if (cooperativa == null) {
            throw new IllegalArgumentException("La cooperativa es obligatoria.");
        }
        this.cooperativa = cooperativa;
        construirInterfaz();
        actualizarResumen();
    }

    /**
     * Obtiene la cooperativa con la que trabaja la ventana.
     *
     * @return la cooperativa
     */
    public Cooperativa getCooperativa() {
        return cooperativa;
    }

    /**
     * Actualiza el texto que muestra la cantidad de sucursales y asociados.
     */
    public void actualizarResumen() {
        lblResumen.setText("Sucursales: " + cooperativa.listarSucursales().size()
                + " | Asociados: " + cooperativa.listarAsociados().size());
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarYSalir();
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(cooperativa.getNombre(), SwingConstants.CENTER);
        panel.add(titulo);
        panel.add(lblResumen);

        JButton btnGuardar = new JButton("Guardar datos");
        JButton btnSalir = new JButton("Guardar y salir");
        btnSalir.addActionListener(e -> guardarYSalir());

        // Si querés activar estos dos, verificá antes sus constructores en VentanaAsociados y VentanaSucursales:
        // JButton btnAsociados = new JButton("Asociados");
        // btnAsociados.addActionListener(e -> {
        //     new VentanaAsociados(cooperativa).setVisible(true);
        //     actualizarResumen();
        // });
        // panel.add(btnAsociados);
        //
        // JButton btnSucursales = new JButton("Sucursales");
        // btnSucursales.addActionListener(e -> {
        //     new VentanaSucursales(cooperativa).setVisible(true);
        //     actualizarResumen();
        // });
        // panel.add(btnSucursales);

        JButton btnAportes = new JButton("Aportes");
        btnAportes.addActionListener(e -> new VentanaAportes(this, cooperativa).setVisible(true));
        panel.add(btnAportes);

        
        JButton btnSucursales = new JButton("Sucursales");
        btnSucursales.addActionListener(e -> new VentanaSucursales(this, cooperativa).setVisible(true));
        panel.add(btnSucursales);

        JButton btnAsociados = new JButton("Asociados");
        btnAsociados.addActionListener(e -> new VentanaAsociados(this, cooperativa).setVisible(true));
        panel.add(btnAsociados);
        
        JButton btnCuentas = new JButton("Cuentas");
        btnCuentas.addActionListener(e -> new VentanaCuentas(cooperativa).setVisible(true));
        panel.add(btnCuentas);
        
        JButton btnPrestamos = new JButton("Préstamos");
        btnPrestamos.addActionListener(e -> {
            new VentanaPrestamos(cooperativa).setVisible(true);
            actualizarResumen();
            
        });
        panel.add(btnPrestamos);

        JButton btnReportes = new JButton("Reportes");
        btnReportes.addActionListener(e -> {
            new VentanaReportes(cooperativa).setVisible(true);
            actualizarResumen();
        });
        panel.add(btnReportes);

        btnGuardar.addActionListener(e -> {
            if (guardar()) {
                JOptionPane.showMessageDialog(this, "Los datos se guardaron correctamente.",
                        "Guardar datos", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        panel.add(btnGuardar);
        panel.add(btnSalir);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private boolean guardar() {
        try {
            GestorPersistencia.getInstancia().guardarTodo(cooperativa);
            actualizarResumen();
            return true;
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron guardar los datos:\n" + ex.getMessage(),
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void guardarYSalir() {
        if (guardar()) {
            dispose();
            System.exit(0);
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Desea salir sin guardar?", "Salir",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}