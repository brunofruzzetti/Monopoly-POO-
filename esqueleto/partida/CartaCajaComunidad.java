package partida;

import java.util.ArrayList;
import monopoly.Casilla;
import monopoly.Juego;
import monopoly.Tablero;
import monopoly.Valor;

public class CartaCajaComunidad extends Carta {

    public CartaCajaComunidad(int id, String descripcion) {
        super(id, descripcion);
    }

    @Override
    public boolean accionar(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero) {
        Juego.consola.imprimir(jugador.getNombre() + ", elige una carta: " + getId() + ".");
        Juego.consola.imprimir("Accion: " + getDescripcion());

        switch (getId()) {
            case 1:
                return cobrarOForzarHipoteca(jugador, tablero, 500000f, "fin de semana en un balneario");

            case 2:
                jugador.encarcelar(tablero.getPosiciones());
                Juego.consola.imprimir(jugador.getNombre() + " va directamente a la carcel.");
                return true;

            case 3:
                Casilla salida = tablero.encontrar_casilla("Salida");
                jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
                jugador.getAvatar().setLugar(salida);
                salida.anhadirAvatar(jugador.getAvatar());
                jugador.sumarFortuna(Valor.SUMA_VUELTA);
                jugador.setVueltas(jugador.getVueltas() + 1);
                jugador.getEstadisticas().sumarPasarSalida(Valor.SUMA_VUELTA);
                Juego.consola.imprimir(jugador.getNombre() + " se coloca en la Salida y cobra 2.000.000€.");
                return true;

            case 4:
                jugador.sumarFortuna(500000f);
                jugador.getEstadisticas().sumarPremios(500000f);
                Juego.consola.imprimir(jugador.getNombre() + " recibe 500000€ de Hacienda.");
                return true;

            case 5:
                Casilla retrocedo = tablero.encontrar_casilla("Solar1");
                jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
                jugador.getAvatar().setLugar(retrocedo);
                retrocedo.anhadirAvatar(jugador.getAvatar());
                Juego.consola.imprimir(jugador.getNombre() + " retrocede hasta Solar1.");
                return retrocedo.evaluarCasilla(jugador, banca, 0, tablero, jugadores);

            case 6:
                Casilla solar20 = tablero.encontrar_casilla("Solar20");
                moverConPasoPorSalida(jugador, solar20, tablero);
                return solar20.evaluarCasilla(jugador, banca, 0, tablero, jugadores);

            default:
                return true;
        }
    }
}