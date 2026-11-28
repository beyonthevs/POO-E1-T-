package hospital.modelo.excepciones;

/**
 * Excepcion lanzada cuando la especialidad de un paciente no coincide
 * con la del medico o enfermero asignado.
 * @author Equipo 1
 * @version 1.0
 */
public class EspecialidadIncompatibleException extends Exception {

    public EspecialidadIncompatibleException(String mensaje) {
        super(mensaje);
    }
}
