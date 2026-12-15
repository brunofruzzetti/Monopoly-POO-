package monopoly;

/*
 * Nivel 2. El comando se refiere a algo que no existe en la partida:
 * un jugador, una casilla, un avatar, un grupo o un fichero.
 */
public class NoExisteException extends MonopolyException {
    public NoExisteException(String mensaje) {
        super(mensaje);
    }
}
