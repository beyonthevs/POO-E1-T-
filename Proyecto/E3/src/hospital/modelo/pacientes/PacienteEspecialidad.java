package hospital.modelo.pacientes;

import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoEspecialista;

/**
 * Representa a un paciente que requiere atencion de una especialidad medica.
 * @author Equipo 1
 * @version 1.0
 */
public class PacienteEspecialidad extends Paciente {

    private String diagnosticoPrevio;
    private int nivelPrioridad;

    public PacienteEspecialidad(String nombre, String especialidadAtencion,
                                String diagnosticoPrevio, int nivelPrioridad,
                                boolean requiereTratamiento) {
        super(nombre, especialidadAtencion, requiereTratamiento);
        if (diagnosticoPrevio == null || diagnosticoPrevio.trim().isEmpty()) {
            this.diagnosticoPrevio = "Sin diagnostico previo";
        } else {
            this.diagnosticoPrevio = diagnosticoPrevio.trim();
        }

        if (nivelPrioridad < 1 || nivelPrioridad > 3) {
            this.nivelPrioridad = 1;
        } else {
            this.nivelPrioridad = nivelPrioridad;
        }
    }

    @Override
    public boolean solicitarConsulta(Medico medico) {
        if (medico == null || !(medico instanceof MedicoEspecialista)) {
            return false;
        }
        if (!getEspecialidadAtencion().equalsIgnoreCase(medico.getEspecialidad())) {
            return false;
        }
        if (!estaPendiente() || medico.getPacienteAsignado(this) == null) {
            return false;
        }
        return medico.darConsulta(this);
    }

    public String obtenerResumenClinico() {
        String etiqueta;
        if (this.nivelPrioridad == 1) {
            etiqueta = "Urgente";
        } else if (this.nivelPrioridad == 2) {
            etiqueta = "Prioritaria";
        } else {
            etiqueta = "Ordinaria";
        }
        return getNombre() + " (" + getEspecialidadAtencion() + ") - Prioridad: "
                + etiqueta + " - Diagnostico: " + this.diagnosticoPrevio;
    }

    public String getDiagnosticoPrevio() {
        return this.diagnosticoPrevio;
    }

    public void setDiagnosticoPrevio(String diagnosticoPrevio) {
        if (diagnosticoPrevio != null && !diagnosticoPrevio.trim().isEmpty()) {
            this.diagnosticoPrevio = diagnosticoPrevio.trim();
        }
    }

    public int getNivelPrioridad() {
        return this.nivelPrioridad;
    }

    @Override
    public String getTipoPaciente() {
        return "Paciente de Especialidad";
    }
}
