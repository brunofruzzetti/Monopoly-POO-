package partida;

import java.util.ArrayList;

import monopoly.Casilla;
import monopoly.Parking;
import monopoly.Tablero;
import monopoly.Valor;

public class Carta {
    private int id;
    private String tipo; // Suerte o Comunidad
    private String descripcion;

    public Carta(int id, String tipo, String descripcion){
        this.id = id;
        this.tipo = tipo;
        this.descripcion = descripcion;
    }

    public int getId(){
        return id;
    }
    public String getTipo(){
        return tipo;
    }
    public String getDescripcion(){
        return descripcion;
    }

    // Ejecuta la accion de la carta sobre el jugador actual
    public boolean accionar(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero){
        System.out.println(jugador.getNombre() + ", elige una carta: " + id + ".");
        System.out.println("Accion: " + descripcion);

        if (tipo.equalsIgnoreCase("Suerte")){
            return accionarSuerte(jugador, banca, jugadores, tablero);
        } else {
            return accionarComunidad(jugador, banca, jugadores, tablero);
        }
    }

    // ACCIONES DE CARTAS DE SUERTE (DE 1 A 7)
    private boolean accionarSuerte(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero){
        switch(id){
            case 1:
                Casilla destino = tablero.encontrar_casilla("Solar19");
                moverConPasoPorSalida(jugador, destino, tablero);
                return destino.evaluarCasilla(jugador, banca, 0, tablero, jugadores);
        
            case 2:
                jugador.encarcelar(tablero.getPosiciones());
                System.out.println(jugador.getNombre() + " va directamente a la carcel.");
                return true;
            case 3:
                jugador.sumarFortuna(1000000f);
                jugador.getEstadisticas().sumarPremios(1000000f);
                System.out.println(jugador.getNombre() + " recibe 1000000€.");
                return true;
            case 4:
                float cuota = 250000f;
                int otros = jugadores. size() - 1;
                float total = cuota * otros;
                if (jugador.getFortuna() < total){
                    System.out.println(jugador.getNombre() + " no tiene suficiente dinero para pagar a todos (" + (long) total + "€.) Debe hipotecar una propiedad.");
                    return false;
                }
                jugador.sumarGastos(total);
                for (Jugador j : jugadores) {
                    if (j != jugador) {
                        j.sumarFortuna(cuota);
                    }
                }
                System.out.println(jugador.getNombre() + " paga 250000€ a cada jugador");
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
                System.out.println(jugador.getNombre() + " retrocede hasta " + retroceso.getNombre() + ".");
                return retroceso.evaluarCasilla(jugador, banca, 0, tablero, jugadores);
            case 6: 
                return cobrarOForzarHipoteca(jugador, tablero, 150000f, "multa");
            case 7:
                Casilla transporte = buscarTransporteMasCercano(jugador.getAvatar().getLugar() , tablero);
                moverConPasoPorSalida(jugador, transporte, tablero);
                if (transporte.getDuenho() == banca) {
                    System.out.println(transporte.getNombre() + " no tiene dueño. Puedes comprarla si lo deseas.");
                    return true;
                } else if (transporte.getDuenho() != jugador) {
                    float doble = Valor.ALQUILER_TRANSPORTE * 2.0f;
                    if (jugador.getFortuna() < doble){
                        jugador.setDeuda(doble, transporte.getDuenho());
                        System.out.println(jugador.getNombre() + " no tiene suficiente dinero para pagar el alquiler (" + (long) doble + "€ de alquiler).");
                        return false;
                    }
                    jugador.sumarGastos(doble);
                    transporte.getDuenho().sumarFortuna(doble);
                    jugador.getEstadisticas().sumarPagoAlquileres(doble);
                    transporte.getDuenho().getEstadisticas().sumarCobroAlquileres(doble);
                    transporte.sumarDineroAcumulado(doble);
                    System.out.println(jugador.getNombre() + " paga " + (long) doble + "€ de alquiler a " + transporte.getDuenho().getNombre() + ".");
                    return true;
                }
                return true;
            default:
                return true;
    }
}

