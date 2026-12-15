package monopoly;

/*
 * Nivel 2. El comando está mal escrito: formato o argumentos incorrectos, valores fuera de rango
 * o comando desconocido. El mensaje explica cómo se debe usar.
 */
public class ComandoInvalidoException extends MonopolyException {
    public ComandoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
