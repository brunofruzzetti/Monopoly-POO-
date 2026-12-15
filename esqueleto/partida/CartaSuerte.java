package partida;

import java.util.ArrayList;
import monopoly.Casilla;
import monopoly.Juego;
import monopoly.Tablero;
import monopoly.Valor;

public class CartaSuerte extends Carta {

    public CartaSuerte(int id, String descripcion) {
        super(id, descripcion);
    }

    @Override
    public boolean accionar(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero) {
        Juego.consola.imprimir(jugador.getNombre() + ", elige una carta: " + getId() + ".");
        Juego.consola.imprimir("Accion: " + getDescripcion());

        switch (getId()) {
            case 1:
                Casilla destino = tablero.encontrar_casilla("Solar19");
                moverConPasoPorSalida(jugador, destino, tablero);
                return destino.evaluarCasilla(jugador, banca, 0, tablero, jugadores);

            case 2:
                jugador.encarcelar(tablero.getPosiciones());
                Juego.consola.imprimir(jugador.getNombre() + " va directamente a la carcel.");
                return true;

            case 3:
                jugador.sumarFortuna(1000000f);
                jugador.getEstadisticas().sumarPremios(1000000f);
                Juego.consola.imprimir(jugador.getNombre() + " recibe 1000000€.");
                return true;

            case 4:
                float cuota = 250000f;
                int otros = jugadores.size() - 1;
                float total = cuota * otros;
                if (jugador.getFortuna() < total) {
                    Juego.consola.imprimir(jugador.getNombre() + " no tiene suficiente dinero para pagar a todos (" + (long) total + "€.) Debe hipotecar una propiedad.");
                    return false;
                }
                jugador.sumarGastos(total);
                for (Jugador j : jugadores) {
                    if (j != jugador) {
                        j.sumarFortuna(cuota);
                    }
                }
                Juego.consola.imprimir(jugador.getNombre() + " paga 250000€ a cada jugador");
                return true;

            case 5:
                int posActual = jugador.getAvatar().getLugar().getPosicion();
                int nuevaPos = posActual - 3;
                if (nuevaPos < 1) {
                    nuevaPos += 40;
                }
                Casilla retroceso = tablero.getCasilla(nuevaPos);
                jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
                jugador.getAvatar().setLugar(retroceso);
                retroceso.anhadirAvatar(jugador.getAvatar());
                Juego.consola.imprimir(jugador.getNombre() + " retrocede hasta " + retroceso.getNombre() + ".");
                return retroceso.evaluarCasilla(jugador, banca, 0, tablero, jugadores);

            case 6:
                return cobrarOForzarHipoteca(jugador, tablero, 150000f, "multa");

            case 7:
                Casilla transporte = buscarTransporteMasCercano(jugador.getAvatar().getLugar(), tablero);
                moverConPasoPorSalida(jugador, transporte, tablero);
                if (transporte.getDuenho() == banca) {
                    Juego.consola.imprimir(transporte.getNombre() + " no tiene dueño. Puedes comprarla si lo deseas.");
                    return true;
                } else if (transporte.getDuenho() != jugador) {
                    float doble = Valor.ALQUILER_TRANSPORTE * 2.0f;
                    if (jugador.getFortuna() < doble) {
                        jugador.setDeuda(doble, transporte.getDuenho());
                        Juego.consola.imprimir(jugador.getNombre() + " no tiene suficiente dinero para pagar el alquiler (" + (long) doble + "€ de alquiler).");
                        return false;
                    }
                    jugador.sumarGastos(doble);
                    transporte.getDuenho().sumarFortuna(doble);
                    jugador.getEstadisticas().sumarPagoAlquileres(doble);
                    transporte.getDuenho().getEstadisticas().sumarCobroAlquileres(doble);
                    transporte.sumarDineroAcumulado(doble);
                    Juego.consola.imprimir(jugador.getNombre() + " paga " + (long) doble + "€ de alquiler a " + transporte.getDuenho().getNombre() + ".");
                    return true;
                }
                return true;

            default:
                return true;
        }
    }

    private Casilla buscarTransporteMasCercano(Casilla actual, Tablero tablero) {
        int pos = actual.getPosicion();
        int[] posTransportes = {6, 16, 26, 36};
        int menorDistancia = 50;
        int targetPos = posTransportes[0];

        for (int p : posTransportes) {
            int dist = (p >= pos) ? (p - pos) : ((40 - pos) + p);
            if (dist > 0 && dist < menorDistancia) {
                menorDistancia = dist;
                targetPos = p;
            }
        }
        return tablero.getCasilla(targetPos);
    }
}