package monopoly;

/*
 * Nivel 3. La acción no es posible en el estado actual de la partida: faltan jugadores,
 * el jugador ya ha tirado o aún no ha tirado, tiene deudas pendientes, no está en la cárcel...
 */
public class EstadoPartidaException extends AccionNoPermitidaException {
    public EstadoPartidaException(String mensaje) {
        super(mensaje);
    }
}
