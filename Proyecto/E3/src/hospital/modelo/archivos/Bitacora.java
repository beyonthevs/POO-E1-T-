package hospital.modelo.archivos;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import hospital.modelo.pacientes.Paciente;

/**
 * Almacena los acontecimientos de una simulacion y genera el archivo .txt de bitacora.
 * @author Equipo 1
 * @version 1.0
 */
public class Bitacora {

    private String nombreHospital;
    private Date fechaInicio;
    private Date fechaFin;
    private ArrayList<String> acontecimientos;

    public Bitacora(String nombreHospital) {
        this.nombreHospital = nombreHospital;
        this.acontecimientos = new ArrayList<>();
    }

    public synchronized void registrarInicio() {
        this.fechaInicio = new Date();
    }

    public synchronized void registrarFin() {
        this.fechaFin = new Date();
    }

    /**
     * Agrega un acontecimiento con su hora actual en el orden en que ocurre.
     */
    public synchronized String registrarEvento(String mensaje) {
        SimpleDateFormat formatoHora = new SimpleDateFormat("HH:mm:ss");
        String linea = "[" + formatoHora.format(new Date()) + "] " + mensaje;
        this.acontecimientos.add(linea);
        return linea;
    }

    /**
     * Escribe la bitacora completa en un archivo .txt con nombre unico.
     */
    public synchronized File guardarArchivo(String rutaCarpeta, ArrayList<Paciente> pacientes) throws IOException {
        File carpeta = new File(rutaCarpeta);
        if (!carpeta.exists()) {
            if (!carpeta.mkdirs()) {
                throw new IOException("No se pudo crear el directorio: " + rutaCarpeta);
            }
        }

        SimpleDateFormat formatoNombre = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String base = "bitacora_" + formatoNombre.format(this.fechaFin);
        File archivo = new File(carpeta, base + ".txt");

        int consecutivo = 1;
        while (archivo.exists()) {
            archivo = new File(carpeta, base + "_" + consecutivo + ".txt");
            consecutivo++;
        }

        SimpleDateFormat formatoFechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        FileWriter fw = null;

        try {
            fw = new FileWriter(archivo);
            fw.write("BITACORA DE SIMULACION HOSPITALARIA\n");
            fw.write("Hospital: " + this.nombreHospital + "\n");
            fw.write("Inicio: " + formatoFechaHora.format(this.fechaInicio) + "\n");
            fw.write("Finalizacion: " + formatoFechaHora.format(this.fechaFin) + "\n\n");

            fw.write("ACONTECIMIENTOS REGISTRADOS:\n");
            for (int i = 0; i < this.acontecimientos.size(); i++) {
                fw.write(this.acontecimientos.get(i) + "\n");
            }
            fw.write("\nRESUMEN DE PACIENTES ATENDIDOS:\n");

            int totalAtendidos = 0;
            for (int i = 0; i < pacientes.size(); i++) {
                Paciente p = pacientes.get(i);
                String nomMed = (p.getMedicoAsignado() != null) ? p.getMedicoAsignado().getNombre() : "Ninguno";
                String nomEnf = (p.getEnfermeroAsignado() != null)
                        ? p.getEnfermeroAsignado().getNombre()
                        : "No requirio tratamiento";
                fw.write("- " + p.getNombre()
                        + " | " + p.getTipoPaciente()
                        + " (" + p.getEspecialidadAtencion() + ")"
                        + " | Medico: " + nomMed
                        + " | Enfermero: " + nomEnf
                        + " | Estado: " + p.getEstado() + "\n");
                if (p.estaAtendido()) {
                    totalAtendidos++;
                }
            }
            fw.write("Total de pacientes atendidos: " + totalAtendidos + "/" + pacientes.size() + "\n");
        } finally {
            if (fw != null) {
                try {
                    fw.close();
                } catch (IOException e) {
                    System.err.println("Error al cerrar el archivo.");
                }
            }
        }

        return archivo;
    }
}
