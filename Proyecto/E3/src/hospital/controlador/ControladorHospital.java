package hospital.controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.SwingUtilities;
import hospital.modelo.excepciones.SimulacionException;
import hospital.modelo.simulacion.EscuchaSimulacion;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.vista.VentanaHospital;

/**
 * Controlador MVC que conecta los botones de la vista con la simulacion del modelo.
 * @author Equipo 1
 * @version 1.0
 */
public class ControladorHospital implements EscuchaSimulacion, ActionListener {

    private static final String RUTA_BITACORAS = "test/bitacoras";

    private SimulacionHospitalaria modelo;
    private VentanaHospital vista;

    public ControladorHospital(SimulacionHospitalaria modelo, VentanaHospital vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.modelo.setEscucha(this);
        this.vista.setControlador(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();
        if ("INICIAR".equals(comando)) {
            iniciarSimulacion();
        } else if ("BITACORA".equals(comando)) {
            generarBitacora();
        }
    }

    public void iniciarSimulacion() {
        try {
            this.modelo.iniciar();
            this.vista.limpiarEventos();
            this.vista.setBotonesHabilitados(false, false);
            this.vista.actualizarEstado("Simulacion en ejecucion...");
        } catch (SimulacionException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void generarBitacora() {
        try {
            File archivo = this.modelo.generarBitacora(RUTA_BITACORAS);
            this.vista.mostrarInformacion("Bitacora generada correctamente:\n" + archivo.getPath());
        } catch (SimulacionException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (IOException e) {
            this.vista.mostrarError("Error al crear o escribir la bitacora: " + e.getMessage());
        }
    }

    @Override
    public void onEvento(String mensaje) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.agregarEvento(mensaje);
            }
        });
    }

    @Override
    public void onProgreso(int atendidos, int total) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarProgreso(atendidos, total);
            }
        });
    }

    @Override
    public void onFinalizada() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarEstado("Simulacion finalizada");
                vista.setBotonesHabilitados(true, true);
            }
        });
    }

    @Override
    public void onError(String mensaje) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarEstado("Simulacion interrumpida");
                vista.setBotonesHabilitados(true, false);
                vista.mostrarError(mensaje);
            }
        });
    }
}
