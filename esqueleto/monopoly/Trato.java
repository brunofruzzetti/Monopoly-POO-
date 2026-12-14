package monopoly;

import partida.Jugador;

/*
 * Trato entre dos jugadores. El jugador que propone ofrece una propiedad y/o dinero
 * y pide a cambio una propiedad y/o dinero al jugador que recibe la propuesta.
 * Formas admitidas:
 *   cambiar (propiedad1, propiedad2)
 *   cambiar (propiedad1, dinero)
 *   cambiar (dinero, propiedad1)
 *   cambiar (propiedad1, propiedad2 y dinero)
 *   cambiar (propiedad1 y dinero, propiedad2)
 */
public class Trato {

    private static int contador = 0; //Para generar los ids trato1, trato2...

    private String id; //Se asigna al registrar el trato, para no gastar ids con tratos rechazados.
    private final Jugador propone;   //Jugador que propone el trato.
    private final Jugador recibe;    //Jugador al que se le propone.
    private final Propiedad propiedadOfrecida;  //Propiedad que da quien propone (puede ser null).
    private final float dineroOfrecido;         //Dinero que da quien propone (0 si no da).
    private final Propiedad propiedadPedida;    //Propiedad que da quien recibe (puede ser null).
    private final float dineroPedido;           //Dinero que da quien recibe (0 si no da).

    public Trato(Jugador propone, Jugador recibe, Propiedad propiedadOfrecida, float dineroOfrecido,
                 Propiedad propiedadPedida, float dineroPedido) {
        this.propone = propone;
        this.recibe = recibe;
        this.propiedadOfrecida = propiedadOfrecida;
        this.dineroOfrecido = dineroOfrecido;
        this.propiedadPedida = propiedadPedida;
        this.dineroPedido = dineroPedido;
    }

    public String getId() { return id; }

    //Da id al trato cuando se acepta como propuesta válida.
    public void asignarId() {
        contador++;
        this.id = "trato" + contador;
    }
    public Jugador getPropone() { return propone; }
    public Jugador getRecibe() { return recibe; }
    public Propiedad getPropiedadOfrecida() { return propiedadOfrecida; }
    public float getDineroOfrecido() { return dineroOfrecido; }
    public Propiedad getPropiedadPedida() { return propiedadPedida; }
    public float getDineroPedido() { return dineroPedido; }

    /*
     * Comprueba que el trato se puede llevar a cabo en este momento.
     * Se usa al proponerlo y otra vez al aceptarlo, porque entre medias pueden cambiar
     * los dueños de las propiedades o el dinero de los jugadores.
     */
    public void comprobar() throws TratoException {
        if (propiedadOfrecida != null && !propiedadOfrecida.perteneceAJugador(propone)) {
            throw new TratoException(propiedadOfrecida.getNombre() + " no pertenece a " + propone.getNombre() + ".");
        }
        if (propiedadPedida != null && !propiedadPedida.perteneceAJugador(recibe)) {
            throw new TratoException(propiedadPedida.getNombre() + " no pertenece a " + recibe.getNombre() + ".");
        }
        if (dineroOfrecido > 0 && propone.getFortuna() < dineroOfrecido) {
            throw new TratoException(propone.getNombre() + " no dispone de " + Casilla.formato(dineroOfrecido) + "€.");
        }
        if (dineroPedido > 0 && recibe.getFortuna() < dineroPedido) {
            throw new TratoException(recibe.getNombre() + " no dispone de " + Casilla.formato(dineroPedido) + "€.");
        }
    }

    //Realiza el intercambio. Se debe llamar a comprobar() antes.
    public void ejecutar() {
        if (propiedadOfrecida != null) transferir(propiedadOfrecida, propone, recibe);
        if (propiedadPedida != null) transferir(propiedadPedida, recibe, propone);
        if (dineroOfrecido > 0) {
            propone.sumarFortuna(-dineroOfrecido);
            recibe.sumarFortuna(dineroOfrecido);
        }
        if (dineroPedido > 0) {
            recibe.sumarFortuna(-dineroPedido);
            propone.sumarFortuna(dineroPedido);
        }
    }

    //Pasa una propiedad (con sus edificios e hipoteca) de un jugador a otro.
    private static void transferir(Propiedad p, Jugador origen, Jugador destino) {
        origen.eliminarPropiedad(p);
        destino.anhadirPropiedad(p);
        if (origen.getHipotecas() != null && origen.getHipotecas().contains(p)) {
            origen.eliminarHipoteca(p);
            destino.anhadirHipoteca(p);
        }
        if (p instanceof Solar) {
            for (Edificio e : ((Solar) p).getEdificios()) {
                origen.eliminarEdificio(e);
                destino.anhadirEdificio(e);
                e.setDuenho(destino);
            }
        }
    }

    //Texto de una parte del trato: "Solar1", "300000€" o "Solar1 y 300000€".
    private static String parte(Propiedad p, float dinero) {
        String s = "";
        if (p != null) s += p.getNombre();
        if (dinero > 0) s += (s.isEmpty() ? "" : " y ") + Casilla.formato(dinero) + "€";
        return s;
    }

    public String loQueDaQuienPropone() { return parte(propiedadOfrecida, dineroOfrecido); }
    public String loQueDaQuienRecibe() { return parte(propiedadPedida, dineroPedido); }

    //Mensaje mostrado al proponer: "Luis, ¿te doy Solar14 y tú me das Solar10?"
    public String pregunta() {
        return recibe.getNombre() + ", ¿te doy " + loQueDaQuienPropone() + " y tú me das " + loQueDaQuienRecibe() + "?";
    }

    //Forma corta: "cambiar (Solar14, Solar10)"
    public String descripcion() {
        return "cambiar (" + loQueDaQuienPropone() + ", " + loQueDaQuienRecibe() + ")";
    }

    @Override
    public String toString() {
        return "{\n"
                + "  id: " + id + ",\n"
                + "  jugadorPropone: " + propone.getNombre() + ",\n"
                + "  trato: " + descripcion() + "\n"
                + "}";
    }
}
