package presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import logica.Cooperativa;
import logica.GestorReportes;

public class VentanaReportes extends JFrame {

    private final Cooperativa cooperativa;
    private final GestorReportes gestorReportes;
    private final JComboBox<String> comboTipoReporte;
    private final JTextArea areaReporte;

    public VentanaReportes(Cooperativa cooperativa) {
        this.cooperativa = cooperativa;
        this.gestorReportes = new GestorReportes(cooperativa);

        setTitle("Reportes - CoopeTica");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        comboTipoReporte = new JComboBox<>(new String[]{
            "Reporte General",
            "Reporte Sucursales",
            "Reporte Asociados"
        });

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
        String seleccion = (String) comboTipoReporte.getSelectedItem();
        String texto;

        if ("Reporte Sucursales".equals(seleccion)) {
            texto = gestorReportes.generarReporteSucursales();
        } else if ("Reporte Asociados".equals(seleccion)) {
            texto = gestorReportes.generarReporteAsociados();
        } else {
            texto = gestorReportes.generarReporteGeneral();
        }

        areaReporte.setText(texto);
        areaReporte.setCaretPosition(0);
    }

    private void exportarReporteSeleccionado() {
        String seleccion = (String) comboTipoReporte.getSelectedItem();
        String nombreSugerido;

        if ("Reporte Sucursales".equals(seleccion)) {
            nombreSugerido = "reporte_sucursales.txt";
        } else if ("Reporte Asociados".equals(seleccion)) {
            nombreSugerido = "reporte_asociados.txt";
        } else {
            nombreSugerido = "reporte_general.txt";
        }

        gestorReportes.exportarReporteConChooser(this, areaReporte.getText(), nombreSugerido);
    }
}