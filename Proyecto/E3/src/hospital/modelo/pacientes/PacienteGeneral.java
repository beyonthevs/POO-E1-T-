package hospital.modelo.pacientes;

import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoGeneral;

/**
 * Representa a un paciente que solicita consulta general.
 * @author Equipo 1
 * @version 1.0
 */
public class PacienteGeneral extends Paciente {

    private String clinicaProcedencia;

    public PacienteGeneral(String nombre, String clinicaProcedencia, boolean requiereTratamiento) {
        super(nombre, "General", requiereTratamiento);
        if (clinicaProcedencia == null || clinicaProcedencia.trim().isEmpty()) {
            this.clinicaProcedencia = "Sin asignar";
        } else {
            this.clinicaProcedencia = clinicaProcedencia.trim();
        }
    }

    @Override
    public boolean solicitarConsulta(Medico medico) {
        if (medico == null || !(medico instanceof MedicoGeneral)) {
            return false;
        }
        if (!estaPendiente() || medico.getPacienteAsignado(this) == null) {
            return false;
        }
        return medico.darConsulta(this);
    }

    public String obtenerFichaGeneral() {
        return "Ficha General: " + getNombre() + " | Clinica: " + this.clinicaProcedencia;
    }

    public String getClinicaProcedencia() {
        return this.clinicaProcedencia;
    }

    @Override
    public String getTipoPaciente() {
        return "Paciente General";
    }
}