    // CARTAS DE CAJA DE COMUNIDAD (1 A 6)
    private boolean accionarComunidad(Jugador jugador, Jugador banca, ArrayList<Jugador> jugadores, Tablero tablero) {
        switch (id){
            case 1:
                return cobrarOForzarHipoteca(jugador, tablero, 500000f, "fin de semana en un balneario");
            case 2:
                jugador.encarcelar(tablero.getPosiciones());
                System.out.println(jugador.getNombre() + " va directamente a la carcel.");
                return true;
            case 3:
                Casilla salida = tablero.encontrar_casilla("Salida");
                jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
                jugador.getAvatar().setLugar(salida);
                salida.anhadirAvatar(jugador.getAvatar());
                jugador.sumarFortuna(Valor.SUMA_VUELTA);
                jugador.setVueltas(jugador.getVueltas() + 1);
                jugador.getEstadisticas().sumarPasarSalida(Valor.SUMA_VUELTA);
                System.out.println(jugador.getNombre() + " se coloca en la Salida y cobra 2.000.000€.");
                return true;
            case 4:
                jugador.sumarFortuna(500000f);
                jugador.getEstadisticas().sumarPremios(500000f);
                System.out.println(jugador.getNombre() + " recibe 500000€ de Hacienda.");
                return true;
            case 5:
                Casilla retrocedo = tablero.encontrar_casilla("Solar1");
                jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
                jugador.getAvatar().setLugar(retrocedo);
                retrocedo.anhadirAvatar(jugador.getAvatar());
                System.out.println(jugador.getNombre() + " retrocede hasta Solar1.");
                return retrocedo.evaluarCasilla(jugador, banca, 0, tablero, jugadores);
            case 6:
                Casilla solar20 = tablero.encontrar_casilla("Solar20");
                moverConPasoPorSalida(jugador, solar20, tablero);
                return solar20.evaluarCasilla(jugador, banca, 0, tablero, jugadores);
            default:
                return true;
        }
    }


    private void moverConPasoPorSalida(Jugador jugador, Casilla destino, Tablero tablero) {
        int posOrigen = jugador.getAvatar().getLugar().getPosicion();
        int posDestino = destino.getPosicion();

        if (posDestino < posOrigen) {
            jugador.sumarFortuna(Valor.SUMA_VUELTA);
            jugador.setVueltas(jugador.getVueltas() + 1);
            jugador.getEstadisticas().sumarPasarSalida(Valor.SUMA_VUELTA);
            System.out.println(jugador.getNombre() + " pasa por la casilla de Salida y cobra " + (long) Valor.SUMA_VUELTA + " euros.");
        }
        jugador.getAvatar().getLugar().eliminarAvatar(jugador.getAvatar());
        jugador.getAvatar().setLugar(destino);
        destino.anhadirAvatar(jugador.getAvatar());
        System.out.println(jugador.getNombre() + " se desplaza hasta " + destino.getNombre() + ".");
    }

    private Casilla buscarTransporteMasCercano(Casilla actual, Tablero tablero) {
        int pos = actual.getPosicion();
        int[] posTransportes = {6,16,26,36};
        int menorDistancia = 50;
        int targetPos = posTransportes[0];

        for (int p : posTransportes) {
            int dist;

            // ¿El transporte está delante de nosotros?
            if (p >= pos) {
                dist = p - pos;
            } else {
                // Si está detrás en número, hay que completar la vuelta
                dist = (40 - pos) + p;
            }
            // Si encontramos un transporte más cercano, nos lo guardamos
            if (dist > 0 && dist < menorDistancia) {
                menorDistancia = dist;
                targetPos = p;
            }
        }
        return tablero.getCasilla(targetPos);
    }

    private boolean cobrarOForzarHipoteca(Jugador jugador, Tablero tablero, float cantidad, String motivo) {
        if (jugador.getFortuna() < cantidad) {
            jugador.setDeuda(cantidad, null);
            System.out.println(jugador.getNombre() + " no tiene suficiente dinero para pagar " + (long) cantidad + "€. Debe hipotecar una propiedad.");
            return false;
        }
        jugador.sumarGastos(cantidad);
        jugador.getEstadisticas().sumarPagoTasasImpuestos(cantidad);
        Casilla parking = tablero.encontrar_casilla("Parking");
        if (parking instanceof Parking) {
            ((Parking) parking).sumarValor(cantidad);
        }
        System.out.println(jugador.getNombre() + " paga " + (long) cantidad + "€ por " + motivo + ".");
        return true;
    }
}
