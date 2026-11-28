package hospital.modelo.personal;

import java.util.ArrayList;
import hospital.modelo.excepciones.CapacidadMaximaException;
import hospital.modelo.excepciones.EspecialidadIncompatibleException;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.sistema.Sistema;

/**
 * Clase base abstracta para el personal de enfermeria del hospital.
 * @author Equipo 1
 * @version 1.0
 */
public abstract class Enfermero implements AtencionMedica {

    public static final int CAPACIDAD_MAXIMA_PACIENTES = 3;

    private final String nombre;
    private final String cedula;
    private final String especialidad;
    private ArrayList<Paciente> pacientes;

    public Enfermero(String nombre, String cedula, String especialidad) {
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
    }

    public boolean registroEnSistema(Sistema sistema) {
        if (sistema == null) {
            return false;
        }
        return sistema.registroEnfermero(this);
    }

    @Override
    public synchronized boolean darTratamiento(Paciente paciente) {
        if (paciente == null || getPacienteAsignado(paciente) == null) {
            return false;
        }
        if (paciente.estaEnConsulta()) {
            return false;
        }
        paciente.setEstado(Paciente.ESTADO_EN_TRATAMIENTO);
        return true;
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
                    "El enfermero " + this.nombre + " (" + this.especialidad
                    + ") no puede atender al paciente " + paciente.getNombre()
                    + " (" + paciente.getEspecialidadAtencion() + ").");
        }
        if (this.pacientes.size() >= CAPACIDAD_MAXIMA_PACIENTES) {
            throw new CapacidadMaximaException(
                    "El enfermero " + this.nombre + " ya atiende a "
                    + CAPACIDAD_MAXIMA_PACIENTES + " pacientes simultaneos.");
        }
        if (getPacienteAsignado(paciente) == null) {
            this.pacientes.add(paciente);
            paciente.setEnfermeroAsignado(this);
        }
    }

    /**
     * Libera el lugar del paciente cuando concluye su tratamiento.
     */
    public synchronized void liberarPaciente(Paciente paciente) {
        if (paciente != null) {
            this.pacientes.remove(paciente);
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
}
