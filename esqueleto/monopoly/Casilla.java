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
    * Cada subclase implementa la suya
    * Valor devuelto: por defecto true */
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Tablero tablero, ArrayList<Jugador> jugadores){
        sumarFrecuencia();
        return true;
    }

    /*Método para mostrar información de la casilla. Parámetros:
     * - Jugador que solicita la información (para mostrar si es dueño o no de la casilla).
     * Devuelve una cadena con información específica de cada tipo de casilla.*/
     public String infoCasilla() {
        return "No tiene sentido describir la casilla " + this.nombre + ".";
    }

    //Formatea una cantidad de dinero sin decimales (por ejemplo 2600000).
    public  static String formato(float cantidad) {
        return String.format("%.0f", cantidad);
    }
}
