package monopoly;

/*
 * Nivel 3. No se puede comprar la propiedad: ya pertenece a otro jugador,
 * no es comprable o el avatar del jugador no está en la casilla.
 */
public class PropiedadNoDisponibleException extends AccionNoPermitidaException {
    public PropiedadNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
