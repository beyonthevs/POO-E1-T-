package hospital.modelo.personal;

import java.util.ArrayList;

/**
 * Representa al jefe de enfermeria, encargado de supervisar y coordinar al personal.
 * @author Equipo 1
 * @version 1.0
 */
public class JefeEnfermeria extends Enfermero {

    private String departamentoCoordinado;
    private int enfermerosBajoMando;

    public JefeEnfermeria(String nombre, String cedula, String especialidad,
                          String departamentoCoordinado, int enfermerosBajoMando) {
        super(nombre, cedula, especialidad);
        if (departamentoCoordinado == null || departamentoCoordinado.trim().isEmpty()) {
            this.departamentoCoordinado = "Sin asignar";
        } else {
            this.departamentoCoordinado = departamentoCoordinado.trim();
        }

        if (enfermerosBajoMando < 0) {
            this.enfermerosBajoMando = 0;
        } else {
            this.enfermerosBajoMando = enfermerosBajoMando;
        }
    }

    /**
     * Revisa la carga actual de cada enfermero y devuelve un resumen de supervision.
     */
    public String supervisarPersonal(ArrayList<Enfermero> listaEnfermeros) {
        if (listaEnfermeros == null || listaEnfermeros.isEmpty()) {
            return "Supervision (" + getNombre() + "): sin enfermeros registrados.";
        }

        String reporte = "Supervision de " + getNombre() + " [" + this.departamentoCoordinado + "]: ";
        for (int i = 0; i < listaEnfermeros.size(); i++) {
            Enfermero e = listaEnfermeros.get(i);
            if (e != null) {
                reporte += e.getNombre() + " (" + e.getEspecialidad() + ": "
                        + e.getNoPacientes() + "/" + Enfermero.CAPACIDAD_MAXIMA_PACIENTES + ")";
                if (i < listaEnfermeros.size() - 1) {
                    reporte += " | ";
                }
            }
        }
        return reporte;
    }

    public String coordinarGuardia(Enfermero enfermero, String turno) {
        if (enfermero == null || turno == null || turno.trim().isEmpty()) {
            return "";
        }
        return getNombre() + " coordino guardia de " + enfermero.getNombre()
                + " en turno " + turno.trim() + ".";
    }

    public String getDepartamentoCoordinado() {
        return this.departamentoCoordinado;
    }

    public int getEnfermerosBajoMando() {
        return this.enfermerosBajoMando;
    }

    @Override
    public String getDescripcionAtencion() {
        return "Jefatura de Enfermeria - Depto: " + this.departamentoCoordinado;
    }
}
