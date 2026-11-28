package hospital.modelo.personal;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteGeneral;

/**
 * Representa a un medico general de primer contacto.
 * @author Equipo 1
 * @version 1.0
 */
public class MedicoGeneral extends Medico {

    private int numeroConsultorio;

    public MedicoGeneral(String nombre, String cedula, int numeroConsultorio) {
        super(nombre, cedula, "General");
        if (numeroConsultorio <= 0) {
            this.numeroConsultorio = 1;
        } else {
            this.numeroConsultorio = numeroConsultorio;
        }
    }

    @Override
    public synchronized boolean darConsulta(Paciente paciente) {
        if (paciente == null || getPacienteEnConsulta() != null) {
            return false;
        }
        if (getPacienteAsignado(paciente) == null || !(paciente instanceof PacienteGeneral)) {
            return false;
        }
        if (!paciente.estaPendiente()) {
            return false;
        }
        setPacienteEnConsulta(paciente);
        paciente.setEstado(Paciente.ESTADO_EN_CONSULTA);
        return true;
    }

    public String expedirCertificadoSalud(PacienteGeneral paciente) {
        if (paciente == null) {
            return "";
        }
        return "Certificado de salud expedido por " + getNombre()
                + " para " + paciente.getNombre()
                + " (Clinica: " + paciente.getClinicaProcedencia() + ")";
    }

    public int getNumeroConsultorio() {
        return this.numeroConsultorio;
    }

    public void setNumeroConsultorio(int numeroConsultorio) {
        if (numeroConsultorio > 0) {
            this.numeroConsultorio = numeroConsultorio;
        }
    }

    @Override
    public String getDescripcionAtencion() {
        return "Medicina General - Consultorio " + this.numeroConsultorio;
    }
}
