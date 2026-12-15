package monopoly;

/*
 * Interfaz que declara cómo se muestran mensajes al usuario y cómo se le piden datos.
 * Es la única vía de entrada y salida del programa: ninguna otra clase debe usar
 * System.out ni Scanner directamente.
 */
public interface Consola {

    //Muestra un mensaje al usuario (seguido de un salto de línea).
    void imprimir(String mensaje);

    /*Muestra una descripción al usuario y espera a que introduzca un dato.
     * Devuelve lo escrito como String, o null si ya no hay más entrada (fin de fichero).
     */
    String leer(String descripcion);
}
