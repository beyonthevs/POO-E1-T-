package hospital.modelo.personal;

import hospital.modelo.pacientes.Paciente;

/**
 * Representa a un enfermero especialista en un area clinica determinada.
 * @author Equipo 1
 * @version 1.0
 */
public class EnfermeroEspecialista extends Enfermero {

    private String areaProcedimientos;

    public EnfermeroEspecialista(String nombre, String cedula, String especialidad, String areaProcedimientos) {
        super(nombre, cedula, especialidad);
        if (areaProcedimientos == null || areaProcedimientos.trim().isEmpty()) {
            this.areaProcedimientos = "Sin asignar";
        } else {
            this.areaProcedimientos = areaProcedimientos.trim();
        }
    }

    public boolean administrarMedicamentoControlado(Paciente paciente, String medicamento, String dosis) {
        if (paciente == null || getPacienteAsignado(paciente) == null) {
            return false;
        }
        if (medicamento == null || medicamento.trim().isEmpty() || dosis == null || dosis.trim().isEmpty()) {
            return false;
        }
        paciente.setEstado(Paciente.ESTADO_EN_TRATAMIENTO);
        return true;
    }

    public String getAreaProcedimientos() {
        return this.areaProcedimientos;
    }

    @Override
    public String getDescripcionAtencion() {
        return "Enfermeria Especializada en " + getEspecialidad() + " - Area: " + this.areaProcedimientos;
    }
}
