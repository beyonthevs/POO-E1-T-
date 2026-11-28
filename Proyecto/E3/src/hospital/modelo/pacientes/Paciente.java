package hospital.modelo.pacientes;

import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.Medico;
import hospital.modelo.sistema.Sistema;

/**
 * Clase base abstracta para los pacientes del hospital.
 * @author Equipo 1
 * @version 1.0
 */
public abstract class Paciente {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_EN_CONSULTA = "EN CONSULTA";
    public static final String ESTADO_ESPERANDO_TRATAMIENTO = "ESPERANDO TRATAMIENTO";
    public static final String ESTADO_EN_TRATAMIENTO = "EN TRATAMIENTO";
    public static final String ESTADO_ATENDIDO = "ATENDIDO";

    private final String nombre;
    private final String especialidadAtencion;
    private String estado;
    private boolean requiereTratamiento;
    private Medico medicoAsignado;
    private Enfermero enfermeroAsignado;

    public Paciente(String nombre, String especialidadAtencion, boolean requiereTratamiento) {
        if (nombre == null || nombre.trim().isEmpty()) {
            this.nombre = "Sin nombre";
        } else {
            this.nombre = nombre.trim();
        }

        if (especialidadAtencion == null || especialidadAtencion.trim().isEmpty()) {
            this.especialidadAtencion = "General";
        } else {
            this.especialidadAtencion = especialidadAtencion.trim();
        }

        this.requiereTratamiento = requiereTratamiento;
        this.estado = ESTADO_PENDIENTE;
    }

    public boolean registroEnSistema(Sistema sistema) {
        if (sistema == null) {
            return false;
        }
        return sistema.registroPaciente(this);
    }

    public abstract boolean solicitarConsulta(Medico medico);

    public abstract String getTipoPaciente();

    public synchronized boolean verTratamiento() {
        return estaEnTratamiento();
    }

    public synchronized boolean estaPendiente() {
        return ESTADO_PENDIENTE.equals(this.estado);
    }

    public synchronized boolean estaEnConsulta() {
        return ESTADO_EN_CONSULTA.equals(this.estado);
    }

    public synchronized boolean estaEnTratamiento() {
        return ESTADO_EN_TRATAMIENTO.equals(this.estado);
    }

    public synchronized boolean estaAtendido() {
        return ESTADO_ATENDIDO.equals(this.estado);
    }

    public String getNombre() {
        return this.nombre;
    }

    public String getEspecialidadAtencion() {
        return this.especialidadAtencion;
    }

    public synchronized String getEstado() {
        return this.estado;
    }

    public synchronized void setEstado(String nuevoEstado) {
        if (nuevoEstado == null) {
            return;
        }
        String limpio = nuevoEstado.trim().toUpperCase();
        if (limpio.equals(ESTADO_PENDIENTE)
                || limpio.equals(ESTADO_EN_CONSULTA)
                || limpio.equals(ESTADO_ESPERANDO_TRATAMIENTO)
                || limpio.equals(ESTADO_EN_TRATAMIENTO)
                || limpio.equals(ESTADO_ATENDIDO)) {
            this.estado = limpio;
        }
    }

    public boolean requiereTratamiento() {
        return this.requiereTratamiento;
    }

    public synchronized Medico getMedicoAsignado() {
        return this.medicoAsignado;
    }

    public synchronized void setMedicoAsignado(Medico medicoAsignado) {
        this.medicoAsignado = medicoAsignado;
    }

    public synchronized Enfermero getEnfermeroAsignado() {
        return this.enfermeroAsignado;
    }

    public synchronized void setEnfermeroAsignado(Enfermero enfermeroAsignado) {
        this.enfermeroAsignado = enfermeroAsignado;
    }
}
