package hospital.modelo.interfaces;

import hospital.modelo.pacientes.Paciente;

/**
 * Interfaz que define las operaciones de atencion que realiza el personal de salud.
 * @author Equipo 1
 * @version 1.0
 */
public interface AtencionMedica {

    boolean darTratamiento(Paciente paciente);

    String verListaPacientes();

    String getDescripcionAtencion();
}
