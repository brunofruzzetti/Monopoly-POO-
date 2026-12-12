package monopoly;

import partida.*;

public class Parking extends Accion {

    private float valor;

    public float getValor() { 
        return valor; 
    }

    public void setValor(float valor) { 
        this.valor = valor; 
    }

    @Override
    public String infoCasilla() {
        String jugadores = "";
        for (Avatar av : getAvatares()) {
            if (!jugadores.isEmpty()) jugadores += ", ";
            jugadores += av.getJugador().getNombre();
        }
        return "{\n"
                + "  bote: " + formato(this.valor) + ",\n"
                + "  jugadores: [" + jugadores + "]\n"
                + "}";
    }

    public Parking(String nombre, int posicion, Jugador duenho) {
        super(nombre, posicion, duenho);
        this.valor = 0;
    }

    public void sumarValor(float suma) {
        this.valor += suma;
    }

    
    
}