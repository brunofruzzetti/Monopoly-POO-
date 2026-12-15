package monopoly;

/*
 * Nivel 2. La acción está bien escrita, pero las reglas del juego no permiten realizarla ahora.
 * Es la raíz de los errores concretos del nivel 3.
 */
public class AccionNoPermitidaException extends MonopolyException {
    public AccionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
