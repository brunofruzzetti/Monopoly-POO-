package monopoly;

import partida.*;
import java.util.ArrayList;


public abstract class Casilla {

    //Atributos:
    private String nombre; //Nombre de la casilla
    private int posicion; //Posición que ocupa la casilla en el tablero (entero entre 1 y 40).
    private Jugador duenho; //Dueño de la casilla (por defecto sería la banca).
    private ArrayList<Avatar> avatares; //Avatares que están situados en la casilla.
    private float dineroAcumulado; //valor de cuanto ha dinero ha generado una casilla
    private int frecuentado; //numero de veces que han pasado por una casilla

    //getters
    public String getNombre() {
        return nombre;
    }

    public int getPosicion() {
        return posicion;
    }

    public Jugador getDuenho() {
        return duenho;
    }

    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }

    public float getDineroAcumulado() { return dineroAcumulado; }

    public int getFrecuentado() { return frecuentado; }

    //setters
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public void setDuenho(Jugador duenho) {
        this.duenho = duenho;
    }

    public void setAvatares(ArrayList<Avatar> avatares) {
        this.avatares = avatares;
    }

    public void setDineroAcumulado(float dineroAcumulado){
        this.dineroAcumulado = dineroAcumulado;
    }

    public void setFrecuentado(int frecuentado){
        this.frecuentado = frecuentado;
    }
    /*Método para establecer los datos de un solar según el Apéndice I. Parámetros:
     * hipoteca, alquiler, precios de casa, hotel, piscina y pista de deporte, y
     * alquileres de casa, hotel, piscina y pista de deporte.
     */
   /*  public void setDatosSolar(float hipoteca, float alquiler,
                              float precioCasa, float precioHotel, float precioPiscina, float precioPista,
                              float alquilerCasa, float alquilerHotel, float alquilerPiscina, float alquilerPista) {
        this.hipoteca = hipoteca;
        this.impuesto = alquiler;
        this.precioCasa = precioCasa;
        this.precioHotel = precioHotel;
        this.precioPiscina = precioPiscina;
        this.precioPista = precioPista;
        this.alquilerCasa = alquilerCasa;
        this.alquilerHotel = alquilerHotel;
        this.alquilerPiscina = alquilerPiscina;
        this.alquilerPista = alquilerPista;
        this.dineroAcumulado = 0;
        this.frecuentado = 0;
    }*/
    
    //Constructores:
    public Casilla() {
        avatares = new ArrayList<>();
    }//Parámetros vacíos

    // Constructor
    // Parámetros: nombre casilla, posición en el tablero, valor y dueño.
    public Casilla(String nombre, int posicion, Jugador duenho) {
        this.nombre = nombre;
        this.posicion = posicion;
        this.duenho = duenho;
        this.avatares = new ArrayList<>();
        this.dineroAcumulado = 0;
        this.frecuentado = 0;
    }

    // Funciones obligatorias casilla
    public boolean estaAvatar(Avatar avatar) {
        return avatar!=null && this.avatares.contains(avatar);
    }

    public int frecuenciaVisita() {
        return this.frecuentado;
    }

    //Devuelve el nombre de la casilla seguido de los avatares que hay en ella (por ejemplo "Solar9 &H").
    @Override
    public String toString() {
        if (avatares.isEmpty()) return this.nombre;
        String ids = " &";
        for (Avatar av : avatares) {
            ids += av.getId();
        }
        return this.nombre + ids;
    }

    // Funciones comunes
    //Método utilizado para añadir un avatar al array de avatares en casilla.
    public void anhadirAvatar(Avatar av) {
        if (av != null && !this.avatares.contains(av)) {
            this.avatares.add(av);
        }
    }

    //Método utilizado para eliminar un avatar del array de avatares en casilla.
    public void eliminarAvatar(Avatar av) {
        if (av != null) {
            this.avatares.remove(av);
        }
    }

    //Suma el dinero obtenido de una casilla a lo que ya ha acomulado
    public void sumarDineroAcumulado(float dineroAcumulado){
        this.dineroAcumulado += dineroAcumulado;
    }

    //suma 1 a la casilla donde el jugador ha caido para indicar cuantas veces han caido en esa casilla
    public void sumarFrecuencia(){
        this.frecuentado++;  
    }

    /*Método para evaluar qué hacer en una casilla concreta. Parámetros:
    * - Jugador cuyo avatar está en esa casilla.
    * - La banca (para ciertas comprobaciones).
    * - El valor de la tirada: para determinar impuesto a pagar en casillas de servicios.
    * Valor devuelto: true en caso de ser solvente (es decir, de cumplir las deudas), y false
    * en caso de no cumplirlas.*/


    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Tablero tablero, ArrayList<Jugador> jugadores){
        sumarFrecuencia();
        
        // Propiedades (Solar, Servicio, Transporte)
        if (this instanceof Propiedad){
            Propiedad prop = (Propiedad) this;
            if (prop.getDuenho() != null && prop.getDuenho() != banca && !prop.perteneceAJugador(actual)){
                if (prop.isHipotecada()){
                    System.out.println(this.nombre + " está hipotecada, no se cobra alquiler.");
                    return true;
                }
                prop.prepararAlquiler(actual, tirada);
                return prop.alquiler();
            }
            return true;
        }

        // Impuesto
        if (this instanceof Impuesto) {
            Impuesto imp = (Impuesto) this;
            float tasa = imp.getImpuesto();
            if (actual.getFortuna() < tasa) {
                actual.setDeuda(tasa, null);
                System.outprintln(actual.getNombre() + " no tiene dinero suficiente para pagar el impuesto de " formato(tasa));
                return false;
            }
            actual.sumarGastos(tasa);
            actual.getEstadisticas().sumarPagoTasasImpuestos(tasa);
            if (imp.getParking() != null){
                imp.getParking().sumarValor(tasa);
            }
            sumarDineroAcumulado(tasa);
            System.out.println("El jugador paga " + formato(tasa) + "€ que se depositan en el Parking.");
            return true;
        }
        // Parking
        if (this instanceof Parking) {
            Parking p = (Parking) this;
            float bote = p.getValor();
            if (bote > 0) {
                actual.sumarFortuna(bote);
                actual.getEstadisticas().sumarPremios(bote);
                p.setValor(0);
                System.out.println("El jugador " + actual.getNombre() + " recibe " + formato(bote) + "€.");
            } else {
                System.out.println("El Parking no tiene bote acumulado.");
            }
            return true;
        }

        // Suerte y CajaComunidad
        if (this instanceof Suerte && tablero != null) {
            Carta carta = tablero.sacarCartaSuerte();
            return carta.accionar(actual, banca, jugadores, tablero);
        }
        if (this instanceof CajaComunidad && tablero != null) {
            Carta carta = tablero.sacarCartaComunidad();
            return carta.accionar(actual, banca, jugadores, tablero);
        }

        // Especial (Salida, Cárcel, IrCárcel)
        return true;
    }

    /*Método para mostrar información de la casilla. Parámetros:
     * - Jugador que solicita la información (para mostrar si es dueño o no de la casilla).
     * Devuelve una cadena con información específica de cada tipo de casilla.*/
     public String infoCasilla() {
        String propietario = (duenho == null) ? "-" : duenho.getNombre();
        if (this instanceof Solar) {
            Solar s = (Solar) this;
            return "{\n"
                    + "  tipo: solar,\n"
                    + "  grupo: " + s.getGrupo().getColorGrupo() + ",\n"
                    + "  propietario: " + propietario + ",\n"
                    + "  valor: " + formato(s.getValor()) + ",\n"
                    + "  alquiler: " + formato(s.getImpuesto()) + ",\n"
                    + "  valor hotel: " + formato(s.precioHotel) + ",\n"
                    + "  valor casa: " + formato(precioCasa) + ",\n"
                    + "  valor piscina: " + formato(precioPiscina) + ",\n"
                    + "  valor pista de deporte: " + formato(precioPista) + ",\n"
                    + "  alquiler casa: " + formato(alquilerCasa) + ",\n"
                    + "  alquiler hotel: " + formato(alquilerHotel) + ",\n"
                    + "  alquiler piscina: " + formato(alquilerPiscina) + ",\n"
                    + "  alquiler pista de deporte: " + formato(alquilerPista) + "\n"
                    + "}";
        }
        if (tipo.equalsIgnoreCase("Transporte") || tipo.equalsIgnoreCase("Servicios")) {
            return "{\n"
                    + "  tipo: " + tipo.toLowerCase() + ",\n"
                    + "  propietario: " + propietario + ",\n"
                    + "  valor: " + formato(valor) + ",\n"
                    + "  alquiler: " + formato(impuesto) + "\n"
                    + "}";
        }
        if (tipo.equalsIgnoreCase("Impuesto")) {
            return "{\n"
                    + "  tipo: impuesto,\n"
                    + "  apagar: " + formato(impuesto) + "\n"
                    + "}";
        }
        if (nombre.equalsIgnoreCase("Parking")) {
            String jugadores = "";
            for (Avatar av : avatares) {
                if (!jugadores.isEmpty()) jugadores += ", ";
                jugadores += av.getJugador().getNombre();
            }
            return "{\n"
                    + "  bote: " + formato(valor) + ",\n"
                    + "  jugadores: [" + jugadores + "]\n"
                    + "}";
        }
        if (nombre.equalsIgnoreCase("Carcel") || nombre.equalsIgnoreCase("Cárcel")) {
            String jugadores = "";
            for (Avatar av : avatares) {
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
        if (nombre.equalsIgnoreCase("Salida")) {
            return "{\n"
                    + "  tipo: especial,\n"
                    + "  cobrar: " + formato(Valor.SUMA_VUELTA) + "\n"
                    + "}";
        }
        //Caja de Comunidad, Suerte e IrCarcel no se describen.
        return "No tiene sentido describir la casilla " + nombre + ".";
    }
// Sin acabar el infocasilla






/* 
    //Indica si la casilla es una propiedad que se puede comprar (solar, transporte o servicio).
    public boolean esComprable() {
        return tipo.equalsIgnoreCase("Solar") || tipo.equalsIgnoreCase("Transporte")
                || tipo.equalsIgnoreCase("Servicios");
    }

    /*Método usado para comprar una casilla determinada. Parámetros:
     * - Jugador que solicita la compra de la casilla.
     * - Banca del monopoly (es el dueño de las casillas no compradas aún).*/
    /* 
    public void comprarCasilla(Jugador solicitante, Jugador banca) {
        if (!esComprable()) {
            System.out.println("La casilla " + nombre + " no se puede comprar.");
            return;
        }
        if (duenho != banca) {
            System.out.println("La casilla " + nombre + " ya pertenece a " + duenho.getNombre() + ".");
            return;
        }
        if (!avatares.contains(solicitante.getAvatar())) {
            System.out.println("El avatar de " + solicitante.getNombre() + " no está en la casilla " + nombre + ".");
            return;
        }
        if (solicitante.getFortuna() < valor) {
            System.out.println(solicitante.getNombre() + " no tiene dinero suficiente para comprar " + nombre + ".");
            return;
        }
        solicitante.sumarGastos(valor);
        banca.sumarFortuna(valor);
        banca.eliminarPropiedad(this);
        solicitante.anhadirPropiedad(this);
        solicitante.getEstadisticas().sumarDineroInvertido(valor);
        System.out.println("El jugador " + solicitante.getNombre() + " compra la casilla " + nombre + " por "
                + formato(valor) + "€. Su fortuna actual es " + formato(solicitante.getFortuna()) + "€.");
    }
                */

    /*Método para añadir valor a una casilla. Utilidad:
     * - Sumar valor a la casilla de parking.
     * - Sumar valor a las casillas de solar al no comprarlas tras cuatro vueltas de todos los jugadores.
     * Este método toma como argumento la cantidad a añadir del valor de la casilla.*/
    /* 
    public void sumarValor(float suma) {
        this.valor += suma;
    }
        */
    // Metodo para hipotecar una casilla

    //Devuelve el número de edificios de un tipo (casa, hotel, piscina o pista_deporte) construidos en la casilla.
    public int contarEdificios(String tipoEdificio) {
        int n = 0;
        for (Edificio e : edificios) {
            if (e.getTipo().equals(tipoEdificio)) n++;
        }
        return n;
    }
*/
    /*Método para construir un edificio en la casilla. Parámetros:
     * - Tipo de edificio (casa, hotel, piscina o pista_deporte).
     * - Jugador que solicita la construcción (su avatar debe estar en la casilla).
     * Reglas: el jugador debe ser dueño de todo el grupo; hotel requiere 4 casas (que se sustituyen),
     * piscina un hotel y dos casas, pista de deporte dos hoteles. En un grupo de N solares
     * no puede haber más de N edificios de cada tipo (las casas solo se limitan a N cuando ya hay N hoteles).
     */
/*
    private static String nombreTipo(String t, int n) {
        switch (t) {
            case "casa": return n == 1 ? "casa" : "casas";
            case "hotel": return n == 1 ? "hotel" : "hoteles";
            case "piscina": return n == 1 ? "piscina" : "piscinas";
            default: return n == 1 ? "pista de deporte" : "pistas de deporte";
        }
    }

    public void venderEdificios(String tipoEdificio, int cantidad, Jugador solicitante) {
        if (!tipo.equalsIgnoreCase("Solar")) {
            System.out.println("No se pueden vender edificios en " + nombre + ". No es un solar.");
            return;
        }
        if (duenho != solicitante) {
            System.out.println("No se pueden vender " + nombreTipo(tipoEdificio, 2) + " en " + nombre
                    + ". Esta propiedad no pertenece a " + solicitante.getNombre() + ".");
            return;
        }
        if (cantidad <= 0) {
            System.out.println("La cantidad a vender debe ser mayor que cero.");
            return;
        }
        int existentes = contarEdificios(tipoEdificio);
        if (existentes == 0) {
            System.out.println("No hay " + nombreTipo(tipoEdificio, 2) + " en " + nombre + ".");
            return;
        }
        int aVender = Math.min(cantidad, existentes);
        float ganancia = 0;
        ArrayList<Edificio> aEliminar = new ArrayList<>();
        for (Edificio e : edificios) {
            if (aEliminar.size() < aVender && e.getTipo().equals(tipoEdificio)) {
                aEliminar.add(e);
                ganancia += e.getCoste();
            }
        }
        for (Edificio e : aEliminar) {
            edificios.remove(e);
            solicitante.eliminarEdificio(e);
        }
        solicitante.sumarFortuna(ganancia);

        int restantes = contarEdificios(tipoEdificio);
        if (cantidad > existentes) {
            System.out.println("Solamente se puede vender " + aVender + " " + nombreTipo(tipoEdificio, aVender)
                    + ", recibiendo " + formato(ganancia) + "€.");
        } else {
            System.out.println(solicitante.getNombre() + " ha vendido " + aVender + " " + nombreTipo(tipoEdificio, aVender)
                    + " en " + nombre + ", recibiendo " + formato(ganancia) + "€. En la propiedad "
                    + (restantes == 1 ? "queda " : "quedan ") + restantes + " " + nombreTipo(tipoEdificio, restantes) + ".");
        }
    }
  */  
    /*Calcula el alquiler de un solar. Sin edificios, es el alquiler base (el doble si el dueño
     * tiene todo el grupo); con edificios, el alquiler base más el de cada edificio construido.
     */
    /* 
    public float calcularAlquiler() {
        if (edificios.isEmpty()) {
            if (grupo != null && grupo.esDuenhoGrupo(duenho)) {
                return impuesto * 2;
            }
            return impuesto;
        }
        return contarEdificios("casa") * alquilerCasa
                + contarEdificios("hotel") * alquilerHotel
                + contarEdificios("piscina") * alquilerPiscina
                + contarEdificios("pista_deporte") * alquilerPista;
    }

    //Devuelve los identificadores de los edificios de un tipo, por ejemplo "[casa-1, casa-2]" o "-".
    private String idsEdificios(String tipoEdificio) {
        String ids = "";
        for (Edificio e : edificios) {
            if (e.getTipo().equals(tipoEdificio)) {
                if (!ids.isEmpty()) ids += ", ";
                ids += e.getId();
            }
        }
        return ids.isEmpty() ? "-" : "[" + ids + "]";
    }

    //Devuelve los edificios construidos en el solar y su alquiler (usado en 'listar edificios grupo').
    public String infoEdificios() {
        return "{\n"
                + "  propiedad: " + nombre + ",\n"
                + "  hoteles: " + idsEdificios("hotel") + ",\n"
                + "  casas: " + idsEdificios("casa") + ",\n"
                + "  piscinas: " + idsEdificios("piscina") + ",\n"
                + "  pistasDeDeporte: " + idsEdificios("pista_deporte") + ",\n"
                + "  alquiler: " + formato(calcularAlquiler()) + "\n"
                + "}";
    }
                */


    //Formatea una cantidad de dinero sin decimales (por ejemplo 2600000).
    public  static String formato(float cantidad) {
        return String.format("%.0f", cantidad);
    }
}
