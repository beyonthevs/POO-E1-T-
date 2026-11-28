package hospital;

import hospital.controlador.ControladorHospital;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.vista.VentanaHospital;

/**
 * Clase principal que inicia la aplicacion del hospital.
 * @author Equipo 1
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        SimulacionHospitalaria modelo = new SimulacionHospitalaria("Sistema Hospitalario UNAM");
        VentanaHospital vista = new VentanaHospital(modelo.getNombreHospital());
        new ControladorHospital(modelo, vista);
        vista.setVisible(true);
    }
}
