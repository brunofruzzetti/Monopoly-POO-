package monopoly;

import java.util.ArrayList;
import partida.Carta;
import partida.Jugador;

public class CajaComunidad extends Accion {

    public CajaComunidad(String nombre, int posicion, Jugador duenho) {
        super(nombre, posicion, duenho);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Tablero tablero, ArrayList<Jugador> jugadores) {
        Carta carta = tablero.sacarCartaComunidad();
        return carta.accionar(actual, banca, jugadores, tablero);
    }
}