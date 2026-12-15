package monopoly;

/*
 * Nivel 3. No se puede construir o vender un edificio: la casilla no es un solar, no es del jugador,
 * falta el grupo completo o se incumple alguna regla de edificación.
 */
public class EdificacionException extends AccionNoPermitidaException {
    public EdificacionException(String mensaje) {
        super(mensaje);
    }
}
