package hospital.modelo.simulacion;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import hospital.modelo.archivos.Bitacora;
import hospital.modelo.excepciones.CapacidadMaximaException;
import hospital.modelo.excepciones.EspecialidadIncompatibleException;
import hospital.modelo.excepciones.SimulacionException;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;
import hospital.modelo.pacientes.PacienteGeneral;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.EnfermeroEspecialista;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoEspecialista;
import hospital.modelo.personal.MedicoGeneral;
import hospital.modelo.sistema.Sistema;

/**
 * Controla la preparacion, ejecucion concurrente y finalizacion de la simulacion hospitalaria.
 * @author Equipo 1
 * @version 1.0
 */
public class SimulacionHospitalaria implements Runnable {

    private Sistema sistema;
    private Bitacora bitacora;
    private EscuchaSimulacion escucha;
    private boolean enEjecucion;
    private boolean finalizadaSatisfactoriamente;
    private boolean interrumpida;
    private int pacientesAtendidos;
    private int totalPacientes;
    private ArrayList<Thread> hilosTratamiento;

    public SimulacionHospitalaria(String nombreHospital) {
        this.sistema = new Sistema(nombreHospital);
        this.bitacora = new Bitacora(this.sistema.getNombreHospital());
        this.enEjecucion = false;
        this.finalizadaSatisfactoriamente = false;
        this.interrumpida = false;
        this.pacientesAtendidos = 0;
        this.totalPacientes = 0;
        this.hilosTratamiento = new ArrayList<>();
    }

    public void setEscucha(EscuchaSimulacion escucha) {
        this.escucha = escucha;
    }

    public String getNombreHospital() {
        return this.sistema.getNombreHospital();
    }

    public synchronized boolean estaInterrumpida() {
        return this.interrumpida;
    }

    /**
     * Inicia una nueva simulacion en un hilo separado para no bloquear la interfaz.
     */
    public synchronized void iniciar() throws SimulacionException {
        if (this.enEjecucion) {
            throw new SimulacionException("Ya existe una simulacion en ejecucion.");
        }

        this.enEjecucion = true;
        this.finalizadaSatisfactoriamente = false;
        this.interrumpida = false;
        this.pacientesAtendidos = 0;
        this.hilosTratamiento = new ArrayList<>();

        new Thread(this).start();
    }

    /**
     * Prepara el escenario inicial, lanza los hilos de consulta y supervision,
     * y espera a que concluyan todas las actividades.
     */
    @Override
    public void run() {
        this.sistema = new Sistema(this.sistema.getNombreHospital());
        this.bitacora = new Bitacora(this.sistema.getNombreHospital());
        this.bitacora.registrarInicio();

        registrarEvento("Iniciando simulacion hospitalaria...");

        JefeEnfermeria jefeEnfermeria = cargarDatosHospital();
        this.totalPacientes = this.sistema.getNoPacientes();
        notificarProgreso(0, this.totalPacientes);

        registrarEvento(this.sistema.getNoMedicos() + " medicos registrados.");
        registrarEvento(this.sistema.getNoEnfermeros() + " enfermeros registrados.");
        registrarEvento(this.sistema.getNoPacientes() + " pacientes registrados.");
        registrarEvento("Personal de atencion medica activo: " + this.sistema.getPersonalAtencion().size() + ".");

        asignarPacientesAMedicos();

        ArrayList<Enfermero> enfermeros = this.sistema.getEnfermeros();
        for (int i = 0; i < enfermeros.size(); i++) {
            Enfermero e = enfermeros.get(i);
            if (e != jefeEnfermeria) {
                registrarEvento(jefeEnfermeria.coordinarGuardia(e, "Matutino"));
            }
        }

        // Un hilo por medico para que las consultas ocurran de forma concurrente
        ArrayList<Medico> medicos = this.sistema.getMedicos();
        ArrayList<Thread> hilosMedicos = new ArrayList<>();
        for (int i = 0; i < medicos.size(); i++) {
            Thread hiloMedico = new Thread(new TareaConsulta(medicos.get(i), this));
            hilosMedicos.add(hiloMedico);
            hiloMedico.start();
        }

        // Hilo para la supervision del jefe de enfermeria durante la jornada
        Thread hiloSupervision = crearHiloSupervision(jefeEnfermeria);
        hiloSupervision.start();

        // Esperar primero a que terminen todas las consultas
        try {
            for (int i = 0; i < hilosMedicos.size(); i++) {
                hilosMedicos.get(i).join();
            }

            // Esperar a que terminen todos los tratamientos
            for (int i = 0; i < this.hilosTratamiento.size(); i++) {
                this.hilosTratamiento.get(i).join();
            }

            hiloSupervision.join();
        } catch (InterruptedException e) {
            registrarInterrupcion("El hilo coordinador de la simulacion fue interrumpido.");
        }

        if (!estaInterrumpida()) {
            registrarEvento("Todos los pacientes han sido atendidos.");
            registrarEvento("Simulacion finalizada.");
            this.bitacora.registrarFin();
            synchronized (this) {
                this.finalizadaSatisfactoriamente = true;
                this.enEjecucion = false;
            }
            if (this.escucha != null) {
                this.escucha.onFinalizada();
            }
        } else {
            synchronized (this) {
                this.finalizadaSatisfactoriamente = false;
                this.enEjecucion = false;
            }
            if (this.escucha != null) {
                this.escucha.onError("La simulacion fue interrumpida y no finalizo correctamente.");
            }
        }
    }

