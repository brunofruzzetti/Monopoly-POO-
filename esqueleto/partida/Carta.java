package partida;

import java.util.ArrayList;
import monopoly.Casilla;
import monopoly.Juego;
import monopoly.Parking;
import monopoly.Tablero;
import monopoly.Valor;

public abstract class Carta {
    private int id;
    private String descripcion;

    public Carta(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public abstract boolean accionar(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero);

    protected void moverConPasoPorSalida(Jugador jugador, Casilla destino, Tablero tablero) {
        int posOrigen = jugador.getAvatar().getLugar().getPosicion();
        int posDestino = destino.getPosicion();

        if (posDestino < posOrigen) {
            jugador.sumarFortuna(Valor.SUMA_VUELTA);
            jugador.setVueltas(jugador.getVueltas() + 1);
            jugador.getEstadisticas().sumarPasarSalida(Valor.SUMA_VUELTA);
            Juego.consola.imprimir(jugador.getNombre() + " pasa por la casilla de Salida y cobra " + (long) Valor.SUMA_VUELTA + " euros.");
        }
        jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
        jugador.getAvatar().setLugar(destino);
        destino.anhadirAvatar(jugador.getAvatar());
        Juego.consola.imprimir(jugador.getNombre() + " se desplaza hasta " + destino.getNombre() + ".");
    }

    protected boolean cobrarOForzarHipoteca(Jugador jugador, Tablero tablero, float cantidad, String motivo) {
        if (jugador.getFortuna() < cantidad) {
            jugador.setDeuda(cantidad, null);
            Juego.consola.imprimir(jugador.getNombre() + " no tiene suficiente dinero para pagar " + (long) cantidad + "€. Debe hipotecar una propiedad.");
            return false;
        }
        jugador.sumarGastos(cantidad);
        jugador.getEstadisticas().sumarPagoTasasImpuestos(cantidad);
        Casilla parking = tablero.encontrar_casilla("Parking");
        if (parking instanceof Parking) {
            ((Parking) parking).sumarValor(cantidad);
        }
        Juego.consola.imprimir(jugador.getNombre() + " paga " + (long) cantidad + "€ por " + motivo + ".");
        return true;
    }
}