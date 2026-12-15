package monopoly;

/*
 * Nivel 1 de la jerarquía de excepciones: raíz de todos los errores del juego.
 * Es una excepción comprobada: los métodos que puedan lanzarla deben declararlo con throws,
 * y se captura en el bucle principal para mostrarle el error al usuario.
 */
public class MonopolyException extends Exception {
    public MonopolyException(String mensaje) {
        super(mensaje);
    }
}