    private JefeEnfermeria cargarDatosHospital() {
        Medico m1 = new MedicoGeneral("Carlos Garcia", "MED-101", 1);
        Medico m2 = new MedicoEspecialista("Miguel Ramirez", "MED-202", "Cardiologia", "ESP-901", "Hospital General UNAM");
        Medico m3 = new MedicoEspecialista("Sofia Mendoza", "MED-303", "Pediatria", "ESP-902", "Instituto Nacional de Pediatria");
        Medico m4 = new MedicoEspecialista("Luis Silva", "MED-404", "Traumatologia", "ESP-903", "Hospital de Ortopedia");

        m1.registroEnSistema(this.sistema);
        m2.registroEnSistema(this.sistema);
        m3.registroEnSistema(this.sistema);
        m4.registroEnSistema(this.sistema);

        JefeEnfermeria jefe = new JefeEnfermeria("Elena Morales", "ENF-101", "General", "Enfermeria General", 3);
        Enfermero e2 = new EnfermeroEspecialista("Jorge Torres", "ENF-202", "Cardiologia", "Cuidados Coronarios");
        Enfermero e3 = new EnfermeroEspecialista("Lucia Herrera", "ENF-303", "Pediatria", "Atencion Pediatrica");
        Enfermero e4 = new EnfermeroEspecialista("Diego Castro", "ENF-404", "Traumatologia", "Recuperacion Ortopedica");

        jefe.registroEnSistema(this.sistema);
        e2.registroEnSistema(this.sistema);
        e3.registroEnSistema(this.sistema);
        e4.registroEnSistema(this.sistema);

        // Pacientes iniciales para la jornada
        Paciente[] lista = {
            new PacienteGeneral("Lopez Ana", "Clinica Sur", true),
            new PacienteGeneral("Diaz Luis", "Clinica Norte", true),
            new PacienteGeneral("Rojas Marta", "Clinica Centro", true),
            new PacienteGeneral("Gomez Pedro", "Clinica Oriente", true),
            new PacienteEspecialidad("Cruz Valeria", "Cardiologia", "Arritmia leve", 1, true),
            new PacienteEspecialidad("Nunez Hector", "Cardiologia", "Revision de presion", 2, true),
            new PacienteEspecialidad("Vega Daniela", "Cardiologia", "Chequeo anual", 3, false),
            new PacienteEspecialidad("Flores Mateo", "Pediatria", "Fiebre persistente", 1, true),
            new PacienteEspecialidad("Ortiz Camila", "Pediatria", "Infeccion respiratoria", 2, true),
            new PacienteEspecialidad("Paredes Emiliano", "Pediatria", "Deshidratacion moderada", 1, true),
            new PacienteEspecialidad("Reyes Javier", "Traumatologia", "Esguince de tobillo", 2, true),
            new PacienteEspecialidad("Salazar Paola", "Traumatologia", "Control de fractura", 3, false)
        };

        for (int i = 0; i < lista.length; i++) {
            lista[i].registroEnSistema(this.sistema);
        }

        return jefe;
    }

