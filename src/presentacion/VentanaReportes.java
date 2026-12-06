package presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import logica.Cooperativa;
import logica.GestorReportes;

/**
 * Ventana para consultar los reportes de la cooperativa y guardarlos en un
 * archivo de texto. El archivo de destino se elige con un {@link JFileChooser}.
 */
public class VentanaReportes extends JFrame {

    private static final String[] TIPOS = {
        "Reporte General",
        "Reporte Sucursales",
        "Reporte Asociados",
        "Asociados por sucursal (aportes)",
        "Préstamos activos"
    };

    private static final String[] NOMBRES_ARCHIVO = {
        "reporte_general.txt",
        "reporte_sucursales.txt",
        "reporte_asociados.txt",
        "reporte_asociados_por_sucursal.txt",
        "reporte_prestamos_activos.txt"
    };

    private final GestorReportes gestorReportes;
    private final JComboBox<String> comboTipoReporte;
    private final JTextArea areaReporte;

    /**
     * Crea la ventana de reportes.
     *
     * @param cooperativa cooperativa de la que se generan los reportes
     */
    public VentanaReportes(Cooperativa cooperativa) {
        this.gestorReportes = new GestorReportes(cooperativa);

        setTitle("Reportes - CoopeTica");
        setSize(700, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        comboTipoReporte = new JComboBox<>(TIPOS);

        JButton btnGenerar = new JButton("Generar");
        JButton btnExportar = new JButton("Exportar (.txt)");

        JPanel panelSuperior = new JPanel();
        panelSuperior.add(new JLabel("Tipo de reporte:"));
        panelSuperior.add(comboTipoReporte);
        panelSuperior.add(btnGenerar);
        panelSuperior.add(btnExportar);

        areaReporte = new JTextArea();
        areaReporte.setEditable(false);
        areaReporte.setFont(new Font("Monospaced", Font.PLAIN, 13));

        add(panelSuperior, BorderLayout.NORTH);
        add(new JScrollPane(areaReporte), BorderLayout.CENTER);

        btnGenerar.addActionListener(e -> generarReporteSeleccionado());
        btnExportar.addActionListener(e -> exportarReporteSeleccionado());

        generarReporteSeleccionado();
    }

    private void generarReporteSeleccionado() {
        String texto;
        switch (comboTipoReporte.getSelectedIndex()) {
            case 1:
                texto = gestorReportes.generarReporteSucursales();
                break;
            case 2:
                texto = gestorReportes.generarReporteAsociados();
                break;
            case 3:
                texto = gestorReportes.generarReporteAsociadosPorSucursal();
                break;
            case 4:
                texto = gestorReportes.generarReportePrestamosActivos();
                break;
            default:
                texto = gestorReportes.generarReporteGeneral();
        }
        areaReporte.setText(texto);
        areaReporte.setCaretPosition(0);
    }

    private void exportarReporteSeleccionado() {
        String contenido = areaReporte.getText();
        if (contenido == null || contenido.isBlank()) {
            JOptionPane.showMessageDialog(this, "No hay contenido para exportar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        selector.setSelectedFile(new File(NOMBRES_ARCHIVO[comboTipoReporte.getSelectedIndex()]));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getAbsolutePath() + ".txt");
        }
        if (archivo.exists()) {
            int confirmar = JOptionPane.showConfirmDialog(this,
                    "El archivo ya existe. ¿Desea sobrescribirlo?",
                    "Confirmar sobrescritura", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirmar != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            gestorReportes.guardarReporte(archivo, contenido);
            JOptionPane.showMessageDialog(this,
                    "Reporte guardado en:\n" + archivo.getAbsolutePath(),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar el reporte: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}