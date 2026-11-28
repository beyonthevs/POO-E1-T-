package hospital.modelo.excepciones;

/**
 * Excepcion lanzada ante operaciones no permitidas segun el estado
 * actual de la simulacion hospitalaria.
 * @author Equipo 1
 * @version 1.0
 */
public class SimulacionException extends Exception {

    public SimulacionException(String mensaje) {
        super(mensaje);
    }
}
