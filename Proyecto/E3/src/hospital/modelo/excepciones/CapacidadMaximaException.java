package hospital.modelo.excepciones;

/**
 * Excepcion lanzada cuando un medico o enfermero alcanza su limite
 * maximo de pacientes permitidos.
 * @author Equipo 1
 * @version 1.0
 */
public class CapacidadMaximaException extends Exception {

    public CapacidadMaximaException(String mensaje) {
        super(mensaje);
    }
}
