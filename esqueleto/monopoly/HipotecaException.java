package monopoly;

/*
 * Nivel 3. No se puede hipotecar o deshipotecar la propiedad: no es del jugador,
 * ya está hipotecada, no lo está, tiene edificios o es de un tipo que no se hipoteca.
 */
public class HipotecaException extends AccionNoPermitidaException {
    public HipotecaException(String mensaje) {
        super(mensaje);
    }
}
