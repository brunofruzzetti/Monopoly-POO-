package monopoly;

/*
 * Nivel 3. Error al proponer, aceptar o eliminar un trato.
 * Guarda la operación que se estaba haciendo para que el bucle principal
 * pueda explicar qué trato no se ha podido realizar.
 */
public class TratoException extends AccionNoPermitidaException {

    public enum Operacion { PROPONER, ACEPTAR, ELIMINAR }

    private Operacion operacion = Operacion.PROPONER;

    public TratoException(String mensaje) {
        super(mensaje);
    }

    public Operacion getOperacion() {
        return operacion;
    }

    public void setOperacion(Operacion operacion) {
        this.operacion = operacion;
    }
}
