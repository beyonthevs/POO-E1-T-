package hospital.modelo.personal;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;

/**
 * Representa a un medico con especialidad medica especifica.
 * @author Equipo 1
 * @version 1.0
 */
public class MedicoEspecialista extends Medico {

    private final String cedulaEspecialidad;
    private String hospitalCertificador;

    public MedicoEspecialista(String nombre, String cedula, String especialidad,
                              String cedulaEspecialidad, String hospitalCertificador) {
        super(nombre, cedula, especialidad);
        if (cedulaEspecialidad == null || cedulaEspecialidad.trim().isEmpty()) {
            this.cedulaEspecialidad = "Sin cedula de especialidad";
        } else {
            this.cedulaEspecialidad = cedulaEspecialidad.trim();
        }

        if (hospitalCertificador == null || hospitalCertificador.trim().isEmpty()) {
            this.hospitalCertificador = "Sin asignar";
        } else {
            this.hospitalCertificador = hospitalCertificador.trim();
        }
    }

    @Override
    public synchronized boolean darConsulta(Paciente paciente) {
        if (paciente == null || getPacienteEnConsulta() != null) {
            return false;
        }
        if (getPacienteAsignado(paciente) == null || !(paciente instanceof PacienteEspecialidad)) {
            return false;
        }
        if (!getEspecialidad().equalsIgnoreCase(paciente.getEspecialidadAtencion())) {
            return false;
        }
        if (!paciente.estaPendiente()) {
            return false;
        }
        setPacienteEnConsulta(paciente);
        paciente.setEstado(Paciente.ESTADO_EN_CONSULTA);
        return true;
    }

    @Override
    public synchronized boolean darTratamiento(Paciente paciente) {
        if (paciente == null || !(paciente instanceof PacienteEspecialidad)) {
            return false;
        }
        if (!getEspecialidad().equalsIgnoreCase(paciente.getEspecialidadAtencion())) {
            return false;
        }
        return super.darTratamiento(paciente);
    }

    public String emitirDictamenEspecializado(PacienteEspecialidad paciente, String diagnostico) {
        if (paciente == null || getPacienteAsignado(paciente) == null) {
            return "";
        }
        paciente.setDiagnosticoPrevio(diagnostico);
        return "Dictamen de " + getEspecialidad() + " por " + getNombre()
                + " para " + paciente.getNombre() + ": " + diagnostico;
    }

    public String getCedulaEspecialidad() {
        return this.cedulaEspecialidad;
    }

    public String getHospitalCertificador() {
        return this.hospitalCertificador;
    }

    @Override
    public String getDescripcionAtencion() {
        return "Especialidad en " + getEspecialidad() + " (" + this.hospitalCertificador + ")";
    }
}
