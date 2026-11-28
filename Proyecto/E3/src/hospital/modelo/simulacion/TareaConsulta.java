package hospital.modelo.simulacion;

import java.util.ArrayList;
import java.util.Random;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Medico;

/**
 * Hilo que ejecuta las consultas de un medico de una en una.
 * @author Equipo 1
 * @version 1.0
 */
public class TareaConsulta implements Runnable {

    private Medico medico;
    private SimulacionHospitalaria simulacion;
    private Random random;

    public TareaConsulta(Medico medico, SimulacionHospitalaria simulacion) {
        this.medico = medico;
        this.simulacion = simulacion;
        this.random = new Random();
    }

    @Override
    public void run() {
        ArrayList<Paciente> lista = this.medico.getPacientes();

        for (int i = 0; i < lista.size(); i++) {
            if (this.simulacion.estaInterrumpida()) {
                break;
            }

            Paciente paciente = lista.get(i);

            try {
                int esperaInicio = 600 + this.random.nextInt(600);
                Thread.sleep(esperaInicio);
            } catch (InterruptedException e) {
                this.simulacion.registrarInterrupcion(
                        "Interrupcion antes de la consulta de " + paciente.getNombre()
                        + " con " + this.medico.getNombre() + ".");
                return;
            }

            boolean iniciada = paciente.solicitarConsulta(this.medico);
            if (!iniciada) {
                continue;
            }

            this.simulacion.registrarEvento(
                    "Medico " + this.medico.getNombre() + " (" + this.medico.getEspecialidad()
                    + ") inicia consulta de " + paciente.getNombre() + ".");

            try {
                int duracion = 2000 + this.random.nextInt(800);
                Thread.sleep(duracion);
            } catch (InterruptedException e) {
                this.medico.liberarConsulta();
                this.simulacion.registrarInterrupcion(
                        "Interrupcion durante la consulta de " + paciente.getNombre()
                        + " con " + this.medico.getNombre() + ".");
                return;
            }

            this.medico.liberarConsulta();
            this.simulacion.registrarEvento(
                    "Medico " + this.medico.getNombre() + " finaliza consulta de "
                    + paciente.getNombre() + ".");

            if (paciente.requiereTratamiento()) {
                paciente.setEstado(Paciente.ESTADO_ESPERANDO_TRATAMIENTO);
                this.simulacion.registrarEvento(
                        paciente.getNombre() + " requiere tratamiento ("
                        + paciente.getEspecialidadAtencion() + ").");
                this.simulacion.lanzarTratamiento(paciente);
            } else {
                paciente.setEstado(Paciente.ESTADO_ATENDIDO);
                this.simulacion.registrarEvento(
                        paciente.getNombre() + " finaliza su atencion (sin requerir tratamiento).");
                this.simulacion.registrarPacienteAtendido();
            }
        }
    }
}