    private void asignarPacientesAMedicos() {
        ArrayList<Paciente> pacientes = this.sistema.getPacientes();
        ArrayList<Medico> medicos = this.sistema.getMedicos();

        for (int i = 0; i < pacientes.size(); i++) {
            Paciente paciente = pacientes.get(i);
            boolean asignado = false;

            for (int j = 0; j < medicos.size(); j++) {
                Medico medico = medicos.get(j);
                if (medico.getEspecialidad().equalsIgnoreCase(paciente.getEspecialidadAtencion())) {
                    try {
                        this.sistema.asignarPaciente(paciente, medico);
                        registrarEvento("Paciente " + paciente.getNombre()
                                + " asignado al Medico " + medico.getNombre()
                                + " (" + medico.getEspecialidad() + ").");
                        asignado = true;
                        break;
                    } catch (EspecialidadIncompatibleException e) {
                        registrarEvento("Aviso de especialidad: " + e.getMessage());
                    } catch (CapacidadMaximaException e) {
                        registrarEvento("Aviso de capacidad: " + e.getMessage());
                    }
                }
            }

            if (!asignado) {
                registrarEvento("No se encontro medico disponible para " + paciente.getNombre() + ".");
            }
        }
    }

    private Thread crearHiloSupervision(JefeEnfermeria jefe) {
        return new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(11000);
                    if (!estaInterrumpida()) {
                        registrarEvento(jefe.supervisarPersonal(sistema.getEnfermeros()));
                    }
                    Thread.sleep(12000);
                    if (!estaInterrumpida()) {
                        registrarEvento(jefe.supervisarPersonal(sistema.getEnfermeros()));
                    }
                } catch (InterruptedException e) {
                    registrarInterrupcion("La supervision de enfermeria fue interrumpida.");
                }
            }
        });
    }

    public synchronized void lanzarTratamiento(Paciente paciente) {
        Thread hiloTratamiento = new Thread(new TareaTratamiento(paciente, this));
        this.hilosTratamiento.add(hiloTratamiento);
        hiloTratamiento.start();
    }

    /**
     * Busca un enfermero de la especialidad del paciente con lugar libre (maximo 3).
     * Si todos estan ocupados, espera hasta que se libere un lugar.
     */
    public synchronized Enfermero asignarEnfermeroDisponible(Paciente paciente) {
        boolean avisoRegistrado = false;

        while (!this.interrumpida) {
            ArrayList<Enfermero> enfermeros = this.sistema.getEnfermeros();
            String ultimoAvisoCapacidad = null;

            for (int i = 0; i < enfermeros.size(); i++) {
                Enfermero enf = enfermeros.get(i);
                if (enf.getEspecialidad().equalsIgnoreCase(paciente.getEspecialidadAtencion())) {
                    try {
                        this.sistema.asignarPaciente(paciente, enf);
                        return enf;
                    } catch (EspecialidadIncompatibleException e) {
                        registrarEvento("Aviso de especialidad: " + e.getMessage());
                    } catch (CapacidadMaximaException e) {
                        ultimoAvisoCapacidad = e.getMessage();
                    }
                }
            }

            if (ultimoAvisoCapacidad == null) {
                registrarEvento("No hay enfermero compatible para " + paciente.getNombre() + ".");
                return null;
            }

            if (!avisoRegistrado) {
                registrarEvento("Aviso de capacidad: " + ultimoAvisoCapacidad
                        + " " + paciente.getNombre() + " espera un lugar disponible.");
                avisoRegistrado = true;
            }

            try {
                wait();
            } catch (InterruptedException e) {
                registrarInterrupcion("Interrupcion mientras " + paciente.getNombre() + " esperaba enfermero.");
                return null;
            }
        }
        return null;
    }

    public synchronized void liberarEnfermero(Enfermero enfermero, Paciente paciente) {
        enfermero.liberarPaciente(paciente);
        notifyAll();
    }

    public synchronized void registrarEvento(String mensaje) {
        String linea = this.bitacora.registrarEvento(mensaje);
        if (this.escucha != null) {
            this.escucha.onEvento(linea);
        }
    }

    public synchronized void registrarInterrupcion(String mensaje) {
        this.interrumpida = true;
        registrarEvento("ERROR: " + mensaje);
    }

    public synchronized void registrarPacienteAtendido() {
        this.pacientesAtendidos++;
        notificarProgreso(this.pacientesAtendidos, this.totalPacientes);
    }

    private void notificarProgreso(int atendidos, int total) {
        if (this.escucha != null) {
            this.escucha.onProgreso(atendidos, total);
        }
    }

    /**
     * Genera el archivo de bitacora solo cuando la simulacion termino sin errores.
     */
    public synchronized File generarBitacora(String rutaCarpeta) throws SimulacionException, IOException {
        if (!this.finalizadaSatisfactoriamente) {
            throw new SimulacionException(
                    "No se puede generar la bitacora porque la simulacion no ha finalizado satisfactoriamente.");
        }
        return this.bitacora.guardarArchivo(rutaCarpeta, this.sistema.getPacientes());
    }
}
