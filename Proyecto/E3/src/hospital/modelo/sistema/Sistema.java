package hospital.modelo.sistema;

import java.util.ArrayList;
import hospital.modelo.excepciones.CapacidadMaximaException;
import hospital.modelo.excepciones.EspecialidadIncompatibleException;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;
import hospital.modelo.pacientes.PacienteGeneral;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.EnfermeroEspecialista;
import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoEspecialista;
import hospital.modelo.personal.MedicoGeneral;

/**
 * Administra el registro de medicos, enfermeros y pacientes del hospital,
 * asi como las asignaciones por especialidad.
 * @author Equipo 1
 * @version 1.0
 */
public class Sistema {

    private String nombreHospital;
    private ArrayList<Medico> medicos;
    private ArrayList<Enfermero> enfermeros;
    private ArrayList<Paciente> pacientes;

    public Sistema(String nombreHospital) {
        if (nombreHospital == null || nombreHospital.trim().isEmpty()) {
            this.nombreHospital = "Hospital UNAM";
        } else {
            this.nombreHospital = nombreHospital.trim();
        }
        this.medicos = new ArrayList<>();
        this.enfermeros = new ArrayList<>();
        this.pacientes = new ArrayList<>();
    }

    public synchronized boolean registroMedico(Medico medico) {
        if (medico == null || buscarMedico(medico.getCedula()) != null) {
            return false;
        }
        this.medicos.add(medico);
        return true;
    }

    public synchronized boolean registroEnfermero(Enfermero enfermero) {
        if (enfermero == null || buscarEnfermero(enfermero.getCedula()) != null) {
            return false;
        }
        this.enfermeros.add(enfermero);
        return true;
    }

    public synchronized boolean registroPaciente(Paciente paciente) {
        if (paciente == null || buscarPaciente(paciente.getNombre()) != null) {
            return false;
        }
        this.pacientes.add(paciente);
        return true;
    }

    /**
     * Asigna un paciente a un medico validando tipo, especialidad y limite de pacientes.
     */
    public synchronized void asignarPaciente(Paciente paciente, Medico medico)
            throws EspecialidadIncompatibleException, CapacidadMaximaException {
        if (paciente == null || medico == null) {
            return;
        }
        if (paciente instanceof PacienteGeneral && !(medico instanceof MedicoGeneral)) {
            throw new EspecialidadIncompatibleException(
                    "El paciente general " + paciente.getNombre()
                    + " solo puede asignarse a un medico general.");
        }
        if (paciente instanceof PacienteEspecialidad && !(medico instanceof MedicoEspecialista)) {
            throw new EspecialidadIncompatibleException(
                    "El paciente de especialidad " + paciente.getNombre()
                    + " solo puede asignarse a un medico especialista.");
        }
        medico.agregarPaciente(paciente);
    }

    /**
     * Asigna un paciente a un enfermero validando especialidad y cupo simultaneo.
     */
    public synchronized void asignarPaciente(Paciente paciente, Enfermero enfermero)
            throws EspecialidadIncompatibleException, CapacidadMaximaException {
        if (paciente == null || enfermero == null) {
            return;
        }
        if (enfermero instanceof EnfermeroEspecialista && paciente instanceof PacienteGeneral) {
            throw new EspecialidadIncompatibleException(
                    "El enfermero especialista " + enfermero.getNombre()
                    + " no atiende pacientes generales.");
        }
        enfermero.agregarPaciente(paciente);
    }

    public synchronized Medico buscarMedico(String cedula) {
        if (cedula == null) {
            return null;
        }
        for (int i = 0; i < this.medicos.size(); i++) {
            if (this.medicos.get(i).getCedula().equalsIgnoreCase(cedula.trim())) {
                return this.medicos.get(i);
            }
        }
        return null;
    }

    public synchronized Enfermero buscarEnfermero(String cedula) {
        if (cedula == null) {
            return null;
        }
        for (int i = 0; i < this.enfermeros.size(); i++) {
            if (this.enfermeros.get(i).getCedula().equalsIgnoreCase(cedula.trim())) {
                return this.enfermeros.get(i);
            }
        }
        return null;
    }

    public synchronized Paciente buscarPaciente(String nombre) {
        if (nombre == null) {
            return null;
        }
        for (int i = 0; i < this.pacientes.size(); i++) {
            if (this.pacientes.get(i).getNombre().equalsIgnoreCase(nombre.trim())) {
                return this.pacientes.get(i);
            }
        }
        return null;
    }

    /**
     * Devuelve una lista con todos los medicos y enfermeros registrados.
     */
    public synchronized ArrayList<hospital.modelo.interfaces.AtencionMedica> getPersonalAtencion() {
        ArrayList<hospital.modelo.interfaces.AtencionMedica> lista = new ArrayList<>();
        lista.addAll(this.medicos);
        lista.addAll(this.enfermeros);
        return lista;
    }

    public String getNombreHospital() {
        return this.nombreHospital;
    }

    public synchronized int getNoMedicos() {
        return this.medicos.size();
    }

    public synchronized int getNoEnfermeros() {
        return this.enfermeros.size();
    }

    public synchronized int getNoPacientes() {
        return this.pacientes.size();
    }

    public synchronized ArrayList<Medico> getMedicos() {
        return new ArrayList<>(this.medicos);
    }

    public synchronized ArrayList<Enfermero> getEnfermeros() {
        return new ArrayList<>(this.enfermeros);
    }

    public synchronized ArrayList<Paciente> getPacientes() {
        return new ArrayList<>(this.pacientes);
    }
}
