package hospital.modelo.simulacion;

/**
 * Interfaz para recibir avisos de la simulacion.
 * @author Equipo 1
 * @version 1.0
 */
public interface EscuchaSimulacion {

    void onEvento(String mensaje);

    void onProgreso(int atendidos, int total);

    void onFinalizada();

    void onError(String mensaje);
}
