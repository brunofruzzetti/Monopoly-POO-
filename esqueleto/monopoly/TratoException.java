package monopoly;

/*
 * Error al proponer, aceptar o eliminar un trato.
 * Cuando se haga la jerarquía de excepciones (requisito 29) se puede cambiar
 * "extends Exception" por la excepción padre que corresponda.
 */
public class TratoException extends Exception {
    public TratoException(String mensaje) {
        super(mensaje);
    }
}
