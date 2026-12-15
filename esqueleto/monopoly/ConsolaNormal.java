package monopoly;

import java.util.Scanner;

/*
 * Implementación de Consola que escribe con System.out y lee con Scanner.
 * Es el único sitio del programa donde se usa System.out directamente.
 */
public class ConsolaNormal implements Consola {

    private final Scanner scanner = new Scanner(System.in);

    //Se llama a System.out en cada llamada (no se guarda), para poder redirigir la salida con System.setOut.
    @Override
    public void imprimir(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public String leer(String descripcion) {
        System.out.print(descripcion);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }
}
