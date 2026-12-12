package monopoly;

import partida.*;

public class Especial extends Casilla {

    public Especial(String nombre, int posicion, Jugador duenho) {
        super(nombre, posicion, duenho);
    }

    @Override
    public String infoCasilla() {
        if (getNombre().equalsIgnoreCase("Carcel") || getNombre().equalsIgnoreCase("Cárcel")) {
            String jugadores = "";
            for (Avatar av : getAvatares()) {
                Jugador j = av.getJugador();
                if (j.getEnCarcel()) {
                    if (!jugadores.isEmpty()) jugadores += " ";
                    jugadores += "[" + j.getNombre() + "," + j.getTiradasCarcel() + "]";
                }
            }
            return "{\n"
                    + "  salir: " + formato(Valor.PRECIO_SALIR_CARCEL) + ",\n"
                    + "  jugadores: " + (jugadores.isEmpty() ? "-" : jugadores) + "\n"
                    + "}";
        }
        if (getNombre().equalsIgnoreCase("Salida")) {
            return "{\n"
                    + "  tipo: especial,\n"
                    + "  cobrar: " + formato(Valor.SUMA_VUELTA) + "\n"
                    + "}";
        }
        return super.infoCasilla();
    }
}