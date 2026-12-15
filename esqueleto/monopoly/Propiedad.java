package monopoly;

import partida.*;

public abstract class Propiedad extends Casilla {
    private float valor; //Valor de esa casilla (en la mayoría será valor de compra, en la casilla parking se usará como el bote).
    private float impuesto; //Cantidad a pagar por caer en la casilla: el alquiler en solares/servicios/transportes o impuestos.
    private float hipoteca; //Valor otorgado por hipotecar una casilla
    private boolean hipotecada; //Esta hipotecada o no una casilla
    private Grupo grupo; //Grupo al que pertenece la casilla (si es solar).

    private Jugador jugadorActual;
    private int ultimaTirada;

    public float getValor() {
        return valor;
    }

    public float getImpuesto() {
        return impuesto;
    }

    public float getHipoteca() {
        return hipoteca;
    }

    public boolean isHipotecada() {
    return hipotecada;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public Jugador getJugadorActual() { return jugadorActual; }
    public int getUltimaTirada() { return ultimaTirada; }

    public void setValor(float valor) {
        this.valor = valor;
    }

    public void setImpuesto(float impuesto) {
        this.impuesto = impuesto;
    }

    public void setHipoteca(float hipoteca) {
        this.hipoteca = hipoteca;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Propiedad(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, duenho);
        this.valor = valor;
        this.hipotecada = false;
    }
    // Metodos obligatorios
    public boolean perteneceAJugador(Jugador jugador) {
        return getDuenho() != null && getDuenho() == jugador;
    }

    public abstract boolean alquiler();

    public abstract float valor();

    @Override
    public String infoCasilla() {
        String propietario = (getDuenho() == null) ? "-" : getDuenho().getNombre();
        String tipoStr = (this instanceof Transporte) ? "transporte" : "servicios";
        return "{\n"
                + "  tipo: " + tipoStr + ",\n"
                + "  propietario: " + propietario + ",\n"
                + "  valor: " + formato(this.valor) + ",\n"
                + "  alquiler: " + formato(this.impuesto) + "\n"
                + "}";
    }

    public void comprar(Jugador jugador) throws PropiedadNoDisponibleException, SaldoInsuficienteException {
        if (getDuenho() == null || !getDuenho().getNombre().equalsIgnoreCase("banca")) {
            throw new PropiedadNoDisponibleException("La casilla " + getNombre() + " ya pertenece a "
                    + (getDuenho() == null ? "nadie" : getDuenho().getNombre()) + ".");
        }
        if (!estaAvatar(jugador.getAvatar())){
            throw new PropiedadNoDisponibleException("El avatar de " + jugador.getNombre() + " no está en la casilla " + getNombre() + ".");
        }
        if (jugador.getFortuna() < this.valor) {
            throw new SaldoInsuficienteException(jugador.getNombre() + " no tiene dinero suficiente para comprar " + getNombre() + ".");
        }
        Jugador banca = getDuenho();
        jugador.sumarGastos(this.valor);
        banca.sumarFortuna((this.valor));
        banca.eliminarPropiedad(this);
        jugador.anhadirPropiedad(this);
        jugador.getEstadisticas().sumarDineroInvertido(this.valor);
        Juego.consola.imprimir("El jugador " + jugador.getNombre() + " compra la casilla " + getNombre() + " por "
                + formato(this.valor) + "€. Su fortuna actual es " + formato(jugador.getFortuna()) + "€.");
    }

    public void prepararAlquiler(Jugador actual, int tirada) {
        this.jugadorActual = actual;
        this.ultimaTirada = tirada;
    }

    public boolean cobrarAlquilerA(Jugador actual, float aPagar) {
        if (actual.getFortuna() < aPagar) {
            actual.setDeuda(aPagar, getDuenho());
            Juego.consola.imprimir(actual.getNombre() + " no tiene dinero suficiente para pagar el alquiler de " + formato(aPagar) + "€.");
            return false;
        }
        actual.sumarGastos(aPagar);
        getDuenho().sumarFortuna((aPagar));
        actual.getEstadisticas().sumarPagoAlquileres(aPagar);
        getDuenho().getEstadisticas().sumarCobroAlquileres(aPagar);
        sumarDineroAcumulado(aPagar);
        Juego.consola.imprimir("Se han pagado " + formato(aPagar) + "€ de alquiler a " + getDuenho().getNombre() + ".");
        return true;
    }

    public void hipotecarCasilla(Jugador solicitante) throws HipotecaException {
        if (!perteneceAJugador(solicitante)){
            throw new HipotecaException(solicitante.getNombre() + " no puede hipotecar " + getNombre() + ". No es una propiedad que le pertenece.");
        }
        if (this.hipotecada){
            throw new HipotecaException(solicitante.getNombre() + " no puede hipotecar " + getNombre() + ". Ya está hipotecada.");
        }
        if (this.hipoteca <= 0){
            throw new HipotecaException(solicitante.getNombre() + " no puede hipotecar " + getNombre() + ". Este tipo de casilla no se puede hipotecar.");
        }
        solicitante.sumarFortuna(this.hipoteca);
        this.hipotecada = true;
        Juego.consola.imprimir(solicitante.getNombre() + " recibe " + formato(this.hipoteca) + "€ por la hipoteca de " + getNombre() + "."
                + (grupo == null ? "" : " No puede recibir alquileres ni edificar en el grupo " + this.grupo.getColorGrupo() + "."));
    }

    public void deshipotecarCasilla(Jugador solicitante) throws HipotecaException, SaldoInsuficienteException {
        if (!perteneceAJugador(solicitante)){
            throw new HipotecaException(solicitante.getNombre() + " no puede deshipotecar " + getNombre() + ". No es una propiedad que le pertenece.");
        }
        if (!this.hipotecada){
            throw new HipotecaException(solicitante.getNombre() + " no puede deshipotecar " + getNombre() + ". No está hipotecada.");
        }
        if (solicitante.getFortuna() < this.hipoteca){
            throw new SaldoInsuficienteException(solicitante.getNombre() + " no tiene dinero suficiente para deshipotecar " + getNombre() + ".");
        }
        solicitante.sumarGastos(this.hipoteca);
        this.hipotecada = false;
        Juego.consola.imprimir(solicitante.getNombre() + " paga " + (long) this.hipoteca + "€ por deshipotecar " + getNombre() + "."
                + (grupo == null ? "" : " Ahora puede recibir alquileres y edificar en el grupo " + grupo.getColorGrupo() + "."));
    }



    /* Método para mostrar información de una casilla en venta.
     * Valor devuelto: texto con esa información.
     */
    public String casEnVenta() {
        String tipoStr = (this instanceof Transporte) ? "transporte" : "servicios";
        return "{\n"
                + "  tipo: " + tipoStr + ",\n"
                + "  valor: " + formato(this.valor) + "\n"
                + "}";
    }
}
