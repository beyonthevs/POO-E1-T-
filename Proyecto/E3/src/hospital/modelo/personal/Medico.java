package hospital.modelo.personal;

import java.util.ArrayList;
import hospital.modelo.excepciones.CapacidadMaximaException;
import hospital.modelo.excepciones.EspecialidadIncompatibleException;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.sistema.Sistema;

/**
 * Clase base abstracta para los medicos del hospital.
 * @author Equipo 1
 * @version 1.0
 */
public abstract class Medico implements AtencionMedica {

    public static final int CAPACIDAD_MAXIMA_PACIENTES = 10;

    private final String nombre;
    private final String cedula;
    private final String especialidad;
    private ArrayList<Paciente> pacientes;
    private Paciente pacienteEnConsulta;

    public Medico(String nombre, String cedula, String especialidad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            this.nombre = "Sin nombre";
        } else {
            this.nombre = nombre.trim();
        }

        if (cedula == null || cedula.trim().isEmpty()) {
            this.cedula = "Sin cedula";
        } else {
            this.cedula = cedula.trim();
        }

        if (especialidad == null || especialidad.trim().isEmpty()) {
            this.especialidad = "General";
        } else {
            this.especialidad = especialidad.trim();
        }

        this.pacientes = new ArrayList<>();
        this.pacienteEnConsulta = null;
    }

    public boolean registroEnSistema(Sistema sistema) {
        if (sistema == null) {
            return false;
        }
        return sistema.registroMedico(this);
    }

    public synchronized Paciente solicitarPaciente() {
        for (int i = 0; i < this.pacientes.size(); i++) {
            Paciente p = this.pacientes.get(i);
            if (p != null && p.estaPendiente()) {
                return p;
            }
        }
        return null;
    }

    public abstract boolean darConsulta(Paciente paciente);

    @Override
    public synchronized boolean darTratamiento(Paciente paciente) {
        if (paciente == null || getPacienteAsignado(paciente) == null) {
            return false;
        }
        if (this.pacienteEnConsulta == paciente) {
            this.pacienteEnConsulta = null;
        }
        paciente.setEstado(Paciente.ESTADO_EN_TRATAMIENTO);
        return true;
    }

    public synchronized boolean liberarConsulta() {
        if (this.pacienteEnConsulta != null) {
            this.pacienteEnConsulta = null;
            return true;
        }
        return false;
    }

    /**
     * Ordena los pacientes asignados en orden alfabetico descendente.
     */
    @Override
    public synchronized String verListaPacientes() {
        if (this.pacientes.isEmpty()) {
            return "";
        }

        ArrayList<Paciente> copia = new ArrayList<>(this.pacientes);
        for (int i = 0; i < copia.size() - 1; i++) {
            for (int j = 0; j < copia.size() - 1 - i; j++) {
                if (copia.get(j).getNombre().compareToIgnoreCase(copia.get(j + 1).getNombre()) < 0) {
                    Paciente temp = copia.get(j);
                    copia.set(j, copia.get(j + 1));
                    copia.set(j + 1, temp);
                }
            }
        }

        String resultado = "";
        for (int i = 0; i < copia.size(); i++) {
            resultado += copia.get(i).getNombre() + " - " + copia.get(i).getEspecialidadAtencion();
            if (i < copia.size() - 1) {
                resultado += "\n";
            }
        }
        return resultado;
    }

    public synchronized void agregarPaciente(Paciente paciente)
            throws EspecialidadIncompatibleException, CapacidadMaximaException {
        if (paciente == null) {
            return;
        }
        if (!this.especialidad.equalsIgnoreCase(paciente.getEspecialidadAtencion())) {
            throw new EspecialidadIncompatibleException(
                    "El medico " + this.nombre + " (" + this.especialidad
                    + ") no puede atender al paciente " + paciente.getNombre()
                    + " (" + paciente.getEspecialidadAtencion() + ").");
        }
        if (this.pacientes.size() >= CAPACIDAD_MAXIMA_PACIENTES) {
            throw new CapacidadMaximaException(
                    "El medico " + this.nombre + " ya alcanzo su limite de "
                    + CAPACIDAD_MAXIMA_PACIENTES + " pacientes.");
        }
        if (getPacienteAsignado(paciente) == null) {
            this.pacientes.add(paciente);
            paciente.setMedicoAsignado(this);
        }
    }

    public synchronized Paciente getPacienteAsignado(Paciente paciente) {
        if (paciente != null && this.pacientes.contains(paciente)) {
            return paciente;
        }
        return null;
    }

    public String getNombre() {
        return this.nombre;
    }

    public String getCedula() {
        return this.cedula;
    }

    public String getEspecialidad() {
        return this.especialidad;
    }

    public synchronized int getNoPacientes() {
        return this.pacientes.size();
    }

    public synchronized Paciente getPacienteEnConsulta() {
        return this.pacienteEnConsulta;
    }

    protected synchronized void setPacienteEnConsulta(Paciente paciente) {
        this.pacienteEnConsulta = paciente;
    }

    public synchronized ArrayList<Paciente> getPacientes() {
        return new ArrayList<>(this.pacientes);
    }
}
