package hospital.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Ventana principal del simulador de sistema hospitalario en Java Swing.
 * @author Equipo 1
 * @version 1.0
 */
public class VentanaHospital extends JFrame {

    private JButton btnIniciar;
    private JButton btnBitacora;
    private JTextArea areaEventos;
    private JLabel lblEstado;
    private JLabel lblProgreso;

    public VentanaHospital(String nombreHospital) {
        super("Simulador de Sistema Hospitalario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Encabezado y botones
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        JLabel lblTitulo = new JLabel(nombreHospital, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel lblSubtitulo = new JLabel("Simulaci\u00f3n de atenci\u00f3n de pacientes", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        this.btnIniciar = new JButton("Iniciar simulaci\u00f3n");
        this.btnBitacora = new JButton("Generar bit\u00e1cora");
        this.btnIniciar.setActionCommand("INICIAR");
        this.btnBitacora.setActionCommand("BITACORA");
        this.btnIniciar.setEnabled(true);
        this.btnBitacora.setEnabled(false);
        panelBotones.add(this.btnIniciar);
        panelBotones.add(this.btnBitacora);

        panelSuperior.add(panelTitulos, BorderLayout.NORTH);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        // Area de eventos
        this.areaEventos = new JTextArea();
        this.areaEventos.setEditable(false);
        this.areaEventos.setLineWrap(true);
        this.areaEventos.setWrapStyleWord(true);
        this.areaEventos.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(this.areaEventos);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(scroll, BorderLayout.CENTER);

        // Barra inferior de estado
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(BorderFactory.createEmptyBorder(6, 14, 10, 14));
        this.lblEstado = new JLabel("Estado: Listo para iniciar");
        this.lblProgreso = new JLabel("0/0 pacientes");
        panelInferior.add(this.lblEstado, BorderLayout.WEST);
        panelInferior.add(this.lblProgreso, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);
    }

    public void setControlador(ActionListener listener) {
        this.btnIniciar.addActionListener(listener);
        this.btnBitacora.addActionListener(listener);
    }

    public void agregarEvento(String linea) {
        this.areaEventos.append(linea + "\n");
        this.areaEventos.setCaretPosition(this.areaEventos.getText().length());
    }

    public void limpiarEventos() {
        this.areaEventos.setText("");
    }

    public void actualizarEstado(String texto) {
        this.lblEstado.setText("Estado: " + texto);
    }

    public void actualizarProgreso(int atendidos, int total) {
        this.lblProgreso.setText(atendidos + "/" + total + " pacientes");
    }

    public void setBotonesHabilitados(boolean iniciar, boolean bitacora) {
        this.btnIniciar.setEnabled(iniciar);
        this.btnBitacora.setEnabled(bitacora);
    }

    public void mostrarInformacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Informaci\u00f3n", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
