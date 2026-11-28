package hospital.modelo.simulacion;

import java.util.Random;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Enfermero;

/**
 * Hilo que representa el tratamiento de un paciente con un enfermero.
 * Permite que un mismo enfermero atienda hasta 3 pacientes al mismo tiempo.
 * @author Equipo 1
 * @version 1.0
 */
public class TareaTratamiento implements Runnable {

    private Paciente paciente;
    private SimulacionHospitalaria simulacion;
    private Random random;

    public TareaTratamiento(Paciente paciente, SimulacionHospitalaria simulacion) {
        this.paciente = paciente;
        this.simulacion = simulacion;
        this.random = new Random();
    }

    @Override
    public void run() {
        try {
            int traslado = 700 + this.random.nextInt(500);
            Thread.sleep(traslado);
        } catch (InterruptedException e) {
            this.simulacion.registrarInterrupcion(
                    "Interrupcion antes del tratamiento de " + this.paciente.getNombre() + ".");
            return;
        }

        Enfermero enfermero = this.simulacion.asignarEnfermeroDisponible(this.paciente);
        if (enfermero == null) {
            return;
        }

        enfermero.darTratamiento(this.paciente);
        this.simulacion.registrarEvento(
                "Enfermero " + enfermero.getNombre() + " (" + enfermero.getEspecialidad()
                + ") inicia tratamiento de " + this.paciente.getNombre()
                + " [" + enfermero.getNoPacientes() + "/" + Enfermero.CAPACIDAD_MAXIMA_PACIENTES + " activos].");

        try {
            int duracion = 13000 + this.random.nextInt(2500);
            Thread.sleep(duracion);
        } catch (InterruptedException e) {
            this.simulacion.liberarEnfermero(enfermero, this.paciente);
            this.simulacion.registrarInterrupcion(
                    "Interrupcion durante el tratamiento de " + this.paciente.getNombre()
                    + " con " + enfermero.getNombre() + ".");
            return;
        }

        this.simulacion.registrarEvento(
                "Enfermero " + enfermero.getNombre() + " finaliza tratamiento de "
                + this.paciente.getNombre() + ".");

        this.paciente.setEstado(Paciente.ESTADO_ATENDIDO);
        this.simulacion.liberarEnfermero(enfermero, this.paciente);
        this.simulacion.registrarEvento(this.paciente.getNombre() + " finaliza su atencion.");
        this.simulacion.registrarPacienteAtendido();
    }
}
